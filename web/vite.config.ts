import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

// 웹 화면은 내 PC에서 5173번으로 띄웁니다. 5173번이 이미 쓰이고 있으면 다른 번호로 넘어가지 않고 멈춥니다.
export default defineConfig({
  plugins: [react()],
  server: { port: 5173, strictPort: true }
});
