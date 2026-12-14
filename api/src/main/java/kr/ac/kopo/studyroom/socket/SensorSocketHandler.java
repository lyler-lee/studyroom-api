package kr.ac.kopo.studyroom.socket;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import kr.ac.kopo.studyroom.dto.socket.OccupancyDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

/**
 * 재실 센서(기기)가 연결하는 곳 (/ws/sensor). 기기는 {"roomId":1,"count":3} 을 계속 보낸다.
 * 받은 값은 BoardSocketHandler 로 넘겨 화면들에 알린다: 기기 → 서버 → 화면
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class SensorSocketHandler extends TextWebSocketHandler {

    private final ObjectMapper objectMapper;
    private final BoardSocketHandler boardSocketHandler;

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        log.info("[Sensor] 기기 연결 {}", session.getId());
    }

    /** 기기가 보낸 글자(JSON) 한 건이 올 때마다 불린다 */
    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) {
        try {
            OccupancyDto value = objectMapper.readValue(message.getPayload(), OccupancyDto.class);
            if (value.roomId() == null || value.count() == null || value.count() < 0) {
                log.warn("[Sensor] 값이 빠졌거나 음수: {}", message.getPayload());
                return;
            }
            boardSocketHandler.updateOccupancy(value);
        } catch (JsonProcessingException e) {
            // 기기가 깨진 값을 보내도 서버는 멈추지 않는다. 기록만 남기고 다음 값을 기다린다
            log.warn("[Sensor] JSON 이 아님: {}", message.getPayload());
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        log.info("[Sensor] 기기 끊김 {}", session.getId());
    }
}
