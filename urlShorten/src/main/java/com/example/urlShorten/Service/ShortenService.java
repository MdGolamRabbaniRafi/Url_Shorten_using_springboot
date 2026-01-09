package com.example.urlShorten.Service;

import com.example.urlShorten.Entity.ShortUrl;
import com.example.urlShorten.Exception.UrlExpiredException;
import com.example.urlShorten.Repository.ShortUrlRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class ShortenService {
    @Autowired
    private ShortUrlRepository repository;

    public ShortUrl createShortUrl(String originalUrl, LocalDateTime validity) {

        if (validity.isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Validity must be in the future");
        }

        Optional<ShortUrl> existingOpt = repository.findByOriginalUrl(originalUrl);
        if (existingOpt.isPresent()) {
            ShortUrl existing = existingOpt.get();
            if (existing.getExpiresAt().isBefore(LocalDateTime.now())) {
                existing.setExpiresAt(validity);
                System.out.println("Updating expired URL: " + existing);
                return repository.save(existing); // update and return
            } else {
                return existing;
            }
        }

        ShortUrl entity = new ShortUrl();
        entity.setOriginalUrl(originalUrl);
        entity.setExpiresAt(validity);
        System.out.println("Creating new URL: " + entity);

        String shortCode;
        do {
            shortCode = Base62encoder.generateRandom(6);
        } while (repository.findByShortCode(shortCode).isPresent());

        entity.setShortCode(shortCode);

        return repository.save(entity);
    }

    public ShortUrl getOriginalUrl(String shortCode) {

        ShortUrl url = repository.findByShortCode(shortCode)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "url not found"));

        if (url.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new UrlExpiredException();
        }

        return url;
    }
    public Optional<ShortUrl> findByShortCode(String shortCode) {
        return repository.findByShortCode(shortCode);
    }

}
