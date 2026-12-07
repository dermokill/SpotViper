package com.spotviper.requestsdto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterArtistRequest(

        @NotBlank @Size(max = 50)
        String username,
        @NotBlank @Email @Size(max = 255)
        String email,
        // BCrypt only uses the first 72 bytes
        @NotBlank @Size(min = 8, max = 72, message = "Password must be between 8 and 72 characters")
        String password,
        @NotBlank @Size(max = 50)
        String displayName,
//        @NotBlank @Size(max = 50)
//        String role,
        @Size(max = 255)
        String avatarKey,
        @Size(max = 1000)
        String bio,
        @Size(max = 1000)
        String imageKey
) {
    // Don't let a password end up in logs via the generated record toString()
    @Override
    public String toString() {
        return "RegisterArtistRequest[username=" + username + ", email=" + email
                + ", password=******, displayName=" + displayName + ", avatarKey=" + avatarKey + ", bio=" + bio + ", imageKey=" + imageKey + "]";
    }
}
