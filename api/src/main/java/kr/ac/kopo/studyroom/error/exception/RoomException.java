package kr.ac.kopo.studyroom.error.exception;

import kr.ac.kopo.studyroom.error.ErrorCode;

public class RoomException extends BaseAppException {
    public RoomException(ErrorCode code) { super(code); }
    public RoomException(ErrorCode code, String detail) { super(code, detail); }
}
