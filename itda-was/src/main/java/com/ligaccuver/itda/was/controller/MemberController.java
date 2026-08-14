package com.ligaccuver.itda.was.controller;

import com.ligaccuver.itda.was.dto.MemberDto;
import com.ligaccuver.itda.was.service.MemberService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/members")
@RequiredArgsConstructor
public class MemberController {

    private final MemberService memberService;

    @GetMapping
    public ResponseEntity<List<MemberDto>> getAllMembers() {
        return ResponseEntity.ok(memberService.getAllMembers());
    }

    @GetMapping("/{id}")
    public ResponseEntity<MemberDto> getMemberById(@PathVariable Long id) {
        MemberDto member = memberService.getMemberById(id);
        if (member == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(member);
    }

    @GetMapping("/me")
    public ResponseEntity<MemberDto> getCurrentMember(
            @RequestHeader(value = "X-User-Id", defaultValue = "1") Long userId
    ) {
        MemberDto member = memberService.getMemberById(userId);
        return ResponseEntity.ok(member);
    }
}
