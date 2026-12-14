package kr.ac.kopo.studyroom.dto.auth;

import jakarta.validation.constraints.NotBlank;

public record LoginUserRequestDto(
        @NotBlank String email,
        @NotBlank String password
) {}
