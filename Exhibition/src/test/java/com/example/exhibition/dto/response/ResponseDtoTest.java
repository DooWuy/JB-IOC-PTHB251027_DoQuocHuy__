package com.example.exhibition.dto.response;

import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class ResponseDtoTest {

    @Test
    void successResponseKeepsBodyAndHttpStatusInSync() {
        ApiResponse<String> body = ApiResponse.success("Created", "result", HttpStatus.CREATED);

        ResponseEntity<ApiResponse<String>> response = body.toResponseEntity();

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isSameAs(body);
        assertThat(body.success()).isTrue();
        assertThat(body.httpStatus()).isEqualTo(201);
        assertThat(body.errors()).isNull();
    }

    @Test
    void errorResponseDefensivelyCopiesErrors() {
        Map<String, String> errors = new java.util.HashMap<>();
        errors.put("exhibitionName", "Required");

        ApiResponse<Void> body = ApiResponse.error("Invalid data", errors, HttpStatus.BAD_REQUEST);
        errors.put("status", "Invalid");

        assertThat(body.success()).isFalse();
        assertThat(body.data()).isNull();
        assertThat(body.errors()).isEqualTo(Map.of("exhibitionName", "Required"));
        assertThat(body.httpStatus()).isEqualTo(400);
    }

    @Test
    void pageResponseExposesStablePaginationMetadata() {
        PageImpl<String> source = new PageImpl<>(
                List.of("A", "B"),
                PageRequest.of(1, 5),
                12
        );

        PageResponse<String> result = PageResponse.from(source);

        assertThat(result.content()).containsExactly("A", "B");
        assertThat(result.page()).isEqualTo(1);
        assertThat(result.size()).isEqualTo(5);
        assertThat(result.totalElements()).isEqualTo(12);
        assertThat(result.totalPages()).isEqualTo(3);
        assertThat(result.first()).isFalse();
        assertThat(result.last()).isFalse();
    }
}
