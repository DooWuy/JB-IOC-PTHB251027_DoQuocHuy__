package com.example.exhibition.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record ExhibitionCreateRequest(
        @NotBlank(message = "Tên triển lãm ko để trống")
        @Size(max = 100, message = "Tên triển lãm kho vượt quá 100 ký tự")
        String exhibitionName,

        @NotNull(message = "Diện tích gian hàng ko để trống")
        @Positive(message = "Diện tích gian hàng phải > 0")
        Double boothArea,

        @NotBlank(message = " diện tích ko để trống")
        @Size(max = 10, message = " diện tích ko vượt quá 10 ký tự")
        String areaUnit,

        @NotNull(message = "Ngày khai mạc ko để trống")
        LocalDate openingDate,

        @NotNull(message = "Thời lượng ko để trống")
        @Positive(message = "Thời lượng phải lớn hơn 0")
        Integer duration,

        @NotBlank(message = "Đơn vị thời lượng ko  để trống")
        @Size(max = 10, message = "Đơn vị thời lượng ko  vượt quá 10 ký tự")
        String durationUnit,

        @NotBlank(message = "Banner không được để trống")
        @Size(max = 255, message = "Đường dẫn banner kovượt quá 255 ký tự")
        String banner,

        @NotBlank(message = "Mô tả ko để trống")
        @Size(max = 255, message = "Mô tả ko vượt quá 255 ký tự")
        String description,

        @Min(value = 0, message = "Trạng thái chỉ nhận giá trị từ 0 đến 2")
        @Max(value = 2, message = "Trạng thái chỉ nhận giá trị từ 0 đến 2")
        Short status
) {
}
