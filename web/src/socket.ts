// 실시간 현황판 WebSocket.
// HTTP 는 화면이 물어야 서버가 답합니다. WebSocket 은 한 번 연결해 두면 서버가 먼저 보낼 수 있습니다.
import { API_BASE_URL, getToken } from './api';
import { describeBoardMessage } from './format';
import { addLog } from './log';
import type { BoardMessage } from './types';

// 연결 상태: 연결하는 중, 연결됨, 끊김
export type SocketState = 'connecting' | 'open' | 'closed';

// 끊기면 3초 뒤에 다시 연결을 시도합니다.
const RETRY_MS = 3000;

// 연결을 시작합니다. 메시지가 오면 onMessage 를, 연결 상태가 바뀌면 onState 를 부릅니다.
// 돌려주는 함수를 부르면 연결을 끊고, 다시 연결하지도 않습니다 (로그아웃할 때 씁니다).
export function connectBoard(
  onMessage: (message: BoardMessage) => void,
  onState: (state: SocketState) => void
): () => void {
  let socket: WebSocket | null = null;
  let retryTimer = 0;
  let connected = false;
  let stopped = false;

  function open() {
    const token = getToken();
    if (stopped || !token) return;

    // 주소 만들기: http://localhost:8080 을 ws://localhost:8080 으로 바꿉니다 (https 는 wss 가 됩니다).
    // 브라우저의 WebSocket 은 Authorization 헤더를 붙일 수 없어서, 토큰을 주소 뒤에 붙여 보냅니다.
    const url = API_BASE_URL.replace(/^http/, 'ws') + '/ws/board';
    socket = new WebSocket(`${url}?token=${encodeURIComponent(token)}`);

    socket.onopen = () => {
      connected = true;
      onState('open');
      addLog({ kind: 'WS', type: 'OPEN', summary: `${url} 연결됨` });
    };

    // 서버가 보낸 메시지 한 건. 글자(JSON)를 객체로 바꿔 통신 기록에 남기고 화면에 넘깁니다.
    socket.onmessage = (event) => {
      try {
        const message = JSON.parse(event.data) as BoardMessage;
        addLog({ kind: 'WS', type: message.type, summary: describeBoardMessage(message), body: message });
        onMessage(message);
      } catch {
        // 약속한 모양이 아닌 메시지는 화면에 넘기지 않고 기록만 남깁니다.
        addLog({ kind: 'WS', type: 'UNKNOWN', summary: '읽을 수 없는 메시지', body: event.data });
      }
    };

    // 끊김: 서버가 꺼졌거나 네트워크가 끊긴 경우입니다. 3초 뒤에 open() 을 다시 부릅니다.
    socket.onclose = () => {
      if (stopped) return;
      if (connected) addLog({ kind: 'WS', type: 'CLOSE', summary: '연결이 끊겼습니다. 3초마다 다시 연결합니다.' });
      connected = false;
      onState('closed');
      retryTimer = window.setTimeout(open, RETRY_MS);
    };
  }

  onState('connecting');
  open();

  return () => {
    stopped = true;
    window.clearTimeout(retryTimer);
    if (socket) socket.close();
  };
}
