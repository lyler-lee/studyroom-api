package kr.ac.kopo.studyroom.service;

import kr.ac.kopo.studyroom.constant.ReservationStatus;
import kr.ac.kopo.studyroom.domain.Facility;
import kr.ac.kopo.studyroom.domain.Reservation;
import kr.ac.kopo.studyroom.domain.Room;
import kr.ac.kopo.studyroom.dto.PagingResponseDto;
import kr.ac.kopo.studyroom.dto.SortDataDto;
import kr.ac.kopo.studyroom.dto.room.*;
import kr.ac.kopo.studyroom.error.ErrorCode;
import kr.ac.kopo.studyroom.error.exception.ReservationException;
import kr.ac.kopo.studyroom.error.exception.RoomException;
import kr.ac.kopo.studyroom.jwt.JwtPrincipal;
import kr.ac.kopo.studyroom.repository.FacilityRepository;
import kr.ac.kopo.studyroom.repository.ReservationRepository;
import kr.ac.kopo.studyroom.repository.RoomRepository;
import kr.ac.kopo.studyroom.util.PagingUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Service
@RequiredArgsConstructor   // final 필드 생성자 → 스프링이 Repository 를 넣어 줌
@Transactional(readOnly = true)
public class RoomService {

    /** 정렬 요청 key → 엔티티 필드. 여기 없는 key 는 기본 정렬로 */
    private static final Map<String, String> SORT_KEYS = Map.of(
            "roomId", "roomId",
            "name", "name",
            "capacity", "capacity");
    private static final Sort DEFAULT_SORT = Sort.by(Sort.Direction.ASC, "roomId");
    /** 시간 조건을 쓰지 않을 때 자리만 채우는 값 (checkTime 이 false 라 비교에 쓰이지 않는다) */
    private static final LocalDateTime NO_TIME = LocalDateTime.of(2000, 1, 1, 0, 0);

    private final RoomRepository roomRepository;
    private final FacilityRepository facilityRepository;
    private final ReservationRepository reservationRepository;

    public List<FindAllRoomResponseDto> findAllRoom() {
        return roomRepository.findAllRoom();
    }

    public FindOneRoomResponseDto findOne(Long roomId) {
        return new FindOneRoomResponseDto(findRoom(roomId));
    }

    /**
     * 검색 (조건 + 페이지). 순서: 조건 정리 → 방 찾기(SQL 1번) → 시설 이름 붙이기(SQL 1번)
     */
    public PagingResponseDto<List<SearchRoomResponseDto>> search(
            RoomSearchConditionDto condition, SortDataDto sortData,
            int page, int limit) {
        Pageable pageable = PagingUtil.toPageable(
                page, limit, sortData, SORT_KEYS, DEFAULT_SORT);

        // ① 조건 정리: 안 보낸 조건은 "모든 방이 맞는 값"으로 바꾼다
        RoomSearchConditionDto c = Optional.ofNullable(condition)
                .orElse(RoomSearchConditionDto.EMPTY);
        String keyword = Optional.ofNullable(c.keyword())
                .map(String::trim)
                .orElse("");
        int minCapacity = Optional.ofNullable(c.minCapacity()).orElse(1);
        List<Long> facilityIds = Optional.ofNullable(c.facilityIds())
                .orElse(List.of())
                .stream().distinct().toList();
        // 시작·끝을 둘 다 보냈을 때만 "그 시간에 빈 방" 조건을 쓴다
        boolean checkTime = c.startAt() != null && c.endAt() != null;
        LocalDateTime startAt = checkTime ? c.startAt() : NO_TIME;
        LocalDateTime endAt = checkTime ? c.endAt() : NO_TIME;
        if (checkTime && !endAt.isAfter(startAt)) {
            throw new ReservationException(ErrorCode.INVALID_RESERVATION_TIME);
        }

        // ② 조건에 맞는 방 (이번 페이지만)
        Page<Room> result = roomRepository.search(
                keyword, minCapacity, facilityIds, facilityIds.size(),
                checkTime, startAt.toLocalTime(), endAt.toLocalTime(),
                startAt, endAt, ReservationStatus.RESERVED, pageable);

        // ③ 이번 페이지 방들의 시설 이름을 한 번에 읽어, 방 번호별로 묶는다
        //    { 1: [화이트보드, 멀티탭], 2: [화이트보드, 모니터, 멀티탭] }
        List<Long> roomIds = result.getContent().stream()
                .map(Room::getRoomId)
                .toList();
        Map<Long, List<String>> namesByRoom =
                roomRepository.findFacilityNames(roomIds).stream()
                        .collect(Collectors.groupingBy(
                                RoomFacilityNameDto::roomId,
                                Collectors.mapping(
                                        RoomFacilityNameDto::facilityName,
                                        Collectors.toList())));

        // ④ 방 + 시설 이름 → 응답 DTO
        List<SearchRoomResponseDto> rooms = result.getContent().stream()
                .map(room -> new SearchRoomResponseDto(room,
                        namesByRoom.getOrDefault(room.getRoomId(), List.of())))
                .toList();
        return new PagingResponseDto<>(rooms, result.getTotalElements());
    }

