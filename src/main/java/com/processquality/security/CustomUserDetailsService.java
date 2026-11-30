package com.processquality.security;

import com.processquality.dto.MemberDTO;
import com.processquality.mapper.MemberMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

//로그인 아이디를 받아서 DB에서 회원을 조회하는 기능
@Service
@RequiredArgsConstructor
//로그인을 처리해달라고 요청이 들어오면 이 클래스가 자동으로 실행된다
public class CustomUserDetailsService implements UserDetailsService {
    //DB 조회를 담당하는 Mapper 주입
    private final MemberMapper memberMapper;

    @Override
    public UserDetails loadUserByUsername(String userId) throws UsernameNotFoundException {
        //DB에서 회원 조회
        MemberDTO member = memberMapper.findByUserId(userId);
        //회원이 존재하지 않으면 예외 발생
        if(member == null){
            throw new UsernameNotFoundException("회원을 찾을 수 없습니다");
        }
        //spring security가 사용할 객체로 변환
        return new CustomUserDetails(member);
    }
}
