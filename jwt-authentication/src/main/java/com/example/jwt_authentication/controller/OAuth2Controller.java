package com.example.jwt_authentication.controller;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;

import java.util.Map;
import java.util.LinkedHashMap;

@RestController
@RequestMapping("/oauth2")
public class OAuth2Controller {

    @GetMapping("/profile")
    public ResponseEntity<Map<String, Object>> getProfile(
            @AuthenticationPrincipal OAuth2User principal) {

        Map<String, Object> profile = new LinkedHashMap<>();

        profile.put("id", principal.getAttribute("id"));

        profile.put("username", principal.getAttribute("login"));

        profile.put("name", principal.getAttribute("name"));

        profile.put("email", principal.getAttribute("email"));

        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(profile);
    }
}