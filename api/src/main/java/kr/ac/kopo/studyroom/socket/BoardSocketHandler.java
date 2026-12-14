package kr.ac.kopo.studyroom.socket;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import kr.ac.kopo.studyroom.constant.BoardMessageType;
import kr.ac.kopo.studyroom.dto.socket.BoardMessageDto;
import kr.ac.kopo.studyroom.dto.socket.OccupancyDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 실시간 현황판 (/ws/board). 연결된 화면들을 기억해 두었다가, 알릴 일이 생기면 모두에게 보낸다.
 * HTTP 는 요청이 와야 답할 수 있지만, WebSocket 은 연결이 살아 있어서 서버가 먼저 보낼 수 있다.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class BoardSocketHandler extends TextWebSocketHandler {

    private final ObjectMapper objectMapper;

    /** 지금 연결되어 있는 화면들. 여러 스레드가 동시에 넣고 빼므로 동시성에 안전한 Set */
    private final Set<WebSocketSession> sessions = ConcurrentHashMap.newKeySet();

    /** 방 번호 → 센서가 마지막으로 보낸 값. DB 에 쌓지 않고 "지금 값"만 메모리에 둔다 */
    private final Map<Long, OccupancyDto> occupancy = new ConcurrentHashMap<>();

    /** 화면이 연결됨: 목록에 넣고, 지금까지 알고 있는 재실 값을 먼저 보내 준다 */
    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        sessions.add(session);
        log.info("[Board] 연결 {} (지금 {}명)", session.getId(), sessions.size());
        for (OccupancyDto value : occupancy.values()) {
            send(session, toJson(occupancyMessage(value)));
        }
    }

    /** 화면이 끊김 (탭을 닫음, 네트워크 끊김 등): 목록에서 뺀다 */
    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        sessions.remove(session);
        log.info("[Board] 끊김 {} (지금 {}명)", session.getId(), sessions.size());
    }

    /** 연결된 모든 화면에 같은 메시지를 보낸다 (방송) */
    public void broadcast(BoardMessageDto<?> message) {
        String json = toJson(message);
        sessions.forEach(session -> send(session, json));
        log.info("[Board] 방송 {} → {}명", message.type(), sessions.size());
    }

    /** 센서 값이 들어옴: 마지막 값으로 기억하고 모든 화면에 알린다 */
    public void updateOccupancy(OccupancyDto value) {
        occupancy.put(value.roomId(), value);
        broadcast(occupancyMessage(value));
    }

    private BoardMessageDto<OccupancyDto> occupancyMessage(OccupancyDto value) {
        return BoardMessageDto.of(BoardMessageType.OCCUPANCY, value.roomId(), value);
    }

    private String toJson(BoardMessageDto<?> message) {
        try {
            return objectMapper.writeValueAsString(message);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("메시지를 JSON 으로 바꾸지 못했습니다", e);
        }
    }

    /** 한 화면에 보내기. 한 연결에는 한 번에 하나씩만 쓴다 (synchronized) */
    private void send(WebSocketSession session, String json) {
        try {
            synchronized (session) {
                if (session.isOpen()) {
                    session.sendMessage(new TextMessage(json));
                }
            }
        } catch (IOException e) {
            log.warn("[Board] 보내기 실패 {}: {}", session.getId(), e.getMessage());
        }
    }
}
