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
import com.example.exhibition.service.ExhibitionService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class ExhibitionServiceImpl implements ExhibitionService {

    private static final short FINISHED_STATUS = 2;

    private final ExhibitionRepository exhibitionRepository;
    private final ExhibitionMapper exhibitionMapper;

    public ExhibitionServiceImpl(
            ExhibitionRepository exhibitionRepository,
            ExhibitionMapper exhibitionMapper
    ) {
        this.exhibitionRepository = exhibitionRepository;
        this.exhibitionMapper = exhibitionMapper;
    }

    @Override
    public PageResponse<ExhibitionResponse> getAll(Pageable pageable) {
        return toPageResponse(exhibitionRepository.findAll(pageable));
    }

    @Override
    public ExhibitionResponse getById(Long id) {
        return exhibitionMapper.toResponse(findExhibition(id));
    }

    @Override
    @Transactional
    public ExhibitionResponse create(ExhibitionCreateRequest request) {
        String normalizedName = normalizeName(request.exhibitionName());
        if (exhibitionRepository.existsByExhibitionNameIgnoreCase(normalizedName)) {
            throw new DuplicateResourceException("Tên  đã tồn tại");
        }

        Exhibition exhibition = exhibitionMapper.toEntity(request);
        exhibition.setExhibitionName(normalizedName);
        return exhibitionMapper.toResponse(exhibitionRepository.save(exhibition));
    }

    @Override
    @Transactional
    public ExhibitionResponse update(Long id, ExhibitionUpdateRequest request) {
        Exhibition exhibition = findExhibition(id);
        String normalizedName = normalizeName(request.exhibitionName());

        // Loại trừ bản ghi hiện tại để người dùng được giữ nguyên tên cũ.
        if (exhibitionRepository.existsByExhibitionNameIgnoreCaseAndIdNot(normalizedName, id)) {
            throw new DuplicateResourceException("Tên đã được sử dụng bởi triển lãm khác");
        }

        exhibitionMapper.updateEntity(request, exhibition);
        exhibition.setExhibitionName(normalizedName);
        return exhibitionMapper.toResponse(exhibitionRepository.save(exhibition));
    }

    @Override
    @Transactional
    public ExhibitionResponse updateStatus(Long id, StatusUpdateRequest request) {
        Exhibition exhibition = findExhibition(id);

        // Trạng thái 2 là trạng thái kết thúc và không được phép thay đổi nữa.
        if (exhibition.getStatus() == FINISHED_STATUS) {
            throw new InvalidStatusTransitionException(
                    "Triển lãm đã kết thúc nên không thể thay đổi trạng thái"
            );
        }

        exhibition.setStatus(request.status());
        return exhibitionMapper.toResponse(exhibitionRepository.save(exhibition));
    }

    @Override
    public PageResponse<ExhibitionResponse> search(String name, Short status, Pageable pageable) {
        String normalizedName = name == null ? "" : name.trim();
        boolean hasName = !normalizedName.isEmpty();
        boolean hasStatus = status != null;

        Page<Exhibition> result;
        if (hasName && hasStatus) {
            result = exhibitionRepository.findByExhibitionNameContainingIgnoreCaseAndStatus(
                    normalizedName,
                    status,
                    pageable
            );
        } else if (hasName) {
            result = exhibitionRepository.findByExhibitionNameContainingIgnoreCase(normalizedName, pageable);
        } else if (hasStatus) {
            result = exhibitionRepository.findByStatus(status, pageable);
        } else {
            result = exhibitionRepository.findAll(pageable);
        }

        return toPageResponse(result);
    }

    private Exhibition findExhibition(Long id) {
        return exhibitionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Không tìm thấy triển lãm có id: " + id
                ));
    }

    private PageResponse<ExhibitionResponse> toPageResponse(Page<Exhibition> page) {
        return PageResponse.from(page.map(exhibitionMapper::toResponse));
    }

    private String normalizeName(String exhibitionName) {
        return exhibitionName.trim();
    }
}
