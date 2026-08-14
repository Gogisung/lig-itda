package com.ligaccuver.itda.was.dto;

import com.ligaccuver.itda.was.domain.entity.Member;
import com.ligaccuver.itda.was.domain.enums.Role;
import lombok.*;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MemberDto {
    private UUID id;
    private String email;
    private String name;
    private String department;
    private String phone;
    private Role role;

    public static MemberDto fromEntity(Member member) {
        if (member == null) return null;
        return MemberDto.builder()
                .id(member.getId())
                .email(member.getEmail())
                .name(member.getName())
                .department(member.getDepartment())
                .phone(member.getPhone())
                .role(member.getRole())
                .build();
    }
}
