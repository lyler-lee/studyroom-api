package kr.ac.kopo.studyroom.dto.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** 회원가입 요청. @Valid 가 붙은 Controller 파라미터면 아래 규칙을 어길 때 400 INVALID_REQUEST */
public record SignupRequestDto(
        @NotBlank @Email @Size(max = 100) String email,
        @NotBlank @Size(min = 8, max = 50) String password,
        @NotBlank @Size(max = 30) String name
) {}
