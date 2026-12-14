package kr.ac.kopo.studyroom;

import jakarta.annotation.PostConstruct;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.util.TimeZone;

@SpringBootApplication
public class StudyroomApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(StudyroomApiApplication.class, args);
    }

    /** 서버가 어느 PC에서 돌든 시간 계산은 한국 시간으로 한다 */
    @PostConstruct
    void started() {
        TimeZone.setDefault(TimeZone.getTimeZone("Asia/Seoul"));
    }
}
