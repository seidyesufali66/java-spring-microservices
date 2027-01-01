package com.example.jwt_authentication.controller;

import com.example.jwt_authentication.service.MethodSecurityService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/method")
public class MethodSecurityController {

    private final MethodSecurityService service;

    public MethodSecurityController(
            MethodSecurityService service) {

        this.service = service;
    }

    @GetMapping("/admin")
    public String admin() {

        return service.adminOperation();
    }

    @GetMapping("/user")
    public String user() {

        return service.userOperation();
    }
    @GetMapping("/profile/{username}")
    public Map<String, String> profile(
            @PathVariable("username") String username) {

        return service.getProfile(username);
    }
}