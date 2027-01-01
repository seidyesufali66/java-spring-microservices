package com.example.jwt_authentication.service;

import com.example.jwt_authentication.InvalidRefreshTokenException;
import com.example.jwt_authentication.dto.LoginResponse;
import com.example.jwt_authentication.entity.RefreshToken;
import com.example.jwt_authentication.entity.User;
import com.example.jwt_authentication.repository.RefreshTokenRepository;
import com.example.jwt_authentication.repository.Userrepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.UUID;
@Service
public class RefreshTokenService {
    private final JwtService jwtService;

    private final CustomUserDetailsService customUserDetailsService;

    private final RefreshTokenRepository refreshTokenRepository;
    private final Userrepository userrepository;

    private final SecureRandom secureRandom = new SecureRandom();

    @Value("${auth.refresh-token.expiration-ms}")
    private long expirationMs;

    public RefreshTokenService(
            JwtService jwtService,
            CustomUserDetailsService customUserDetailsService,
            RefreshTokenRepository refreshTokenRepository,
            Userrepository userrepository) {
        this.jwtService = jwtService;
        this.customUserDetailsService = customUserDetailsService;

        this.refreshTokenRepository = refreshTokenRepository;
        this.userrepository = userrepository;
    }
    private String generateRandomToken() {

        byte[] randomBytes = new byte[32];

        secureRandom.nextBytes(randomBytes);

        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(randomBytes);
    }
    private String hashToken(String token) {

        try {

            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            byte[] hashedBytes = digest.digest(
                    token.getBytes(StandardCharsets.UTF_8));

            return HexFormat.of().formatHex(hashedBytes);

        } catch (NoSuchAlgorithmException e) {

            throw new IllegalStateException("Token hashing failed", e);
        }
    }
    @Transactional
    public String createRefreshToken(String username) {

        User user = userrepository.findByUsername(username)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        if (expirationMs <= 0) {
            throw new IllegalStateException("Invalid expiration time");
        }

        String rawToken = generateRandomToken();

        Instant now = Instant.now();

        RefreshToken refreshToken = new RefreshToken();

        refreshToken.setUser(user);

        refreshToken.setTokenHash(hashToken(rawToken));

        refreshToken.setFamilyId(UUID.randomUUID().toString());

        refreshToken.setCreatedAt(now);

        refreshToken.setExpiresAt(now.plusMillis(expirationMs));

        refreshToken.setRevokedAt(null);

        refreshTokenRepository.save(refreshToken);

        return rawToken;
    }
    private RefreshToken findRefreshToken(String rawToken) {

        if (rawToken == null ||
                !rawToken.matches("[A-Za-z0-9_-]{43}")) {

            throw new InvalidRefreshTokenException(
                    "Invalid refresh token");
        }

        String tokenHash = hashToken(rawToken);

        Long userId = refreshTokenRepository
                .findUserIdByTokenHash(tokenHash)
                .orElseThrow(() ->
                        new InvalidRefreshTokenException(
                                "Invalid refresh token"));

        userrepository.findLockedById(userId)
                .orElseThrow(() ->
                        new InvalidRefreshTokenException(
                                "Invalid refresh token"));

        return refreshTokenRepository
                .findLockedByTokenHash(tokenHash)
                .orElseThrow(() ->
                        new InvalidRefreshTokenException(
                                "Invalid refresh token"));
    }
    private void validateActiveToken(
            RefreshToken refreshToken, Instant now) {

        if (!refreshToken.getExpiresAt().isAfter(now)) {

            throw new InvalidRefreshTokenException(
                    "Invalid refresh token");
        }

        if (refreshToken.getRevokedAt() != null) {

            throw new InvalidRefreshTokenException(
                    "Invalid refresh token");
        }
    }
    private void revokeFamily(String familyId, Instant now) {

        for (RefreshToken token :
                refreshTokenRepository.findAllByFamilyId(familyId)) {

            if (token.getRevokedAt() == null) {

                token.setRevokedAt(now);

                refreshTokenRepository.save(token);
            }
        }

    }
    @Transactional(
            propagation = Propagation.REQUIRES_NEW,
            isolation = Isolation.READ_COMMITTED,
            noRollbackFor = InvalidRefreshTokenException.class
    )
    public LoginResponse rotateRefreshToken(String rawToken) {

        RefreshToken oldToken = findRefreshToken(rawToken);

        Instant now = Instant.now();

        // Detect reuse of a revoked token
        if (oldToken.getRevokedAt() != null) {

            if (oldToken.getExpiresAt().isAfter(now)) {

                revokeFamily(oldToken.getFamilyId(), now);
            }

            throw new InvalidRefreshTokenException(
                    "Invalid refresh token");
        }

        // Validate expiration and revocation
        validateActiveToken(oldToken, now);

        // Identify the authenticated user
        User user = oldToken.getUser();

        String username = user.getUsername();

        UserDetails userDetails =
                customUserDetailsService.loadUserByUsername(username);

        if (!userDetails.isEnabled()
                || !userDetails.isAccountNonLocked()
                || !userDetails.isAccountNonExpired()
                || !userDetails.isCredentialsNonExpired()) {

            revokeFamily(oldToken.getFamilyId(), now);

            throw new InvalidRefreshTokenException(
                    "Invalid refresh token");
        }

        // Revoke the old refresh token
        oldToken.setRevokedAt(now);

        refreshTokenRepository.save(oldToken);

        // Generate a new refresh token
        String newRawToken = generateRandomToken();

        RefreshToken newToken = new RefreshToken();

        newToken.setUser(user);

        newToken.setTokenHash(hashToken(newRawToken));

        newToken.setFamilyId(oldToken.getFamilyId());

        newToken.setCreatedAt(now);

        newToken.setExpiresAt(oldToken.getExpiresAt());

        newToken.setRevokedAt(null);

        refreshTokenRepository.save(newToken);

        // Generate a new access token
        String accessToken = jwtService.generateToken(username);

        return new LoginResponse(accessToken, newRawToken);
    }


}