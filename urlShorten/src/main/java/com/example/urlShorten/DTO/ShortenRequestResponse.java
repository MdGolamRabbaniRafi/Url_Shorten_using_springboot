package com.example.urlShorten.DTO;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ShortenRequestResponse {
    private String shortUrl;
    private String originalUrl;
    private LocalDateTime expiresAt;
}
