package com.processquality.dto;

import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

@Getter
@Setter
public class MemberDTO {
    private Long memberId;
    private String userId;
    private String password;
    private String name;
    private String role;
    private Boolean enabled;
    private LocalDateTime createdAt;
}
