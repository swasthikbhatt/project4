package com.example.project4.entity;

import com.example.project4.audit.Auditable;
import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import jakarta.validation.constraints.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.io.Serializable;
import java.math.BigDecimal;

@MappedSuperclass
@NoArgsConstructor
@SuperBuilder(toBuilder = true)
@Getter
@Setter
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)                  // no callSuper, it extends nothing now
public abstract class Occupation extends Auditable implements Serializable
{
    private static final long serialVersionUID = 1L;

    @NotBlank(message = "Occupation name cannot be blank")
    @Size(max = 100, message = "Occupation name must be at most 100 characters")
    @Column(name = "parent_occupation_name", nullable = false, length = 100)
    private String occupationName;

    @NotNull(message = "Occupation level is required")
    @Positive(message = "Occupation level must be greater than 0")
    @Column(name = "parent_occupation_level", nullable = false)
    private Integer occupationLevel;

    @PositiveOrZero(message = "Average salary cannot be negative")
    @Digits(integer = 10, fraction = 2, message = "Salary must have at most 10 digits before and 2 after the decimal point")
    @Column(name = "parent_occupation_average_salary_in_market", precision = 12, scale = 2)
    private BigDecimal occupationAverageSalaryInMarket;
}