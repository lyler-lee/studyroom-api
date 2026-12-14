package kr.ac.kopo.studyroom.service;

import kr.ac.kopo.studyroom.constant.ReservationStatus;
import kr.ac.kopo.studyroom.domain.Reservation;
import kr.ac.kopo.studyroom.domain.Room;
import kr.ac.kopo.studyroom.dto.stats.HourStatResponseDto;
import kr.ac.kopo.studyroom.dto.stats.RoomUsageStatResponseDto;
import kr.ac.kopo.studyroom.error.ErrorCode;
import kr.ac.kopo.studyroom.error.exception.StatsException;
import kr.ac.kopo.studyroom.repository.ReservationRepository;
import kr.ac.kopo.studyroom.repository.RoomRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StatsService {

    private final ReservationRepository reservationRepository;
    private final RoomRepository roomRepository;

    /**
     * 방별 이용 통계. 기간 안의 예약을 한 번에 읽어 자바에서 방 번호별로 묶고 센다.
     * 예약이 한 건도 없는 방도 0 으로 나온다. 이용 시간이 많은 방부터.
     */
    public List<RoomUsageStatResponseDto> findRoomUsage(LocalDate from, LocalDate to) {
        checkPeriod(from, to);
        List<Reservation> reservations = reservationRepository.findAllForStats(
                from.atStartOfDay(), to.plusDays(1).atStartOfDay());

        // { 방 번호: [그 방의 예약들] }
        Map<Long, List<Reservation>> byRoom = reservations.stream()
                .collect(Collectors.groupingBy(r -> r.getRoom().getRoomId()));

        return roomRepository.findAll(Sort.by("roomId")).stream()
                .map(room -> toStat(room, byRoom.getOrDefault(room.getRoomId(), List.of())))
                .sorted(Comparator
                        .comparingLong(RoomUsageStatResponseDto::totalHours).reversed()
                        .thenComparing(RoomUsageStatResponseDto::roomId))
                .toList();
    }

    /** 방 하나의 예약 목록 → 통계 한 줄 */
    private RoomUsageStatResponseDto toStat(Room room, List<Reservation> reservations) {
        long canceledCount = reservations.stream()
                .filter(Reservation::isCanceled)
                .count();
        long totalHours = reservations.stream()
                .filter(r -> !r.isCanceled())
                .mapToLong(Reservation::hours)
                .sum();
        return new RoomUsageStatResponseDto(room.getRoomId(), room.getName(),
                reservations.size() - canceledCount, canceledCount, totalHours);
    }

    /** 몇 시에 시작한 예약이 많은가. 이번에는 세는 일을 DB 에 맡긴다 (GROUP BY) */
    public List<HourStatResponseDto> findBusyHours(LocalDate from, LocalDate to) {
        checkPeriod(from, to);
        return reservationRepository.countByStartHour(ReservationStatus.RESERVED,
                from.atStartOfDay(), to.plusDays(1).atStartOfDay());
    }

    private void checkPeriod(LocalDate from, LocalDate to) {
        if (from.isAfter(to)) {
            throw new StatsException(ErrorCode.INVALID_PERIOD);
        }
    }
}
