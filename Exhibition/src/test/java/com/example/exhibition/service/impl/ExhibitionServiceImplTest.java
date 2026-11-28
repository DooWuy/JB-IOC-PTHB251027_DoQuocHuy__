package com.example.exhibition.service.impl;

import com.example.exhibition.dto.request.ExhibitionCreateRequest;
import com.example.exhibition.dto.request.ExhibitionUpdateRequest;
import com.example.exhibition.dto.request.StatusUpdateRequest;
import com.example.exhibition.dto.response.ExhibitionResponse;
import com.example.exhibition.dto.response.PageResponse;
import com.example.exhibition.entity.Exhibition;
import com.example.exhibition.exception.DuplicateResourceException;
import com.example.exhibition.exception.InvalidStatusTransitionException;
import com.example.exhibition.exception.ResourceNotFoundException;
import com.example.exhibition.mapper.ExhibitionMapper;
import com.example.exhibition.repository.ExhibitionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;

import java.lang.reflect.Method;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ExhibitionServiceImplTest {

    @Mock
    private ExhibitionRepository exhibitionRepository;

    private ExhibitionServiceImpl exhibitionService;

    @BeforeEach
    void setUp() {
        exhibitionService = new ExhibitionServiceImpl(exhibitionRepository, new ExhibitionMapper());
    }

    @Test
    void createRejectsDuplicateNameAfterTrimming() {
        ExhibitionCreateRequest request = createRequest("  Vietnam Expo  ");
        when(exhibitionRepository.existsByExhibitionNameIgnoreCase("Vietnam Expo")).thenReturn(true);

        assertThatThrownBy(() -> exhibitionService.create(request))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessage("Tên triển lãm đã tồn tại");

        verify(exhibitionRepository, never()).save(any());
    }

    @Test
    void createNormalizesNameAndReturnsSavedData() {
        ExhibitionCreateRequest request = createRequest("  Vietnam Expo  ");
        when(exhibitionRepository.existsByExhibitionNameIgnoreCase("Vietnam Expo")).thenReturn(false);
        when(exhibitionRepository.save(any(Exhibition.class))).thenAnswer(invocation -> {
            Exhibition saved = invocation.getArgument(0);
            saved.setId(1L);
            return saved;
        });

        ExhibitionResponse response = exhibitionService.create(request);

        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.exhibitionName()).isEqualTo("Vietnam Expo");
        assertThat(response.status()).isEqualTo(Exhibition.DEFAULT_STATUS);
    }

    @Test
    void updateChecksDuplicateNameWhileExcludingCurrentId() {
        Exhibition existing = exhibition(5L, "Old Expo", (short) 1);
        ExhibitionUpdateRequest request = updateRequest("  New Expo  ");
        when(exhibitionRepository.findById(5L)).thenReturn(Optional.of(existing));
        when(exhibitionRepository.existsByExhibitionNameIgnoreCaseAndIdNot("New Expo", 5L))
                .thenReturn(false);
        when(exhibitionRepository.save(existing)).thenReturn(existing);

        ExhibitionResponse response = exhibitionService.update(5L, request);

        assertThat(response.exhibitionName()).isEqualTo("New Expo");
        verify(exhibitionRepository)
                .existsByExhibitionNameIgnoreCaseAndIdNot("New Expo", 5L);
    }

    @Test
    void updateRejectsNameOwnedByAnotherExhibition() {
        Exhibition existing = exhibition(5L, "Old Expo", (short) 1);
        ExhibitionUpdateRequest request = updateRequest("Other Expo");
        when(exhibitionRepository.findById(5L)).thenReturn(Optional.of(existing));
        when(exhibitionRepository.existsByExhibitionNameIgnoreCaseAndIdNot("Other Expo", 5L))
                .thenReturn(true);

        assertThatThrownBy(() -> exhibitionService.update(5L, request))
                .isInstanceOf(DuplicateResourceException.class);

        verify(exhibitionRepository, never()).save(any());
    }

    @Test
    void getByIdThrowsWhenExhibitionDoesNotExist() {
        when(exhibitionRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> exhibitionService.getById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void searchUsesCombinedQueryWhenNameAndStatusAreProvided() {
        Pageable pageable = PageRequest.of(0, 5);
        Exhibition matching = exhibition(1L, "Vietnam Expo", (short) 1);
        when(exhibitionRepository.findByExhibitionNameContainingIgnoreCaseAndStatus(
                "Vietnam",
                (short) 1,
                pageable
        )).thenReturn(new PageImpl<>(List.of(matching), pageable, 1));

        PageResponse<ExhibitionResponse> result = exhibitionService.search(
                "  Vietnam  ",
                (short) 1,
                pageable
        );

        assertThat(result.content()).extracting(ExhibitionResponse::id).containsExactly(1L);
        verify(exhibitionRepository).findByExhibitionNameContainingIgnoreCaseAndStatus(
                "Vietnam",
                (short) 1,
                pageable
        );
    }

    @Test
    void searchWithoutFiltersFallsBackToFindAll() {
        Pageable pageable = PageRequest.of(0, 5);
        when(exhibitionRepository.findAll(pageable))
                .thenReturn(new PageImpl<>(List.of(), pageable, 0));

        PageResponse<ExhibitionResponse> result = exhibitionService.search("  ", null, pageable);

        assertThat(result.content()).isEmpty();
        verify(exhibitionRepository).findAll(pageable);
    }

    @Test
    void updateStatusRejectsFinishedExhibition() {
        Exhibition finished = exhibition(2L, "Finished Expo", (short) 2);
        when(exhibitionRepository.findById(2L)).thenReturn(Optional.of(finished));

        assertThatThrownBy(() -> exhibitionService.updateStatus(
                2L,
                new StatusUpdateRequest((short) 0)
        )).isInstanceOf(InvalidStatusTransitionException.class);

        verify(exhibitionRepository, never()).save(any());
    }

    @Test
    void serviceUsesReadOnlyTransactionByDefaultAndWriteTransactionsForMutations()
            throws NoSuchMethodException {
        Transactional classTransaction = ExhibitionServiceImpl.class.getAnnotation(Transactional.class);
        Method createMethod = ExhibitionServiceImpl.class.getMethod(
                "create",
                ExhibitionCreateRequest.class
        );
        Transactional createTransaction = createMethod.getAnnotation(Transactional.class);

        assertThat(classTransaction).isNotNull();
        assertThat(classTransaction.readOnly()).isTrue();
        assertThat(createTransaction).isNotNull();
        assertThat(createTransaction.readOnly()).isFalse();
    }

    private ExhibitionCreateRequest createRequest(String name) {
        return new ExhibitionCreateRequest(
                name,
                120.5,
                "m2",
                LocalDate.of(2026, 12, 1),
                3,
                "days",
                "/uploads/expo.jpg",
                "International exhibition",
                null
        );
    }

    private ExhibitionUpdateRequest updateRequest(String name) {
        return new ExhibitionUpdateRequest(
                name,
                200.0,
                "m2",
                LocalDate.of(2026, 12, 10),
                5,
                "days",
                "Updated description"
        );
    }

    private Exhibition exhibition(Long id, String name, short status) {
        return Exhibition.builder()
                .id(id)
                .exhibitionName(name)
                .boothArea(120.5)
                .areaUnit("m2")
                .openingDate(LocalDate.of(2026, 12, 1))
                .duration(3)
                .durationUnit("days")
                .banner("/uploads/expo.jpg")
                .description("International exhibition")
                .status(status)
                .build();
    }
}
