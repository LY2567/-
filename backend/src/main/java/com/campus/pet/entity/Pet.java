package com.campus.pet.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "pet")
public class Pet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long ownerId;

    @Column(nullable = false, length = 32)
    private String name;

    /** CAT / DOG / OTHER */
    @Column(nullable = false, length = 16)
    private String species;

    @Column(length = 32)
    private String breed;

    private LocalDate birthday;

    @Column(precision = 5, scale = 2)
    private BigDecimal weight;

    private Boolean vaccinated = Boolean.FALSE;

    private Boolean sterilized = Boolean.FALSE;

    @Column(length = 200)
    private String allergy;

    @Column(length = 200)
    private String medicine;

    /** 性格标签，逗号分隔：亲人,怕生,拆家... */
    @Column(length = 100)
    private String personalityTags;

    @Column(length = 255)
    private String avatar;

    /** 多图，逗号分隔 */
    @Column(length = 1000)
    private String images;

    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();
}
