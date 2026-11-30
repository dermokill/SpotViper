package com.spotviper.requestsdto;

import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank String email,
        @NotBlank String password
) {
    // Don't let a password end up in logs via the generated record toString()
    @Override
    public String toString() {
        return "LoginRequest[email=" + email + ", password=****]";
    }
}
