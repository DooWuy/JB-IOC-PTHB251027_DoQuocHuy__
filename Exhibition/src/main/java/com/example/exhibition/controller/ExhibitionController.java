package com.example.exhibition.controller;

import com.example.exhibition.dto.request.ExhibitionCreateRequest;
import com.example.exhibition.dto.request.ExhibitionUpdateRequest;
import com.example.exhibition.dto.request.StatusUpdateRequest;
import com.example.exhibition.dto.response.ApiResponse;
import com.example.exhibition.dto.response.ExhibitionResponse;
import com.example.exhibition.dto.response.PageResponse;
import com.example.exhibition.service.ExhibitionService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Positive;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/exhibitions")
public class ExhibitionController {

    private static final int PAGE_SIZE = 5;

    private final ExhibitionService exhibitionService;

    public ExhibitionController(ExhibitionService exhibitionService) {
        this.exhibitionService = exhibitionService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<ExhibitionResponse>>> getAll(
            @RequestParam(defaultValue = "0")
            @Min(value = 0, message = "Số trang phải lớn hơn hoặc bằng 0") int page
    ) {
        Pageable pageable = createPageable(page);
        PageResponse<ExhibitionResponse> data = exhibitionService.getAll(pageable);

        return ApiResponse.success(
                "Lấy danh sách triển lãm thành công",
                data,
                HttpStatus.OK
        ).toResponseEntity();
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<PageResponse<ExhibitionResponse>>> search(
            @RequestParam(required = false) String name,
            @RequestParam(required = false)
            @Min(value = 0, message = "Trạng thái chỉ nhận giá trị từ 0 đến 2")
            @Max(value = 2, message = "Trạng thái chỉ nhận giá trị từ 0 đến 2") Short status,
            @RequestParam(defaultValue = "0")
            @Min(value = 0, message = "Số trang phải lớn hơn hoặc bằng 0") int page
    ) {
        PageResponse<ExhibitionResponse> data = exhibitionService.search(
                name,
                status,
                createPageable(page)
        );
        return ApiResponse.success(
                "Tìm kiếm triển lãm thành công",
                data,
                HttpStatus.OK
        ).toResponseEntity();
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ExhibitionResponse>> getById(
            @PathVariable
            @Positive(message = "Id triển lãm phải lớn hơn 0") Long id
    ) {
        ExhibitionResponse data = exhibitionService.getById(id);
        return ApiResponse.success(
                "Lấy thông tin triển lãm thành công",
                data,
                HttpStatus.OK
        ).toResponseEntity();
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ExhibitionResponse>> create(
            @Valid @RequestBody ExhibitionCreateRequest request
    ) {
        ExhibitionResponse data = exhibitionService.create(request);
        return ApiResponse.success(
                "Thêm triển lãm thành công",
                data,
                HttpStatus.CREATED
        ).toResponseEntity();
    }

    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<ExhibitionResponse>> update(
            @PathVariable
            @Positive(message = "Id triển lãm phải lớn hơn 0") Long id,
            @Valid @RequestPart("data") ExhibitionUpdateRequest request,
            @RequestPart(value = "banner", required = false) MultipartFile banner
    ) {
        ExhibitionResponse data = exhibitionService.update(id, request, banner);
        return ApiResponse.success(
                "Cập nhật triển lãm thành công",
                data,
                HttpStatus.OK
        ).toResponseEntity();
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ApiResponse<ExhibitionResponse>> updateStatus(
            @PathVariable
            @Positive(message = "Id triển lãm phải lớn hơn 0") Long id,
            @Valid @RequestBody StatusUpdateRequest request
    ) {
        ExhibitionResponse data = exhibitionService.updateStatus(id, request);
        return ApiResponse.success(
                "Cập nhật trạng thái triển lãm thành công",
                data,
                HttpStatus.OK
        ).toResponseEntity();
    }

    private Pageable createPageable(int page) {
        // chỉ list ra 5 phần từ mỗi trang .
        return PageRequest.of(
                page,
                PAGE_SIZE,
                Sort.by(Sort.Direction.DESC, "id")
        );
    }
}
