package com.ligaccuver.itda.was.controller;

import com.ligaccuver.itda.was.dto.RentalCreateRequest;
import com.ligaccuver.itda.was.dto.RentalRejectRequest;
import com.ligaccuver.itda.was.dto.RentalRequestResponse;
import com.ligaccuver.itda.was.service.RentalRequestService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/rentals")
@RequiredArgsConstructor
public class RentalRequestController {

    private final RentalRequestService rentalRequestService;

    @PostMapping
    public ResponseEntity<RentalRequestResponse> createRequest(
            @RequestBody RentalCreateRequest request,
            @RequestHeader(value = "X-User-Id", required = false) UUID userId
    ) {
        RentalRequestResponse response = rentalRequestService.createRequest(request, userId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/my-requests")
    public ResponseEntity<List<RentalRequestResponse>> getMyRequests(
            @RequestHeader(value = "X-User-Id", required = false) UUID userId
    ) {
        List<RentalRequestResponse> list = rentalRequestService.getMyRequests(userId);
        return ResponseEntity.ok(list);
    }

    @GetMapping("/my-items")
    public ResponseEntity<List<RentalRequestResponse>> getMyReceivedRequests(
            @RequestHeader(value = "X-User-Id", required = false) UUID userId
    ) {
        List<RentalRequestResponse> list = rentalRequestService.getMyReceivedRequests(userId);
        return ResponseEntity.ok(list);
    }

    @GetMapping("/{id}")
    public ResponseEntity<RentalRequestResponse> getRequestDetail(@PathVariable Long id) {
        RentalRequestResponse response = rentalRequestService.getRequestDetail(id);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/approve")
    public ResponseEntity<RentalRequestResponse> approveRequest(
            @PathVariable Long id,
            @RequestHeader(value = "X-User-Id", required = false) UUID userId
    ) {
        RentalRequestResponse response = rentalRequestService.approveRequest(id, userId);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/reject")
    public ResponseEntity<RentalRequestResponse> rejectRequest(
            @PathVariable Long id,
            @RequestBody(required = false) RentalRejectRequest rejectRequest,
            @RequestHeader(value = "X-User-Id", required = false) UUID userId
    ) {
        String reason = rejectRequest != null ? rejectRequest.getRejectReason() : "일정 사유로 거절되었습니다.";
        RentalRequestResponse response = rentalRequestService.rejectRequest(id, reason, userId);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/confirm-handover")
    public ResponseEntity<RentalRequestResponse> confirmHandover(
            @PathVariable Long id,
            @RequestHeader(value = "X-User-Id", required = false) UUID userId
    ) {
        RentalRequestResponse response = rentalRequestService.confirmHandover(id, userId);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/request-return")
    public ResponseEntity<RentalRequestResponse> requestReturn(
            @PathVariable Long id,
            @RequestHeader(value = "X-User-Id", required = false) UUID userId
    ) {
        RentalRequestResponse response = rentalRequestService.requestReturn(id, userId);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/confirm-return")
    public ResponseEntity<RentalRequestResponse> confirmReturn(
            @PathVariable Long id,
            @RequestHeader(value = "X-User-Id", required = false) UUID userId
    ) {
        RentalRequestResponse response = rentalRequestService.confirmReturn(id, userId);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<RentalRequestResponse> cancelRequest(
            @PathVariable Long id,
            @RequestHeader(value = "X-User-Id", required = false) UUID userId
    ) {
        RentalRequestResponse response = rentalRequestService.cancelRequest(id, userId);
        return ResponseEntity.ok(response);
    }
}
