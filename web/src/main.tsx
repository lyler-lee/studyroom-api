import { createRoot } from 'react-dom/client';
import App from './App';
import './style.css';

// StrictMode 는 일부러 쓰지 않습니다.
// 개발 모드에서 요청을 두 번씩 보내서, 통신 기록에 같은 줄이 두 번 찍히기 때문입니다.
createRoot(document.getElementById('root')!).render(<App />);
