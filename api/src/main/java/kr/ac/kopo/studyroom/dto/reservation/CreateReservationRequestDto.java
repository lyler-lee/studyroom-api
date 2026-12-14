package kr.ac.kopo.studyroom.dto.reservation;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

/** 예약자는 받지 않는다 — 토큰의 userId 가 예약자다 (남의 이름으로 예약 못 하게) */
public record CreateReservationRequestDto(
        @NotNull Long roomId,
        @NotNull @Min(1) Integer headCount,
        @NotBlank @Size(max = 100) String purpose,
        @NotNull LocalDateTime startAt,
        @NotNull LocalDateTime endAt
) {}
