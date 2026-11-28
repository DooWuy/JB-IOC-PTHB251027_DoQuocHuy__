package com.example.exhibition.mapper;

import com.example.exhibition.dto.request.ExhibitionCreateRequest;
import com.example.exhibition.dto.request.ExhibitionUpdateRequest;
import com.example.exhibition.dto.response.ExhibitionResponse;
import com.example.exhibition.entity.Exhibition;
import org.springframework.stereotype.Component;
// lớp mapper dto vs entity
@Component
public class ExhibitionMapper {

    public Exhibition toEntity(ExhibitionCreateRequest request) {
        return Exhibition.builder()
                .exhibitionName(request.exhibitionName())
                .boothArea(request.boothArea())
                .areaUnit(request.areaUnit())
                .openingDate(request.openingDate())
                .duration(request.duration())
                .durationUnit(request.durationUnit())
                .banner(request.banner())
                .description(request.description())
                .status(request.status() == null ? Exhibition.DEFAULT_STATUS : request.status())
                .build();
    }

    public void updateEntity(ExhibitionUpdateRequest request, Exhibition exhibition) {
        exhibition.setExhibitionName(request.exhibitionName());
        exhibition.setBoothArea(request.boothArea());
        exhibition.setAreaUnit(request.areaUnit());
        exhibition.setOpeningDate(request.openingDate());
        exhibition.setDuration(request.duration());
        exhibition.setDurationUnit(request.durationUnit());
        exhibition.setDescription(request.description());
    }

    public ExhibitionResponse toResponse(Exhibition exhibition) {
        return new ExhibitionResponse(
                exhibition.getId(),
                exhibition.getExhibitionName(),
                exhibition.getBoothArea(),
                exhibition.getAreaUnit(),
                exhibition.getOpeningDate(),
                exhibition.getDuration(),
                exhibition.getDurationUnit(),
                exhibition.getBanner(),
                exhibition.getDescription(),
                exhibition.getStatus()
        );
    }
}
