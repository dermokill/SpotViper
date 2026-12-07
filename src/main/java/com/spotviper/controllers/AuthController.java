package com.spotviper.controllers;


import com.spotviper.requestsdto.LoginRequest;
import com.spotviper.requestsdto.RegisterUserRequest;
import com.spotviper.responsesdto.AuthResponse;
import com.spotviper.serviceInterfaces.IAuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth") // permitAll() in SecurityConfig
@RequiredArgsConstructor
public class AuthController {

    private final IAuthService authService;

    @PostMapping("/registerUser")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse registerUser(@Valid @RequestBody RegisterUserRequest request) {
        return authService.registerUser(request);
    }

    @PostMapping("/registerArtist")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse registerArtist(@Valid @RequestBody RegisterUserRequest request) {
        return authService.registerUser(request);
    }

    @PostMapping("/login")
    @ResponseStatus(HttpStatus.OK)
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }
}
