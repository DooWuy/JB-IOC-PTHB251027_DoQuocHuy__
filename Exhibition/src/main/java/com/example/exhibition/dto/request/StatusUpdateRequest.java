package com.example.exhibition.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record StatusUpdateRequest(
        @NotNull(message = "Trạng thái không được để trống")
        @Min(value = 0, message = "Trạng thái chỉ nhận giá trị từ 0 đến 2")
        @Max(value = 2, message = "Trạng thái chỉ nhận giá trị từ 0 đến 2")
        Short status
) {
}
