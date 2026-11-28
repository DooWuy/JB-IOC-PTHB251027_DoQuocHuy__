package com.example.exhibition.mapper;

import com.example.exhibition.dto.request.ExhibitionCreateRequest;
import com.example.exhibition.dto.request.ExhibitionUpdateRequest;
import com.example.exhibition.dto.response.ExhibitionResponse;
import com.example.exhibition.entity.Exhibition;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class ExhibitionMapperTest {

    private final ExhibitionMapper mapper = new ExhibitionMapper();

    @Test
    void toEntityAppliesDefaultStatusWhenRequestStatusIsNull() {
        ExhibitionCreateRequest request = new ExhibitionCreateRequest(
                "Vietnam Expo",
                120.5,
                "m2",
                LocalDate.of(2026, 12, 1),
                3,
                "days",
                "/uploads/banners/expo.jpg",
                "International exhibition",
                null
        );

        Exhibition result = mapper.toEntity(request);

        assertThat(result.getExhibitionName()).isEqualTo(request.exhibitionName());
        assertThat(result.getBoothArea()).isEqualTo(request.boothArea());
        assertThat(result.getStatus()).isEqualTo(Exhibition.DEFAULT_STATUS);
    }

    @Test
    void updateEntityKeepsBannerAndStatusManagedByDedicatedFlows() {
        Exhibition exhibition = Exhibition.builder()
                .banner("/uploads/banners/old.jpg")
                .status((short) 1)
                .build();
        ExhibitionUpdateRequest request = new ExhibitionUpdateRequest(
                "Updated Expo",
                200.0,
                "m2",
                LocalDate.of(2026, 12, 10),
                5,
                "days",
                "Updated description"
        );

        mapper.updateEntity(request, exhibition);

        assertThat(exhibition.getExhibitionName()).isEqualTo(request.exhibitionName());
        assertThat(exhibition.getDescription()).isEqualTo(request.description());
        assertThat(exhibition.getBanner()).isEqualTo("/uploads/banners/old.jpg");
        assertThat(exhibition.getStatus()).isEqualTo((short) 1);
    }

    @Test
    void toResponseMapsEveryPublicField() {
        Exhibition exhibition = Exhibition.builder()
                .id(10L)
                .exhibitionName("Vietnam Expo")
                .boothArea(120.5)
                .areaUnit("m2")
                .openingDate(LocalDate.of(2026, 12, 1))
                .duration(3)
                .durationUnit("days")
                .banner("/uploads/banners/expo.jpg")
                .description("International exhibition")
                .status((short) 1)
                .build();

        ExhibitionResponse response = mapper.toResponse(exhibition);

        assertThat(response).isEqualTo(new ExhibitionResponse(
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
        ));
    }
}
