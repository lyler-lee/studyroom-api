package kr.ac.kopo.studyroom.dto.reservation;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

/** 예약 변경: 방은 바꾸지 않는다. 인원·목적·시간만 */
public record UpdateReservationRequestDto(
        @NotNull @Min(1) Integer headCount,
        @NotBlank @Size(max = 100) String purpose,
        @NotNull LocalDateTime startAt,
        @NotNull LocalDateTime endAt
) {}