    /**
     * 방 하나의 하루 시간표. 여는 시각부터 닫는 시각까지 한 시간에 한 칸씩 만들고,
     * 칸마다 "그 시간과 겹치는 예약이 있나"를 본다.
     */
    public RoomTimetableResponseDto findTimetable(
            JwtPrincipal loginUser, Long roomId, LocalDate date) {
        Room room = findRoom(roomId);
        Long userId = loginUser.getUserId();
        List<Reservation> reservations =
                reservationRepository.findDayReservations(
                        roomId, ReservationStatus.RESERVED,
                        date.atStartOfDay(), date.plusDays(1).atStartOfDay());

        // 9시에 열고 21시에 닫으면 9시 칸부터 20시 칸까지 12칸
        int openHour = room.getOpenTime().getHour();
        int closeHour = room.getCloseTime().getHour();
        List<TimeSlotDto> slots = IntStream.range(openHour, closeHour)
                .mapToObj(hour -> toSlot(date, hour, reservations, userId))
                .toList();
        return new RoomTimetableResponseDto(
                room.getRoomId(), room.getName(), date,
                room.getOpenTime(), room.getCloseTime(), slots);
    }

    /** 한 칸 만들기: 겹치는 예약을 찾아(Optional) 있으면 예약된 칸, 없으면 빈 칸 */
    private TimeSlotDto toSlot(LocalDate date, int hour,
                               List<Reservation> reservations, Long userId) {
        LocalTime startTime = LocalTime.of(hour, 0);
        LocalTime endTime = startTime.plusHours(1);
        LocalDateTime from = date.atTime(startTime);
        LocalDateTime to = from.plusHours(1);

        Optional<Reservation> found = reservations.stream()
                .filter(r -> r.overlaps(from, to))
                .findFirst();
        return found
                .map(r -> TimeSlotDto.reserved(startTime, endTime, r, userId))
                .orElseGet(() -> TimeSlotDto.empty(startTime, endTime));
    }

    @Transactional
    public CreateRoomResponseDto save(CreateRoomRequestDto request) {
        if (roomRepository.existsByName(request.name())) {
            throw new RoomException(ErrorCode.DUPLICATED_ROOM_NAME);
        }
        checkOpenHours(request.openTime(), request.closeTime());
        Room room = Room.builder()
                .name(request.name())
                .capacity(request.capacity())
                .location(request.location())
                .description(request.description())
                .openTime(request.openTime())
                .closeTime(request.closeTime())
                .facilities(findFacilities(request.facilityIds()))
                .build();
        roomRepository.save(room);       // INSERT → 새 번호가 채워진다 (room_facilities 도 함께)
        return new CreateRoomResponseDto(room.getRoomId());
    }

    @Transactional
    public void updateRoom(Long roomId, UpdateRoomRequestDto request) {
        Room room = findRoom(roomId);
        if (roomRepository.existsByNameAndRoomIdNot(request.name(), roomId)) {
            throw new RoomException(ErrorCode.DUPLICATED_ROOM_NAME);
        }
        checkOpenHours(request.openTime(), request.closeTime());
        room.updateRoom(request.name(), request.capacity(), request.location(),
                request.description(), request.openTime(), request.closeTime(),
                findFacilities(request.facilityIds()));
        // save() 없음: 메서드가 끝날 때 JPA 가 바뀐 값을 UPDATE 한다 (변경 감지)
    }

    @Transactional
    public void deleteRoom(Long roomId) {
        Room room = findRoom(roomId);
        if (reservationRepository.existsByRoom_RoomId(roomId)) {
            throw new RoomException(ErrorCode.ROOM_IN_USE);
        }
        roomRepository.delete(room);
    }

    /** 여러 메서드가 같이 쓰는 "찾고, 없으면 404" */
    private Room findRoom(Long roomId) {
        return roomRepository.findById(roomId)
                .orElseThrow(() -> new RoomException(ErrorCode.NOT_FOUND_ROOM));
    }

    /** 운영 시간은 정시(00분)이고, 닫는 시각이 여는 시각보다 늦어야 한다 */
    private void checkOpenHours(LocalTime openTime, LocalTime closeTime) {
        boolean onTheHour = openTime.getMinute() == 0 && closeTime.getMinute() == 0;
        if (!onTheHour || !closeTime.isAfter(openTime)) {
            throw new RoomException(ErrorCode.INVALID_OPEN_HOURS);
        }
    }

    /** 시설 번호 목록 → 시설 엔티티 묶음. 없는 번호가 섞여 있으면 404 */
    private Set<Facility> findFacilities(List<Long> facilityIds) {
        if (facilityIds == null || facilityIds.isEmpty()) {
            return new HashSet<>();
        }
        Set<Long> ids = new HashSet<>(facilityIds);     // 같은 번호를 두 번 보내도 한 번만
        List<Facility> found = facilityRepository.findAllById(ids);
        if (found.size() != ids.size()) {
            throw new RoomException(ErrorCode.NOT_FOUND_FACILITY);
        }
        return new HashSet<>(found);
    }
}
