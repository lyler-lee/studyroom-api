package kr.ac.kopo.studyroom.config;

import kr.ac.kopo.studyroom.socket.BoardSocketHandler;
import kr.ac.kopo.studyroom.socket.SensorSocketHandler;
import kr.ac.kopo.studyroom.socket.SocketAuthInterceptor;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

/**
 * WebSocket 주소 등록. "이 주소로 연결이 오면 이 핸들러가 맡는다"를 정한다 (Controller 의 @RequestMapping 과 같은 역할).
 */
@Configuration
@EnableWebSocket
@RequiredArgsConstructor
public class WebSocketConfig implements WebSocketConfigurer {

    private final BoardSocketHandler boardSocketHandler;
    private final SensorSocketHandler sensorSocketHandler;
    private final SocketAuthInterceptor socketAuthInterceptor;

    /** 연결을 허락할 웹 화면 주소. HTTP 의 CORS 와 같은 설정값을 쓴다 */
    @Value("${app.cors-allowed-origins}")
    private String[] allowedOrigins;

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(boardSocketHandler, "/ws/board")       // 화면이 연결
                .addHandler(sensorSocketHandler, "/ws/sensor")     // 재실 센서가 연결
                .addInterceptors(socketAuthInterceptor)            // 연결 전에 검사
                .setAllowedOriginPatterns(allowedOrigins);
    }
}
