package kr.ac.kopo.studyroom.dto.auth;

/** 로그인 성공: 이후 모든 요청의 Authorization: Bearer {accessToken} 에 넣을 토큰 */
public record LoginUserResponseDto(String accessToken, long expiresInSeconds) {
}
