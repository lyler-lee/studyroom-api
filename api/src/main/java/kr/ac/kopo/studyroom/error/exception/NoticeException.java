package kr.ac.kopo.studyroom.error.exception;

import kr.ac.kopo.studyroom.error.ErrorCode;

public class NoticeException extends BaseAppException {
    public NoticeException(ErrorCode code) { super(code); }
    public NoticeException(ErrorCode code, String detail) { super(code, detail); }
}
