package com.processquality.security;

import com.processquality.dto.MemberDTO;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

@Getter
@RequiredArgsConstructor
//이 클래스의 핵심은 Mysql 회원정보를 Spring Security가 이해할 수 있는 형태(UserDetails)로 변환한다
public class CustomUserDetails implements UserDetails {
    //spring security 자체적으로 UserDetails 라는 인터페이스를 사용한다
    //우리 회원 정보(mysql)를 UserDetails 형태로 변환해주는 클래스가 필요하다
    private final MemberDTO member;
    //DB에서 조회한 회원 정보

    @Override //회원의 권한정보
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_"+member.getRole()));
    }

    @Override //비밀번호 반환
    public String getPassword() {
        return member.getPassword();
    }

    @Override //아이디 반환
    public String getUsername() {
        return member.getUserId();
    }

    @Override //계정 만료 여부
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override //비밀번호 만료 여부
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override //계정 활성화 여부
    public boolean isEnabled() {
        return Boolean.TRUE.equals(member.getEnabled());
    }
}
