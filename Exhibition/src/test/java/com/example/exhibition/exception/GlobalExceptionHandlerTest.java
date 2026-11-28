package com.example.exhibition.exception;

import com.example.exhibition.dto.response.ApiResponse;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import static org.assertj.core.api.Assertions.assertThat;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void mapsBusinessExceptionsToExpectedStatuses() {
        assertError(
                handler.handleNotFound(new ResourceNotFoundException("Không tìm thấy triển lãm")),
                HttpStatus.NOT_FOUND
        );
        assertError(
                handler.handleDuplicate(new DuplicateResourceException("Tên triển lãm đã tồn tại")),
                HttpStatus.CONFLICT
        );
        assertError(
                handler.handleBadRequest(new InvalidStatusTransitionException("Không thể đổi trạng thái")),
                HttpStatus.BAD_REQUEST
        );
        assertError(
                handler.handleBadRequest(new FileStorageException("Tệp ảnh không hợp lệ")),
                HttpStatus.BAD_REQUEST
        );
    }

    @Test
    void validationResponseContainsOneMessagePerInvalidField() {
        Object target = new Object();
        BeanPropertyBindingResult bindingResult = new BeanPropertyBindingResult(target, "request");
        bindingResult.addError(new FieldError(
                "request",
                "exhibitionName",
                "Tên triển lãm không được để trống"
        ));
        bindingResult.addError(new FieldError(
                "request",
                "exhibitionName",
                "Tên triển lãm không được vượt quá 100 ký tự"
        ));

        ResponseEntity<ApiResponse<Void>> response = handler.handleValidation(
                new MethodArgumentNotValidException(null, bindingResult)
        );

        assertError(response, HttpStatus.BAD_REQUEST);
        assertThat(response.getBody().errors()).containsExactly(
                org.assertj.core.data.MapEntry.entry(
                        "exhibitionName",
                        "Tên triển lãm không được để trống"
                )
        );
    }

    @Test
    void mapsInfrastructureExceptionsWithoutExposingInternalDetails() {
        ResponseEntity<ApiResponse<Void>> integrityResponse = handler.handleDataIntegrity(
                new DataIntegrityViolationException("database detail")
        );
        ResponseEntity<ApiResponse<Void>> uploadResponse = handler.handleMaxUploadSize(
                new MaxUploadSizeExceededException(5L * 1024 * 1024)
        );
        ResponseEntity<ApiResponse<Void>> unexpectedResponse = handler.handleUnexpected(
                new RuntimeException("sensitive detail")
        );

        assertError(integrityResponse, HttpStatus.CONFLICT);
        assertError(uploadResponse, HttpStatus.CONTENT_TOO_LARGE);
        assertError(unexpectedResponse, HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(unexpectedResponse.getBody().message()).doesNotContain("sensitive detail");
    }

    private void assertError(ResponseEntity<ApiResponse<Void>> response, HttpStatus expectedStatus) {
        assertThat(response.getStatusCode()).isEqualTo(expectedStatus);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().success()).isFalse();
        assertThat(response.getBody().data()).isNull();
        assertThat(response.getBody().httpStatus()).isEqualTo(expectedStatus.value());
    }
}
