package kr.ac.kopo.studyroom.dto.notice;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateNoticeRequestDto(
        @NotBlank @Size(max = 200) String title,
        @NotBlank String content,
        Boolean pinned
) {}
