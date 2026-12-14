import type { ApiError } from '../api';

// 실패한 요청을 보여 줍니다. 서버가 준 문장(ko)을 그대로 쓰고, 어떤 요청이 어떤 코드로 실패했는지 덧붙입니다.
export function ErrorBox({ error }: { error: ApiError | null }) {
  if (!error) return null;
  return (
    <div className="error-box" role="alert">
      <p className="error-text">{error.ko}</p>
      <p className="error-meta">
        <span>{error.request}</span>
        <span>{error.status === 0 ? '응답 없음' : `HTTP ${error.status}`}</span>
        <span>{error.code}</span>
      </p>
      {error.detail && <p className="error-detail">자세한 내용: {error.detail}</p>}
      {error.status >= 500 && (
        <p className="error-detail">서버 안에서 오류가 났습니다. API 서버를 실행한 창의 기록을 확인하세요.</p>
      )}
    </div>
  );
}
