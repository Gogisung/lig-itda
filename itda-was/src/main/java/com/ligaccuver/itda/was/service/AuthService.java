package com.ligaccuver.itda.was.service;

import com.ligaccuver.itda.was.domain.entity.Member;
import com.ligaccuver.itda.was.domain.enums.Role;
import com.ligaccuver.itda.was.dto.LoginRequestDto;
import com.ligaccuver.itda.was.dto.LoginResponseDto;
import com.ligaccuver.itda.was.dto.MemberDto;
import com.ligaccuver.itda.was.dto.RegisterRequestDto;
import com.ligaccuver.itda.was.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AuthService {

    private static final String ALLOWED_DOMAIN = "@ligaccuver.com";
    private static final Pattern PHONE_PATTERN = Pattern.compile("^01[016789]-\\d{3,4}-\\d{4}$");

    private final MemberRepository memberRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public MemberDto register(RegisterRequestDto request) {
        validateCompanyEmail(request.getEmail());

        if (request.getPassword() == null || request.getPassword().isBlank()) {
            throw new IllegalArgumentException("비밀번호를 입력해 주세요.");
        }
        if (request.getName() == null || request.getName().isBlank()) {
            throw new IllegalArgumentException("이름을 입력해 주세요.");
        }
        if (request.getDepartment() == null || request.getDepartment().isBlank()) {
            throw new IllegalArgumentException("부서명을 입력해 주세요.");
        }
        if (request.getPhone() == null || request.getPhone().isBlank()) {
            throw new IllegalArgumentException("연락처를 입력해 주세요.");
        }
        if (!PHONE_PATTERN.matcher(request.getPhone().trim()).matches()) {
            throw new IllegalArgumentException("연락처 형식이 올바르지 않습니다. (예: 010-1234-5678)");
        }

        String email = request.getEmail().trim().toLowerCase();
        if (memberRepository.findByEmail(email).isPresent()) {
            throw new IllegalArgumentException("이미 가입된 이메일 주소입니다.");
        }

        Member member = Member.builder()
                .email(email)
                .password(passwordEncoder.encode(request.getPassword()))
                .name(request.getName().trim())
                .department(request.getDepartment().trim())
                .phone(request.getPhone().trim())
                .role(Role.USER)
                .build();

        Member saved = memberRepository.save(member);
        return MemberDto.fromEntity(saved);
    }

    @Transactional
    public LoginResponseDto login(LoginRequestDto request) {
        validateCompanyEmail(request.getEmail());

        String email = request.getEmail().trim().toLowerCase();
        Member member = memberRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 사내 계정입니다."));

        boolean matches = passwordEncoder.matches(request.getPassword(), member.getPassword())
                || member.getPassword().equals(request.getPassword());

        if (!matches) {
            throw new IllegalArgumentException("비밀번호가 일치하지 않습니다.");
        }

        // 기존 평문 비밀번호인 경우 BCrypt 암호화로 업데이트
        if (!member.getPassword().startsWith("$2a$") && !member.getPassword().startsWith("$2b$")) {
            member.setPassword(passwordEncoder.encode(request.getPassword()));
            memberRepository.save(member);
        }

        return LoginResponseDto.builder()
                .id(member.getId())
                .email(member.getEmail())
                .name(member.getName())
                .department(member.getDepartment())
                .phone(member.getPhone())
                .role(member.getRole())
                .token("ITDA_TOKEN_" + member.getId() + "_" + System.currentTimeMillis())
                .build();
    }

    private void validateCompanyEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("이메일 주소를 입력해 주세요.");
        }
        String cleanEmail = email.trim().toLowerCase();
        if (!cleanEmail.endsWith(ALLOWED_DOMAIN)) {
            throw new IllegalArgumentException("사내 이메일(" + ALLOWED_DOMAIN + ") 계정만 사용할 수 있습니다.");
        }
    }
}
