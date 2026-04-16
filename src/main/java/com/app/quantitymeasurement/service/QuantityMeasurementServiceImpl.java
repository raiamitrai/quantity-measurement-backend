package com.app.quantitymeasurement.service;

import com.app.quantitymeasurement.dto.ConvertDTO;
import com.app.quantitymeasurement.dto.QuantityInputDTO;
import com.app.quantitymeasurement.exception.QuantityException;
import com.app.quantitymeasurement.model.QuantityMeasurementEntity;
import com.app.quantitymeasurement.repository.QuantityMeasurementRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class QuantityMeasurementServiceImpl implements IQuantityMeasurementService {

    @Autowired
    private QuantityMeasurementRepository repository;

    @Override
    public String compare(QuantityInputDTO input) {

        validateSameMeasurementType(input, "Comparison");

        double v1 = input.getThisQuantity().getValue();
        double v2 = input.getThatQuantity().getValue();

        String u1 = input.getThisQuantity().getUnit();
        String u2 = input.getThatQuantity().getUnit();

        //  convert first value into second unit
        double convertedV1 = convert(v1, u1, u2);

        //  safe comparison (floating point issue fix)
        boolean result = Math.abs(convertedV1 - v2) < 0.0001;

        QuantityMeasurementEntity entity = new QuantityMeasurementEntity();
        entity.setUsername(getCurrentUsername());

        // this quantity
        entity.setThisValue(v1);
        entity.setThisUnit(u1);
        entity.setThisMeasurementType(input.getThisQuantity().getMeasurementType());

        // that quantity
        entity.setThatValue(v2);
        entity.setThatUnit(u2);
        entity.setThatMeasurementType(input.getThatQuantity().getMeasurementType());

        entity.setOperation("COMPARE");
        entity.setResultValue(result ? 1.0 : 0.0);
        entity.setResultUnit(u1);

        repository.save(entity);

        return result ? "Equal" : "Not Equal";
    }

    private void validateSameMeasurementType(QuantityInputDTO input, String operationName) {
        String type1 = input.getThisQuantity().getMeasurementType();
        String type2 = input.getThatQuantity().getMeasurementType();

        if (type1 == null || type2 == null || !type1.equalsIgnoreCase(type2)) {
            throw new QuantityException(operationName + " is not possible for different measurement types.");
        }
    }

    public double convert(double value, String fromUnit, String toUnit) {

        // same unit
        if (fromUnit.equalsIgnoreCase(toUnit)) {
            return value;
        }

        // 🔹 LENGTH CONVERSIONS

        // FEET → INCH
        if (fromUnit.equalsIgnoreCase("FEET") && toUnit.equalsIgnoreCase("INCH")) {
            return value * 12;
        }

        // INCH → FEET
        if (fromUnit.equalsIgnoreCase("INCH") && toUnit.equalsIgnoreCase("FEET")) {
            return value / 12;
        }

        // TEMPERATURE CONVERSIONS

        // CELSIUS → FAHRENHEIT
        if (fromUnit.equalsIgnoreCase("CELSIUS") && toUnit.equalsIgnoreCase("FAHRENHEIT")) {
            return (value * 9 / 5) + 32;
        }

        // FAHRENHEIT → CELSIUS
        if (fromUnit.equalsIgnoreCase("FAHRENHEIT") && toUnit.equalsIgnoreCase("CELSIUS")) {
            return (value - 32) * 5 / 9;
        }

        // invalid conversion
        throw new QuantityException("Conversion is not possible for selected units.");
    }

    public double convertQuantity(ConvertDTO dto) {
        double convertedValue = convert(dto.getValue(), dto.getFromUnit(), dto.getToUnit());

        QuantityMeasurementEntity entity = new QuantityMeasurementEntity();
        entity.setUsername(getCurrentUsername());
        entity.setThisValue(dto.getValue());
        entity.setThisUnit(dto.getFromUnit());
        entity.setThisMeasurementType(inferMeasurementType(dto.getFromUnit()));
        entity.setThatValue(convertedValue);
        entity.setThatUnit(dto.getToUnit());
        entity.setThatMeasurementType(inferMeasurementType(dto.getToUnit()));
        entity.setOperation("CONVERT");
        entity.setResultValue(convertedValue);
        entity.setResultUnit(dto.getToUnit());
        repository.save(entity);

        return convertedValue;
    }

    private String inferMeasurementType(String unit) {
        if (unit == null) {
            return null;
        }
        String normalized = unit.trim().toUpperCase();
        return switch (normalized) {
            case "FEET", "INCH" -> "LENGTH";
            case "CELSIUS", "FAHRENHEIT" -> "TEMPERATURE";
            default -> null;
        };
    }

    public double add(double v1, double v2) {
        return v1 + v2;
    }

    @Override
    public double addQuantity(QuantityInputDTO input) {

        validateSameMeasurementType(input, "Addition");

        double v1 = input.getThisQuantity().getValue();
        double v2 = input.getThatQuantity().getValue();

        String u1 = input.getThisQuantity().getUnit();
        String u2 = input.getThatQuantity().getUnit();

        double convertedV2 = convert(v2, u2, u1);

        double result = v1 + convertedV2;
        QuantityMeasurementEntity entity = new QuantityMeasurementEntity();
        entity.setUsername(getCurrentUsername());

        // this quantity
        entity.setThisValue(v1);
        entity.setThisUnit(u1);
        entity.setThisMeasurementType(input.getThisQuantity().getMeasurementType());

        // that quantity
        entity.setThatValue(v2);
        entity.setThatUnit(u2);
        entity.setThatMeasurementType(input.getThatQuantity().getMeasurementType());

        entity.setOperation("ADD");
        entity.setResultValue(result);
        entity.setResultUnit(u1);

        repository.save(entity);

        return result;
    }

    @Override
    public List<QuantityMeasurementEntity> getHistory() {
        // Limit to last 50 records for better performance
        Pageable pageable = PageRequest.of(0, 50);
        return repository.findRecentByUsername(getCurrentUsername(), pageable);
    }

    @Override
    public String deleteHistory() {
        String username = getCurrentUsername();
        long deletedCount = repository.countByUsername(username);
        repository.deleteByUsername(username);

        return "Deleted " + deletedCount + " history entries";
    }

    @Override
    public String deleteHistoryEntry(Long id) {
        String username = getCurrentUsername();
        QuantityMeasurementEntity entity = repository.findById(id)
                .orElseThrow(() -> new QuantityException("History entry not found"));
        if (!username.equals(entity.getUsername())) {
            throw new QuantityException("Not authorized to delete this history entry");
        }

        repository.deleteById(id);
        return "Deleted history entry " + id;
    }

    private String getCurrentUsername() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication.getName() == null) {
            return "anonymous";
        }
        return authentication.getName();
    }
}