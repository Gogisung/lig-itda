package com.ligaccuver.itda.was.service;

import com.ligaccuver.itda.was.domain.entity.Member;
import com.ligaccuver.itda.was.dto.MemberDto;
import com.ligaccuver.itda.was.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MemberService {

    private final MemberRepository memberRepository;

    public MemberDto getMemberById(UUID id) {
        if (id == null) return null;
        return memberRepository.findById(id)
                .map(MemberDto::fromEntity)
                .orElse(null);
    }

    public List<MemberDto> getAllMembers() {
        return memberRepository.findAll().stream()
                .map(MemberDto::fromEntity)
                .toList();
    }

    @Transactional
    public MemberDto createMember(MemberDto dto) {
        Member member = Member.builder()
                .email(dto.getEmail())
                .name(dto.getName())
                .department(dto.getDepartment())
                .phone(dto.getPhone())
                .build();
        Member saved = memberRepository.save(member);
        return MemberDto.fromEntity(saved);
    }
}
