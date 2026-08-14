package com.ligaccuver.itda.was.dto;

import com.ligaccuver.itda.was.domain.enums.Role;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoginResponseDto {
    private Long id;
    private String email;
    private String name;
    private String department;
    private String phone;
    private Role role;
    private String token;
}
