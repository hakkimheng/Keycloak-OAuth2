package com.jpa.testoauth2.controller;
// ApiController.java
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class ApiController {

    @GetMapping("/public/ping")
    public String ping() { return "pong"; }

    @GetMapping("/read/hello")
    public String hello(@AuthenticationPrincipal Jwt jwt) {
        return "Hello " + jwt.getSubject();
    }

    @GetMapping("/admin/secret")
    public String secret() { return "top secret"; }
}