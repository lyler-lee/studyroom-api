package kr.ac.kopo.studyroom.error.exception;

import kr.ac.kopo.studyroom.error.ErrorCode;

public class UserException extends BaseAppException {
    public UserException(ErrorCode code) { super(code); }
    public UserException(ErrorCode code, String detail) { super(code, detail); }
}
