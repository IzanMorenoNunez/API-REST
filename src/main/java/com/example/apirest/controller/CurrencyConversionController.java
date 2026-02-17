package com.example.apirest.controller;

import com.example.apirest.dto.CurrencyConversionRequest;
import com.example.apirest.dto.CurrencyConversionResponse;
import com.example.apirest.service.CurrencyConversionService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/conversions")
public class CurrencyConversionController {

    private final CurrencyConversionService currencyConversionService;

    public CurrencyConversionController(CurrencyConversionService currencyConversionService) {
        this.currencyConversionService = currencyConversionService;
    }

    @GetMapping
    public ResponseEntity<List<CurrencyConversionResponse>> getAll() {
        return ResponseEntity.ok(currencyConversionService.getAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<CurrencyConversionResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(currencyConversionService.getById(id));
    }

    @PostMapping
    public ResponseEntity<CurrencyConversionResponse> create(@Valid @RequestBody CurrencyConversionRequest request,
                                                             Authentication authentication) {
        CurrencyConversionResponse created = currencyConversionService.create(request, authentication.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<CurrencyConversionResponse> update(@PathVariable Long id,
                                                             @Valid @RequestBody CurrencyConversionRequest request,
                                                             Authentication authentication) {
        return ResponseEntity.ok(currencyConversionService.update(id, request, authentication.getName()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id, Authentication authentication) {
        currencyConversionService.delete(id, authentication.getName());
        return ResponseEntity.noContent().build();
    }
}
