package com.example.exhibition.dto.request;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Set;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

class RequestValidationTest {

    private static Validator validator;

    @BeforeAll
    static void setUpValidator() {
        validator = Validation.buildDefaultValidatorFactory().getValidator();
    }

    @Test
    void validCreateRequestAllowsNullStatusForDefaultValue() {
        ExhibitionCreateRequest request = validCreateRequest(null);

        assertThat(validator.validate(request)).isEmpty();
    }

    @Test
    void createRequestRejectsMissingInvalidAndOversizedFields() {
        ExhibitionCreateRequest request = new ExhibitionCreateRequest(
                " ",
                0.0,
                "square-meter",
                null,
                -1,
                "duration-unit",
                " ",
                "x".repeat(256),
                (short) 3
        );

        Set<String> invalidFields = validator.validate(request).stream()
                .map(violation -> violation.getPropertyPath().toString())
                .collect(Collectors.toSet());

        assertThat(invalidFields).containsExactlyInAnyOrder(
                "exhibitionName",
                "boothArea",
                "areaUnit",
                "openingDate",
                "duration",
                "durationUnit",
                "banner",
                "description",
                "status"
        );
    }

    @Test
    void updateRequestRejectsMissingRequiredFields() {
        ExhibitionUpdateRequest request = new ExhibitionUpdateRequest(
                null, null, null, null, null, null, null
        );

        Set<String> invalidFields = validator.validate(request).stream()
                .map(ConstraintViolation::getPropertyPath)
                .map(Object::toString)
                .collect(Collectors.toSet());

        assertThat(invalidFields).containsExactlyInAnyOrder(
                "exhibitionName",
                "boothArea",
                "areaUnit",
                "openingDate",
                "duration",
                "durationUnit",
                "description"
        );
    }

    @Test
    void statusUpdateRequiresStatusWithinAllowedRange() {
        assertThat(validator.validate(new StatusUpdateRequest(null)))
                .extracting(violation -> violation.getPropertyPath().toString())
                .containsOnly("status");
        assertThat(validator.validate(new StatusUpdateRequest((short) -1)))
                .extracting(violation -> violation.getPropertyPath().toString())
                .containsOnly("status");
        assertThat(validator.validate(new StatusUpdateRequest((short) 2))).isEmpty();
    }

    private ExhibitionCreateRequest validCreateRequest(Short status) {
        return new ExhibitionCreateRequest(
                "Vietnam Expo",
                120.5,
                "m2",
                LocalDate.of(2026, 12, 1),
                3,
                "days",
                "/uploads/expo.jpg",
                "International exhibition",
                status
        );
    }
}
