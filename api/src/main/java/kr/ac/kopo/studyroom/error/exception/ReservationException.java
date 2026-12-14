package kr.ac.kopo.studyroom.error.exception;

import kr.ac.kopo.studyroom.error.ErrorCode;

public class ReservationException extends BaseAppException {
    public ReservationException(ErrorCode code) { super(code); }
    public ReservationException(ErrorCode code, String detail) { super(code, detail); }
}
