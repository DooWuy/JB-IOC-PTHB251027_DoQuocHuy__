package com.example.exhibition.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record ExhibitionUpdateRequest(
        @NotBlank(message = "Tên triển lãm ko để trống")
        @Size(max = 100, message = "Tên triển lãm không được vượt quá 100 ký tự")
        String exhibitionName,

        @NotNull(message = "Diện tích gian hàng không được để trống")
        @Positive(message = "Diện tích gian hàng phải lớn hơn 0")
        Double boothArea,

        @NotBlank(message = "Đơn vị diện tích không được để trống")
        @Size(max = 10, message = "Đơn vị diện tích không được vượt quá 10 ký tự")
        String areaUnit,

        @NotNull(message = "Ngày khai mạc không được để trống")
        LocalDate openingDate,

        @NotNull(message = "Thời lượng không được để trống")
        @Positive(message = "Thời lượng phải lớn hơn 0")
        Integer duration,

        @NotBlank(message = "Đơn vị thời lượng không được để trống")
        @Size(max = 10, message = "Đơn vị thời lượng không được vượt quá 10 ký tự")
        String durationUnit,

        @NotBlank(message = "Mô tả không được để trống")
        @Size(max = 255, message = "Mô tả không được vượt quá 255 ký tự")
        String description
) {
}
