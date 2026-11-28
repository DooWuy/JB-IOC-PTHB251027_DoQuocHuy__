package com.example.exhibition.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Table(
        name = "exhibitions",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_exhibitions_exhibition_name",
                columnNames = "exhibition_name"
        )
)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Exhibition {

    public static final short DEFAULT_STATUS = 1;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "exhibition_name", nullable = false, length = 100)
    private String exhibitionName;

    @Column(name = "booth_area", nullable = false)
    private Double boothArea;

    @Column(name = "area_unit", nullable = false, length = 10)
    private String areaUnit;

    @Column(name = "opening_date", nullable = false)
    private LocalDate openingDate;

    @Column(name = "duration", nullable = false)
    private Integer duration;

    @Column(name = "duration_unit", nullable = false, length = 10)
    private String durationUnit;

    @Column(name = "banner", nullable = false, length = 255)
    private String banner;

    @Column(name = "description", nullable = false, length = 255)
    private String description;

    @Builder.Default
    @Column(name = "status", nullable = false, columnDefinition = "SMALLINT DEFAULT 1")
    private Short status = DEFAULT_STATUS;


}
