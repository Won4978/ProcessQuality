package com.processquality.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

//비밀번호 암호화 객체 만들기
@Configuration //spring 설정 클래스라는 의미
public class PasswordConfig {
    //Bcrypto 암호화 객체 생성
    @Bean //메서드가 반환하는 객체를 spring이 관리하도록 등록
    public PasswordEncoder passwordEncoder() {
        //PasswordEncoder 비밀번호 암호화 기능을 제공하는 인터페이스
        return new BCryptPasswordEncoder();
        //BcryptoPasswordEncoder 실제 Bcrypt 암호화를 수행하는 클래스
    }
}
