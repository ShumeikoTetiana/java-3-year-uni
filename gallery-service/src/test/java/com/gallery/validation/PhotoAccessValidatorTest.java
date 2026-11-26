package com.gallery.validation;

import com.gallery.annotation.ValidPhotoAccess;
import com.gallery.dto.PhotoRequest;
import com.gallery.model.AccessLevel;
import jakarta.validation.Constraint;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

class PhotoAccessValidatorTest {

    private static ValidatorFactory factory;
    private static Validator validator;

    @BeforeAll
    static void setUp() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void tearDown() {
        factory.close();
    }

    private PhotoRequest photo(AccessLevel level, String url, Set<Long> tagIds) {
        return new PhotoRequest("Sunset", url, "desc", level, null, tagIds);
    }

    private Set<String> messages(Set<ConstraintViolation<PhotoRequest>> violations) {
        return violations.stream().map(ConstraintViolation::getMessage).collect(Collectors.toSet());
    }

    // ---------- AC1 ----------
    @Test
    void annotation_declaresValidatorViaConstraintMetaAnnotation() {
        // Arrange + Act
        Constraint constraint = ValidPhotoAccess.class.getAnnotation(Constraint.class);

        // Assert: зв'язок анотація -> валідатор задано тільки через @Constraint(validatedBy)
        assertNotNull(constraint);
        assertTrue(Arrays.asList(constraint.validatedBy()).contains(PhotoAccessValidator.class));
    }

    @Test
    void validate_violatingDto_validatorIsInvokedAutomatically() {
        // Arrange
        PhotoRequest request = photo(AccessLevel.PUBLIC, "https://example.com/a.jpg", Set.of());

        // Act
        Set<ConstraintViolation<PhotoRequest>> violations = validator.validate(request);

        // Assert: порушення з'явилося, отже Bean Validation сам викликав PhotoAccessValidator
        assertFalse(violations.isEmpty());
    }

    // ---------- AC2: коректні дані ----------
    @Test
    void validate_publicPhotoWithTagAndHttps_hasNoViolations() {
        // Arrange
        PhotoRequest request = photo(AccessLevel.PUBLIC, "https://example.com/a.jpg", Set.of(1L));

        // Act
        Set<ConstraintViolation<PhotoRequest>> violations = validator.validate(request);

        // Assert
        assertTrue(violations.isEmpty());
    }

    @Test
    void validate_privatePhotoWithoutTagsAndWithHttp_hasNoViolations() {
        // Arrange: правило стосується лише PUBLIC
        PhotoRequest request = photo(AccessLevel.PRIVATE, "http://example.com/a.jpg", null);

        // Act
        Set<ConstraintViolation<PhotoRequest>> violations = validator.validate(request);

        // Assert
        assertTrue(violations.isEmpty());
    }

    @Test
    void validate_sharedPhotoWithoutTags_hasNoViolations() {
        // Arrange
        PhotoRequest request = photo(AccessLevel.SHARED, "https://example.com/a.jpg", Set.of());

        // Act
        Set<ConstraintViolation<PhotoRequest>> violations = validator.validate(request);

        // Assert
        assertTrue(violations.isEmpty());
    }

    // ---------- AC3: порушення з поясненням ----------
    @Test
    void validate_publicPhotoWithoutTags_violationExplainsThatTagIsRequired() {
        // Arrange
        PhotoRequest request = photo(AccessLevel.PUBLIC, "https://example.com/a.jpg", Set.of());

        // Act
        Set<ConstraintViolation<PhotoRequest>> violations = validator.validate(request);

        // Assert
        assertEquals(1, violations.size());
        ConstraintViolation<PhotoRequest> violation = violations.iterator().next();
        assertEquals(PhotoAccessValidator.TAGS_REQUIRED, violation.getMessage());
        assertTrue(violation.getMessage().contains("at least one tag"));
    }

    @Test
    void validate_publicPhotoWithNullTags_violationExplainsThatTagIsRequired() {
        // Arrange
        PhotoRequest request = photo(AccessLevel.PUBLIC, "https://example.com/a.jpg", null);

        // Act
        Set<ConstraintViolation<PhotoRequest>> violations = validator.validate(request);

        // Assert
        assertEquals(Set.of(PhotoAccessValidator.TAGS_REQUIRED), messages(violations));
    }

    @Test
    void validate_publicPhotoWithHttpUrl_violationExplainsThatHttpsIsRequired() {
        // Arrange
        PhotoRequest request = photo(AccessLevel.PUBLIC, "http://example.com/a.jpg", Set.of(1L));

        // Act
        Set<ConstraintViolation<PhotoRequest>> violations = validator.validate(request);

        // Assert
        assertEquals(1, violations.size());
        ConstraintViolation<PhotoRequest> violation = violations.iterator().next();
        assertEquals(PhotoAccessValidator.HTTPS_REQUIRED, violation.getMessage());
        assertTrue(violation.getMessage().contains("https://"));
    }

    @Test
    void validate_publicPhotoBreaksBothRules_reportsBothViolations() {
        // Arrange
        PhotoRequest request = photo(AccessLevel.PUBLIC, "http://example.com/a.jpg", Set.of());

        // Act
        Set<ConstraintViolation<PhotoRequest>> violations = validator.validate(request);

        // Assert
        assertEquals(Set.of(PhotoAccessValidator.TAGS_REQUIRED, PhotoAccessValidator.HTTPS_REQUIRED),
                messages(violations));
    }
}
