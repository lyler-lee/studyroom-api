package kr.ac.kopo.studyroom.dto.room;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalTime;
import java.util.List;

/** 운영 시간은 "09:00" 모양으로 받는다. facilityIds 는 없어도 된다 (시설 없는 방) */
public record CreateRoomRequestDto(
        @NotBlank @Size(max = 50) String name,
        @NotNull @Min(1) Integer capacity,
        @NotBlank @Size(max = 100) String location,
        @Size(max = 200) String description,
        @NotNull LocalTime openTime,
        @NotNull LocalTime closeTime,
        List<Long> facilityIds
) {}
