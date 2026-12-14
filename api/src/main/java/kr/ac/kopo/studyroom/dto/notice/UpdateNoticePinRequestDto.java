package kr.ac.kopo.studyroom.dto.notice;

import jakarta.validation.constraints.NotNull;

public record UpdateNoticePinRequestDto(@NotNull Boolean pinned) {
}
