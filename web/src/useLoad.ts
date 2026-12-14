import { useEffect, useState } from 'react';
import { ApiError } from './api';

// 어떤 오류든 화면에 보여 줄 수 있는 ApiError 로 맞춥니다.
export function toApiError(error: unknown): ApiError {
  if (error instanceof ApiError) return error;
  return new ApiError('화면 코드', 0, 'CLIENT_ERROR', `화면에서 오류가 났습니다: ${String(error)}`);
}

type LoadState<T> = { data: T | null; error: ApiError | null; loading: boolean };

// 서버에서 값을 불러오는 일을 한곳에 모은 훅입니다.
// deps 가 바뀔 때마다 loader 를 다시 부르고, 불러온 값, 오류, 불러오는 중인지를 돌려줍니다.
// delayMs 를 주면 그 시간 안에 겹쳐 들어온 "다시 불러오기"를 한 번으로 합칩니다.
export function useLoad<T>(loader: () => Promise<T>, deps: readonly unknown[], delayMs = 0): LoadState<T> {
  const [state, setState] = useState<LoadState<T>>({ data: null, error: null, loading: true });

  useEffect(() => {
    let alive = true; // 화면이 바뀐 뒤에 늦게 도착한 응답은 버립니다.
    setState((prev) => ({ ...prev, loading: true }));
    const run = () => {
      loader().then(
        (data) => {
          if (alive) setState({ data, error: null, loading: false });
        },
        (error) => {
          if (alive) setState({ data: null, error: toApiError(error), loading: false });
        }
      );
    };
    // 기다릴 필요가 없으면 바로 부르고, 있으면 그 시간이 지난 뒤에 한 번만 부릅니다.
    let timer = 0;
    if (delayMs > 0) timer = window.setTimeout(run, delayMs);
    else run();
    return () => {
      alive = false;
      window.clearTimeout(timer);
    };
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, deps);

  return state;
}
