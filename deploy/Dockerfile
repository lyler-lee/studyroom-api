# 내 PC 에서 빌드한 jar 를 실행만 하는 이미지입니다. 서버에서는 빌드하지 않습니다.
# 자바 21 실행 환경이 들어 있는 이미지에서 시작한다
FROM eclipse-temurin:21-jre

# 컨테이너 안의 작업 폴더
WORKDIR /app

# 이 폴더의 app.jar 를 이미지 안으로 복사한다
COPY app.jar app.jar

# 이 프로그램은 컨테이너 안에서 8080 포트를 사용한다 (문서용 표시)
EXPOSE 8080

# 컨테이너가 시작될 때 실행할 명령어. 자바 메모리는 최대 256MB
ENTRYPOINT ["java", "-Xmx256m", "-jar", "app.jar"]