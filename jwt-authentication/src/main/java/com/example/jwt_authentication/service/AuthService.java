package com.example.jwt_authentication.service;

import com.example.jwt_authentication.dto.LoginResponse;
import com.example.jwt_authentication.dto.RefreshTokenRequest;
import com.example.jwt_authentication.dto.RegisterRequest;
import com.example.jwt_authentication.entity.Role;
import com.example.jwt_authentication.repository.RoleRepository;
import com.example.jwt_authentication.repository.Userrepository;
import com.example.jwt_authentication.entity.User;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import com.example.jwt_authentication.dto.LoginRequest;

import java.util.HashSet;
@Service
public class AuthService {
    private Userrepository userrepository;
    private RoleRepository roleRepository;
    private PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;
    public AuthService(Userrepository userrepository,
                       RoleRepository roleRepository,
                       PasswordEncoder passwordEncoder,
                       AuthenticationManager authenticationManager,
                       JwtService jwtService,
                       RefreshTokenService refreshTokenService) {
        this.userrepository = userrepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.refreshTokenService = refreshTokenService;
    }
    public void registerUser(RegisterRequest registerRequest) {
        if(userrepository.existsByUsername(registerRequest.getUsername())) {
            throw new RuntimeException("Username is already taken");
        }
        if(userrepository.existsByEmail(registerRequest.getEmail())) {
            throw new RuntimeException("Email is already taken");
        }
        Role role = roleRepository.findByName("ROLE_USER").orElseThrow(() -> new RuntimeException("Default role not found."));
        User user = new User();
        user.setUsername(registerRequest.getUsername());
        user.setEmail(registerRequest.getEmail());
        user.setPassword(passwordEncoder.encode(registerRequest.getPassword()));
        user.setRoles(new HashSet<>());
        user.getRoles().add(role);
        userrepository.save(user);


    }
    public LoginResponse login(LoginRequest request) {

        Authentication authentication =
                authenticationManager.authenticate(
                        new UsernamePasswordAuthenticationToken(
                                request.getUsername(),
                                request.getPassword()
                        )
                );
        String username = authentication.getName();
        String accessToken =jwtService.generateToken(username);
        String refreshToken = refreshTokenService.createRefreshToken(username);

        return new LoginResponse(accessToken, refreshToken);

    }
    public LoginResponse refresh(RefreshTokenRequest request) {

        return refreshTokenService.rotateRefreshToken(
                request.getRefreshToken()
        );
    }

}
