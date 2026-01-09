package com.example.urlShorten.Controller;

import com.example.urlShorten.DTO.ShortenRequest;
import com.example.urlShorten.DTO.ShortenRequestResponse;
import com.example.urlShorten.Entity.ShortUrl;
import com.example.urlShorten.Service.ShortenService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Value;


import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;

@RestController
public class UrlController {

    @Autowired
    private ShortenService service;
    @Value("${app.base-url}")
    private String baseUrl;

    @PostMapping("/shorten")
    public ShortenRequestResponse shorten(@Valid @RequestBody ShortenRequest request) {

        ShortUrl url = service.createShortUrl(
                request.getOriginalUrl(),
                request.getValidity()
        );

        ShortenRequestResponse response = new ShortenRequestResponse();
        response.setShortUrl(baseUrl + "/r/" + url.getShortCode());
        response.setOriginalUrl(url.getOriginalUrl());
        response.setExpiresAt(url.getExpiresAt());

        return response;
    }

    @GetMapping("/r/{shortCode}")
    public void redirectToOriginal(@PathVariable String shortCode, HttpServletResponse response) throws IOException {
        Optional<ShortUrl> optionalUrl = service.findByShortCode(shortCode);

        if (optionalUrl.isEmpty()) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "Short URL not found");
            return;
        }

        ShortUrl url = optionalUrl.get();

        if (url.getExpiresAt().isBefore(LocalDateTime.now())) {
            response.sendError(HttpServletResponse.SC_GONE, "This link has expired");
            return;
        }

        response.sendRedirect(url.getOriginalUrl());
    }


}

