package com.example.project4.dto;

import com.example.project4.enums.Gender;

import java.time.LocalDate;

public record StudentResponseDTO(
        Long id,
        String firstName,
        String lastName,
        Boolean isDeleted
) {}