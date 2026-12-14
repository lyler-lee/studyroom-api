package kr.ac.kopo.studyroom.service;

import kr.ac.kopo.studyroom.constant.BoardMessageType;
import kr.ac.kopo.studyroom.constant.ReservationStatus;
import kr.ac.kopo.studyroom.domain.Reservation;
import kr.ac.kopo.studyroom.domain.Room;
import kr.ac.kopo.studyroom.domain.Users;
import kr.ac.kopo.studyroom.dto.PagingResponseDto;
import kr.ac.kopo.studyroom.dto.SortDataDto;
import kr.ac.kopo.studyroom.dto.reservation.*;
import kr.ac.kopo.studyroom.error.ErrorCode;
import kr.ac.kopo.studyroom.error.exception.ReservationException;
import kr.ac.kopo.studyroom.error.exception.RoomException;
import kr.ac.kopo.studyroom.error.exception.UserException;
import kr.ac.kopo.studyroom.jwt.JwtPrincipal;
import kr.ac.kopo.studyroom.repository.ReservationRepository;
import kr.ac.kopo.studyroom.repository.RoomRepository;
import kr.ac.kopo.studyroom.repository.UsersRepository;
import kr.ac.kopo.studyroom.socket.ReservationEvent;
import kr.ac.kopo.studyroom.util.PagingUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReservationService {

    /** 정렬 요청 key → 엔티티 필드. 여기 없는 key 는 기본 정렬로 */
    private static final Map<String, String> SORT_KEYS = Map.of(
            "reservationId", "reservationId",
            "startAt", "startAt",
            "roomName", "room.name");
    private static final Sort DEFAULT_SORT = Sort.by(Sort.Direction.ASC, "startAt");
    private static final LocalDateTime MIN = LocalDateTime.of(2000, 1, 1, 0, 0);
    private static final LocalDateTime MAX = LocalDateTime.of(3000, 1, 1, 0, 0);
    /** 새 예약의 겹침 검사에서 "빼고 볼 예약 번호"가 없다는 뜻 (0번 예약은 없다) */
    private static final Long NO_EXCEPT = 0L;

    private final ReservationRepository reservationRepository;
    private final RoomRepository roomRepository;
    private final UsersRepository usersRepository;
    private final ApplicationEventPublisher eventPublisher;

    /**
     * 예약하기. 검사 순서가 곧 응답 코드다.
     * 시간 순서(400) → 정시 단위(400) → 방 있음(404) → 운영 시간(400) → 정원(400) → 겹침(409) → 저장 → 알림 발행
     */
    @Transactional
    public CreateReservationResponseDto save(
            JwtPrincipal loginUser, CreateReservationRequestDto request) {
        checkTimeOrder(request.startAt(), request.endAt());
        Room room = roomRepository.findById(request.roomId())
                .orElseThrow(() -> new RoomException(ErrorCode.NOT_FOUND_ROOM));
        checkRoomRules(room, request.headCount(),
                request.startAt(), request.endAt(), NO_EXCEPT);
        Users user = usersRepository.findById(loginUser.getUserId())
                .orElseThrow(() -> new UserException(ErrorCode.NOT_FOUND_USER));

        Reservation reservation = Reservation.builder()
                .room(room)
                .user(user)
                .headCount(request.headCount())
                .purpose(request.purpose())
                .startAt(request.startAt())
                .endAt(request.endAt())
                .status(ReservationStatus.RESERVED)
                .build();
        reservationRepository.save(reservation);
        // "예약이 생겼다"고 알리기만 한다. 누가 듣는지는 여기서 모른다
        eventPublisher.publishEvent(ReservationEvent.of(
                BoardMessageType.RESERVATION_CREATED, reservation));
        return new CreateReservationResponseDto(reservation.getReservationId());
    }

    /** 목록: 관리자는 전체, 일반 사용자는 내 예약만 (userId 조건을 null 로 두면 전체) */
    public PagingResponseDto<List<FindAllReservationResponseDto>> findAll(JwtPrincipal loginUser,
                                                                         ReservationSearchConditionDto condition,
                                                                         SortDataDto sortData, int page, int limit) {
        Pageable pageable = PagingUtil.toPageable(page, limit, sortData, SORT_KEYS, DEFAULT_SORT);
        Long userId = loginUser.isAdmin() ? null : loginUser.getUserId();

        Long roomId = condition == null ? null : condition.roomId();
        ReservationStatus status = condition == null ? null : condition.status();
        LocalDateTime from = MIN, to = MAX;
        if (condition != null && condition.date() != null) {   // 날짜를 주면 그날 0시 ~ 다음날 0시
            from = condition.date().atStartOfDay();
            to = condition.date().plusDays(1).atStartOfDay();
        }

        Page<FindAllReservationResponseDto> result =
                reservationRepository.findAllBySearchCondition(userId, roomId, status, from, to, pageable);
        return new PagingResponseDto<>(result.getContent(), result.getTotalElements());
    }

    public FindOneReservationResponseDto findOne(JwtPrincipal loginUser, Long reservationId) {
        return new FindOneReservationResponseDto(findMine(loginUser, reservationId));
    }

    /**
     * 예약 변경 (인원·목적·시간). 방은 바꾸지 않는다.
     * 내 예약(403) → 취소된 예약(409) → 예약하기와 같은 규칙. 겹침 검사에서 자기 자신은 뺀다.
     */
    @Transactional
    public void change(JwtPrincipal loginUser, Long reservationId,
                       UpdateReservationRequestDto request) {
        Reservation reservation = findMine(loginUser, reservationId);
        if (reservation.isCanceled()) {
            throw new ReservationException(ErrorCode.ALREADY_CANCELED);
        }
        checkTimeOrder(request.startAt(), request.endAt());
        checkRoomRules(reservation.getRoom(), request.headCount(),
                request.startAt(), request.endAt(), reservationId);
        reservation.change(request.headCount(), request.purpose(),
                request.startAt(), request.endAt());
        eventPublisher.publishEvent(ReservationEvent.of(
                BoardMessageType.RESERVATION_CHANGED, reservation));
    }

    /** 취소: 행을 지우지 않고 CANCELED 로 바꾼다 */
    @Transactional
    public void cancel(JwtPrincipal loginUser, Long reservationId) {
        Reservation reservation = findMine(loginUser, reservationId);
        if (reservation.isCanceled()) {
            throw new ReservationException(ErrorCode.ALREADY_CANCELED);
        }
        reservation.cancel();
        eventPublisher.publishEvent(ReservationEvent.of(
                BoardMessageType.RESERVATION_CANCELED, reservation));
    }

    /** 방을 몰라도 할 수 있는 검사: 시간 순서, 정시 단위 */
    private void checkTimeOrder(LocalDateTime startAt, LocalDateTime endAt) {
        if (!endAt.isAfter(startAt)) {
            throw new ReservationException(ErrorCode.INVALID_RESERVATION_TIME);
        }
        if (startAt.getMinute() != 0 || endAt.getMinute() != 0) {
            throw new ReservationException(ErrorCode.INVALID_TIME_UNIT);
        }
    }

    /** 방이 있어야 할 수 있는 검사: 운영 시간, 정원, 겹침 */
    private void checkRoomRules(Room room, int headCount,
                                LocalDateTime startAt, LocalDateTime endAt, Long exceptId) {
        if (!room.isOpenDuring(startAt, endAt)) {
            throw new ReservationException(ErrorCode.OUT_OF_OPEN_HOURS,
                    room.getOpenTime() + " ~ " + room.getCloseTime());
        }
        if (headCount > room.getCapacity()) {
            throw new ReservationException(ErrorCode.OVER_CAPACITY);
        }
        boolean overlap = reservationRepository.existsOverlap(
                room.getRoomId(), startAt, endAt, ReservationStatus.RESERVED, exceptId);
        if (overlap) {
            throw new ReservationException(ErrorCode.RESERVATION_TIME_CONFLICT);
        }
    }

    /** 없으면 404, 남의 예약이면 403 (관리자는 통과) */
    private Reservation findMine(JwtPrincipal loginUser, Long reservationId) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ReservationException(ErrorCode.NOT_FOUND_RESERVATION));
        if (!loginUser.isAdmin() && !reservation.isOwnedBy(loginUser.getUserId())) {
            throw new ReservationException(ErrorCode.FORBIDDEN_ACCESS);
        }
        return reservation;
    }
}
