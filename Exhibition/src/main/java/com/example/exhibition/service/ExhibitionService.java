package com.example.exhibition.service;

import com.example.exhibition.dto.request.ExhibitionCreateRequest;
import com.example.exhibition.dto.request.ExhibitionUpdateRequest;
import com.example.exhibition.dto.request.StatusUpdateRequest;
import com.example.exhibition.dto.response.ExhibitionResponse;
import com.example.exhibition.dto.response.PageResponse;
import org.springframework.data.domain.Pageable;

public interface ExhibitionService {

    PageResponse<ExhibitionResponse> getAll(Pageable pageable);
// get by id
    ExhibitionResponse getById(Long id);

    ExhibitionResponse create(ExhibitionCreateRequest request);

    ExhibitionResponse update(Long id, ExhibitionUpdateRequest request);

    ExhibitionResponse updateStatus(Long id, StatusUpdateRequest request);

    PageResponse<ExhibitionResponse> search(String name, Short status, Pageable pageable);
}
