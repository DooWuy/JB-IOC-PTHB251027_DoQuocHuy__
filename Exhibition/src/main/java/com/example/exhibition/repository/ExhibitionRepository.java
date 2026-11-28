package com.example.exhibition.repository;

import com.example.exhibition.entity.Exhibition;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ExhibitionRepository extends JpaRepository<Exhibition, Long> {
// check ten trung khong phân biet hoa thuong
    boolean existsByExhibitionNameIgnoreCase(String exhibitionName);
// check ten trung khong phan biet hoa thuong khi update nhung tru id hien tai
    boolean existsByExhibitionNameIgnoreCaseAndIdNot(String exhibitionName, Long id);
// search theo ten ko phan biet hoa thuong
    Page<Exhibition> findByExhibitionNameContainingIgnoreCase(String exhibitionName, Pageable pageable);
// search theo trang thai
    Page<Exhibition> findByStatus(Short status, Pageable pageable);
// search theo ten va trang thai kong phan biet hoa thuong kem phan trang
    Page<Exhibition> findByExhibitionNameContainingIgnoreCaseAndStatus(
            String exhibitionName,
            Short status,
            Pageable pageable
    );
}
