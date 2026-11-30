package com.processquality.service;
import com.processquality.dto.*;
import com.processquality.mapper.MemberMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.nio.charset.StandardCharsets;
@Service @RequiredArgsConstructor
public class MemberService {
    private final MemberMapper memberMapper;
    private final PasswordEncoder passwordEncoder;
    public void register(SignupDTO form) {
        String userId = form.getUserId().trim();
        if (memberMapper.findByUserId(userId) != null) throw new IllegalArgumentException("このIDは既に使用されています。");
        // BCrypt의 최대 입력 길이는 72바이트이다.
        if (form.getPassword().getBytes(StandardCharsets.UTF_8).length > 72) throw new IllegalArgumentException("パスワードは72バイト以内にしてください。");
        MemberDTO member = new MemberDTO();
        member.setUserId(userId);
        member.setName(form.getName().trim());
        member.setPassword(passwordEncoder.encode(form.getPassword()));
        member.setRole("WORKER"); // 회원가입에서 관리자 권한을 받지 않는다.
        memberMapper.insert(member);
    }
}
