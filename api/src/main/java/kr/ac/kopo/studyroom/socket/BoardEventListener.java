package kr.ac.kopo.studyroom.socket;

import kr.ac.kopo.studyroom.dto.socket.BoardMessageDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * ReservationService 가 발행한 ReservationEvent 를 듣고, 실시간 현황판에 방송한다.
 * AFTER_COMMIT: DB 저장이 "확정된 뒤"에만 알린다. 저장이 실패해 롤백되면 이 메서드는 불리지 않는다.
 */
@Component
@RequiredArgsConstructor
public class BoardEventListener {

    private final BoardSocketHandler boardSocketHandler;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onReservationEvent(ReservationEvent event) {
        boardSocketHandler.broadcast(
                BoardMessageDto.of(event.type(), event.roomId(), event));
    }
}
