package com.example.apirest.service;

import com.example.apirest.dto.CurrencyConversionRequest;
import com.example.apirest.dto.CurrencyConversionResponse;
import com.example.apirest.exception.ForbiddenException;
import com.example.apirest.exception.ResourceNotFoundException;
import com.example.apirest.model.AppUser;
import com.example.apirest.model.CurrencyConversion;
import com.example.apirest.repository.CurrencyConversionRepository;
import com.example.apirest.repository.UserRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class CurrencyConversionService {

    private final CurrencyConversionRepository currencyConversionRepository;
    private final UserRepository userRepository;

    public CurrencyConversionService(CurrencyConversionRepository currencyConversionRepository, UserRepository userRepository) {
        this.currencyConversionRepository = currencyConversionRepository;
        this.userRepository = userRepository;
    }

    public List<CurrencyConversionResponse> getAll() {
        return currencyConversionRepository.findAll().stream().map(this::toResponse).toList();
    }

    public CurrencyConversionResponse getById(Long id) {
        CurrencyConversion conversion = currencyConversionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Conversion not found"));
        return toResponse(conversion);
    }

    public CurrencyConversionResponse create(CurrencyConversionRequest request, String ownerEmail) {
        AppUser owner = userRepository.findByEmail(ownerEmail)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        CurrencyConversion conversion = new CurrencyConversion();
        applyRequest(conversion, request);
        conversion.setOwner(owner);
        conversion.setConversionDate(LocalDateTime.now());

        return toResponse(currencyConversionRepository.save(conversion));
    }

    public CurrencyConversionResponse update(Long id, CurrencyConversionRequest request, String ownerEmail) {
        CurrencyConversion conversion = currencyConversionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Conversion not found"));

        validateOwnership(conversion, ownerEmail);
        applyRequest(conversion, request);
        conversion.setConversionDate(LocalDateTime.now());

        return toResponse(currencyConversionRepository.save(conversion));
    }

    public void delete(Long id, String ownerEmail) {
        CurrencyConversion conversion = currencyConversionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Conversion not found"));

        validateOwnership(conversion, ownerEmail);
        currencyConversionRepository.delete(conversion);
    }

    private void validateOwnership(CurrencyConversion conversion, String ownerEmail) {
        if (!conversion.getOwner().getEmail().equalsIgnoreCase(ownerEmail)) {
            throw new ForbiddenException("You can only modify your own conversions");
        }
    }

    private void applyRequest(CurrencyConversion conversion, CurrencyConversionRequest request) {
        conversion.setSourceCurrency(request.getSourceCurrency().trim().toUpperCase());
        conversion.setTargetCurrency(request.getTargetCurrency().trim().toUpperCase());
        conversion.setSourceAmount(request.getSourceAmount());
        conversion.setExchangeRate(request.getExchangeRate());

        BigDecimal convertedAmount = request.getSourceAmount()
                .multiply(request.getExchangeRate())
                .setScale(4, RoundingMode.HALF_UP);
        conversion.setConvertedAmount(convertedAmount);
    }

    private CurrencyConversionResponse toResponse(CurrencyConversion conversion) {
        CurrencyConversionResponse response = new CurrencyConversionResponse();
        response.setId(conversion.getId());
        response.setSourceCurrency(conversion.getSourceCurrency());
        response.setTargetCurrency(conversion.getTargetCurrency());
        response.setSourceAmount(conversion.getSourceAmount());
        response.setExchangeRate(conversion.getExchangeRate());
        response.setConvertedAmount(conversion.getConvertedAmount());
        response.setConversionDate(conversion.getConversionDate());
        response.setOwnerEmail(conversion.getOwner().getEmail());
        return response;
    }
}
