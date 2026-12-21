package com.rickbot.healing_backend.dto;

import java.util.UUID;

public record AuthResponse(
    String accessToken,
    String tokenType,
    long expiresInMs,
    String email,
    String id // sent as a String for Android compatibility
) {
    public AuthResponse(String accessToken, String tokenType, long expiresInMs, String email, UUID id) {
        this(accessToken, tokenType, expiresInMs, email, id != null ? id.toString() : null);
    }
}
