package com.ligaccuver.itda.was.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RegisterRequestDto {
    private String email;
    private String password;
    private String name;
    private String department;
    private String phone;
}
