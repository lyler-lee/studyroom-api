package kr.ac.kopo.studyroom.socket;

import kr.ac.kopo.studyroom.error.exception.BaseAppException;
import kr.ac.kopo.studyroom.jwt.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.MultiValueMap;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.HandshakeInterceptor;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.Map;

/**
 * WebSocket 연결을 받아 주기 전에 "들어와도 되는 상대인가"를 한 번 검사한다.
 *  /ws/board?token=로그인 토큰   화면: 로그인할 때 받은 JWT
 *  /ws/sensor?key=센서 열쇠      기기: 설정값 app.sensor-key
 * 브라우저의 WebSocket 은 Authorization 헤더를 붙일 수 없어서 주소 뒤에 붙여 보낸다.
 * 검사는 연결할 때 한 번뿐이다. 연결된 뒤에는 메시지마다 다시 검사하지 않는다.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class SocketAuthInterceptor implements HandshakeInterceptor {

    private final JwtUtil jwtUtil;

    @Value("${app.sensor-key}")
    private String sensorKey;

    @Override
    public boolean beforeHandshake(
            ServerHttpRequest request, ServerHttpResponse response,
            WebSocketHandler wsHandler, Map<String, Object> attributes) {
        String path = request.getURI().getPath();
        MultiValueMap<String, String> query = UriComponentsBuilder
                .fromUri(request.getURI()).build().getQueryParams();

        boolean allowed = path.startsWith("/ws/sensor")
                ? sensorKey.equals(query.getFirst("key"))
                : isValidToken(query.getFirst("token"));
        if (!allowed) {
            log.warn("[Socket] 연결 거절 {}", path);
            response.setStatusCode(HttpStatus.UNAUTHORIZED);   // 401, 연결하지 않는다
        }
        return allowed;
    }

    private boolean isValidToken(String token) {
        try {
            jwtUtil.validateToken(token);      // 서명·만료 확인. 틀리면 예외
            return true;
        } catch (BaseAppException e) {
            return false;
        }
    }

    @Override
    public void afterHandshake(ServerHttpRequest request, ServerHttpResponse response,
                               WebSocketHandler wsHandler, Exception exception) {
        // 연결된 뒤에 따로 할 일은 없다
    }
}
