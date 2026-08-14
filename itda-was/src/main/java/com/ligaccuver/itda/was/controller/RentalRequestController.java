package com.ligaccuver.itda.was.controller;

import com.ligaccuver.itda.was.dto.RentalCreateRequest;
import com.ligaccuver.itda.was.dto.RentalRejectRequest;
import com.ligaccuver.itda.was.dto.RentalRequestResponse;
import com.ligaccuver.itda.was.service.RentalRequestService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/rentals")
@RequiredArgsConstructor
public class RentalRequestController {

    private final RentalRequestService rentalRequestService;

    /**
     * 대여 신청하기
     */
    @PostMapping
    public ResponseEntity<RentalRequestResponse> createRequest(
            @RequestBody RentalCreateRequest request,
            @RequestHeader(value = "X-User-Id", defaultValue = "1") Long userId
    ) {
        RentalRequestResponse response = rentalRequestService.createRequest(request, userId);
        return ResponseEntity.ok(response);
    }

    /**
     * 내가 신청한 대여 내역 목록 조회
     */
    @GetMapping("/my-requests")
    public ResponseEntity<List<RentalRequestResponse>> getMyRequests(
            @RequestHeader(value = "X-User-Id", defaultValue = "1") Long userId
    ) {
        List<RentalRequestResponse> list = rentalRequestService.getMyRequests(userId);
        return ResponseEntity.ok(list);
    }

    /**
     * 내 물품에 들어온 대여 신청 목록 조회 (제공자 관점)
     */
    @GetMapping("/my-items")
    public ResponseEntity<List<RentalRequestResponse>> getMyReceivedRequests(
            @RequestHeader(value = "X-User-Id", defaultValue = "1") Long userId
    ) {
        List<RentalRequestResponse> list = rentalRequestService.getMyReceivedRequests(userId);
        return ResponseEntity.ok(list);
    }

    /**
     * 대여 신청 상세 정보 조회
     */
    @GetMapping("/{id}")
    public ResponseEntity<RentalRequestResponse> getRequestDetail(@PathVariable Long id) {
        RentalRequestResponse response = rentalRequestService.getRequestDetail(id);
        return ResponseEntity.ok(response);
    }

    /**
     * [제공자] 대여 승인
     */
    @PostMapping("/{id}/approve")
    public ResponseEntity<RentalRequestResponse> approveRequest(
            @PathVariable Long id,
            @RequestHeader(value = "X-User-Id", defaultValue = "1") Long userId
    ) {
        RentalRequestResponse response = rentalRequestService.approveRequest(id, userId);
        return ResponseEntity.ok(response);
    }

    /**
     * [제공자] 대여 거절
     */
    @PostMapping("/{id}/reject")
    public ResponseEntity<RentalRequestResponse> rejectRequest(
            @PathVariable Long id,
            @RequestBody(required = false) RentalRejectRequest rejectRequest,
            @RequestHeader(value = "X-User-Id", defaultValue = "1") Long userId
    ) {
        String reason = rejectRequest != null ? rejectRequest.getRejectReason() : "일정 사유로 거절되었습니다.";
        RentalRequestResponse response = rentalRequestService.rejectRequest(id, reason, userId);
        return ResponseEntity.ok(response);
    }

    /**
     * [이용자/제공자] 인수 확인 (물품 수령)
     */
    @PostMapping("/{id}/confirm-handover")
    public ResponseEntity<RentalRequestResponse> confirmHandover(
            @PathVariable Long id,
            @RequestHeader(value = "X-User-Id", defaultValue = "1") Long userId
    ) {
        RentalRequestResponse response = rentalRequestService.confirmHandover(id, userId);
        return ResponseEntity.ok(response);
    }

    /**
     * [이용자] 반납 신청
     */
    @PostMapping("/{id}/request-return")
    public ResponseEntity<RentalRequestResponse> requestReturn(
            @PathVariable Long id,
            @RequestHeader(value = "X-User-Id", defaultValue = "1") Long userId
    ) {
        RentalRequestResponse response = rentalRequestService.requestReturn(id, userId);
        return ResponseEntity.ok(response);
    }

    /**
     * [제공자] 반납 확인 완료
     */
    @PostMapping("/{id}/confirm-return")
    public ResponseEntity<RentalRequestResponse> confirmReturn(
            @PathVariable Long id,
            @RequestHeader(value = "X-User-Id", defaultValue = "1") Long userId
    ) {
        RentalRequestResponse response = rentalRequestService.confirmReturn(id, userId);
        return ResponseEntity.ok(response);
    }

    /**
     * [이용자] 대여 신청 취소
     */
    @PostMapping("/{id}/cancel")
    public ResponseEntity<RentalRequestResponse> cancelRequest(
            @PathVariable Long id,
            @RequestHeader(value = "X-User-Id", defaultValue = "1") Long userId
    ) {
        RentalRequestResponse response = rentalRequestService.cancelRequest(id, userId);
        return ResponseEntity.ok(response);
    }
}
