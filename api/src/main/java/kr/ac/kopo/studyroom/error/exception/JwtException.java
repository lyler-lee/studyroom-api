package kr.ac.kopo.studyroom.error.exception;

import kr.ac.kopo.studyroom.error.ErrorCode;

public class JwtException extends BaseAppException {
    public JwtException(ErrorCode code) { super(code); }
    public JwtException(ErrorCode code, String detail) { super(code, detail); }
}
