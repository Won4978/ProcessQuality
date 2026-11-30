package com.processquality.dto;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;
@Getter @Setter
public class SignupDTO {
    @NotBlank @Size(max=50) private String userId;
    @NotBlank @Size(min=8,max=72) private String password;
    @NotBlank @Size(max=50) private String name;
}
