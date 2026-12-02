package com.jcaa.usersmanagement.domain.valueobject;

import com.jcaa.usersmanagement.domain.exception.InvalidNinoEnrollmentNumberException;

import java.util.Objects;

public record NinoEnrollmentNumber(String value) {

    public NinoEnrollmentNumber {
        final String normalizedValue = Objects.requireNonNull(value, "NinoEnrollmentNumber cannot be null").trim();
        if (normalizedValue.isEmpty()) {
            throw InvalidNinoEnrollmentNumberException.becauseValueIsEmpty();
        }
        value = normalizedValue;
    }

    @Override
    public String toString() {
        return value;
    }
}
