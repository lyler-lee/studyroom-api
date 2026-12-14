package kr.ac.kopo.studyroom.error.exception;

import kr.ac.kopo.studyroom.error.ErrorCode;

public class StatsException extends BaseAppException {
    public StatsException(ErrorCode code) { super(code); }
    public StatsException(ErrorCode code, String detail) { super(code, detail); }
}
