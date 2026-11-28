package com.example.exhibition.dto.response;

import java.time.LocalDate;

public record ExhibitionResponse(
        Long id,
        String exhibitionName,
        Double boothArea,
        String areaUnit,
        LocalDate openingDate,
        Integer duration,
        String durationUnit,
        String banner,
        String description,
        Short status
) {
}
