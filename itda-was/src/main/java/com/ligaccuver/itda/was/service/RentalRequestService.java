package com.ligaccuver.itda.was.service;

import com.ligaccuver.itda.was.domain.entity.RentalRequest;
import com.ligaccuver.itda.was.domain.entity.ShareItem;
import com.ligaccuver.itda.was.domain.enums.ItemStatus;
import com.ligaccuver.itda.was.domain.enums.RentalStatus;
import com.ligaccuver.itda.was.dto.MemberDto;
import com.ligaccuver.itda.was.dto.RentalCreateRequest;
import com.ligaccuver.itda.was.dto.RentalRequestResponse;
import com.ligaccuver.itda.was.dto.ShareItemResponse;
import com.ligaccuver.itda.was.repository.RentalRequestRepository;
import com.ligaccuver.itda.was.repository.ShareItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RentalRequestService {

    private final RentalRequestRepository rentalRequestRepository;
    private final ShareItemRepository shareItemRepository;
    private final MemberService memberService;

    public List<RentalRequestResponse> getMyRequests(Long requesterId) {
        return rentalRequestRepository.findByRequesterIdOrderByCreatedAtDesc(requesterId).stream()
                .map(this::convertToResponse)
                .toList();
    }

    public List<RentalRequestResponse> getMyReceivedRequests(Long ownerId) {
        return rentalRequestRepository.findByOwnerIdOrderByCreatedAtDesc(ownerId).stream()
                .map(this::convertToResponse)
                .toList();
    }

    public RentalRequestResponse getRequestDetail(Long id) {
        RentalRequest request = rentalRequestRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("대여 신청 정보를 찾을 수 없습니다. id=" + id));
        return convertToResponse(request);
    }

    @Transactional
    public RentalRequestResponse createRequest(RentalCreateRequest requestDto, Long defaultRequesterId) {
        Long requesterId = requestDto.getRequesterId() != null ? requestDto.getRequesterId() : defaultRequesterId;

        ShareItem item = shareItemRepository.findById(requestDto.getItemId())
                .orElseThrow(() -> new IllegalArgumentException("해당 물품을 찾을 수 없습니다. id=" + requestDto.getItemId()));

        if (item.getStatus() != ItemStatus.AVAILABLE) {
            throw new IllegalStateException("현재 대여 가능한 상태가 아닌 물품입니다.");
        }

        if (item.getOwnerId().equals(requesterId)) {
            throw new IllegalArgumentException("본인이 등록한 물품은 대여 신청할 수 없습니다.");
        }

        RentalRequest request = RentalRequest.builder()
                .itemId(item.getId())
                .requesterId(requesterId)
                .ownerId(item.getOwnerId())
                .startDate(requestDto.getStartDate())
                .endDate(requestDto.getEndDate())
                .requestMessage(requestDto.getRequestMessage())
                .status(RentalStatus.PENDING)
                .build();

        RentalRequest saved = rentalRequestRepository.save(request);
        return convertToResponse(saved);
    }

    @Transactional
    public RentalRequestResponse approveRequest(Long requestId, Long currentUserId) {
        RentalRequest request = rentalRequestRepository.findById(requestId)
                .orElseThrow(() -> new IllegalArgumentException("대여 신청 정보를 찾을 수 없습니다. id=" + requestId));

        if (!request.getOwnerId().equals(currentUserId)) {
            throw new IllegalStateException("물품 제공자만 승인할 수 있습니다.");
        }

        if (request.getStatus() != RentalStatus.PENDING) {
            throw new IllegalStateException("승인 대기 상태인 신청 건만 승인할 수 있습니다.");
        }

        request.setStatus(RentalStatus.APPROVED);
        return convertToResponse(request);
    }

    @Transactional
    public RentalRequestResponse rejectRequest(Long requestId, String rejectReason, Long currentUserId) {
        RentalRequest request = rentalRequestRepository.findById(requestId)
                .orElseThrow(() -> new IllegalArgumentException("대여 신청 정보를 찾을 수 없습니다. id=" + requestId));

        if (!request.getOwnerId().equals(currentUserId)) {
            throw new IllegalStateException("물품 제공자만 거절할 수 있습니다.");
        }

        if (request.getStatus() != RentalStatus.PENDING) {
            throw new IllegalStateException("승인 대기 상태인 신청 건만 거절할 수 있습니다.");
        }

        request.setStatus(RentalStatus.REJECTED);
        request.setRejectReason(rejectReason);
        return convertToResponse(request);
    }

    @Transactional
    public RentalRequestResponse confirmHandover(Long requestId, Long currentUserId) {
        RentalRequest request = rentalRequestRepository.findById(requestId)
                .orElseThrow(() -> new IllegalArgumentException("대여 신청 정보를 찾을 수 없습니다. id=" + requestId));

        if (!request.getRequesterId().equals(currentUserId) && !request.getOwnerId().equals(currentUserId)) {
            throw new IllegalStateException("대여 당사자만 인수 확인을 처리할 수 있습니다.");
        }

        if (request.getStatus() != RentalStatus.APPROVED) {
            throw new IllegalStateException("승인 완료(수령 대기) 상태인 건만 인수 처리할 수 있습니다.");
        }

        request.setStatus(RentalStatus.IN_USE);
        request.setHandoverConfirmedAt(OffsetDateTime.now());

        // Update ShareItem status to RENTED
        ShareItem item = shareItemRepository.findById(request.getItemId()).orElse(null);
        if (item != null) {
            item.setStatus(ItemStatus.RENTED);
        }

        return convertToResponse(request);
    }

    @Transactional
    public RentalRequestResponse requestReturn(Long requestId, Long currentUserId) {
        RentalRequest request = rentalRequestRepository.findById(requestId)
                .orElseThrow(() -> new IllegalArgumentException("대여 신청 정보를 찾을 수 없습니다. id=" + requestId));

        if (!request.getRequesterId().equals(currentUserId)) {
            throw new IllegalStateException("대여 이용자만 반납 신청을 진행할 수 있습니다.");
        }

        if (request.getStatus() != RentalStatus.IN_USE) {
            throw new IllegalStateException("사용 중인 건만 반납 신청할 수 있습니다.");
        }

        request.setStatus(RentalStatus.RETURN_PENDING);
        return convertToResponse(request);
    }

    @Transactional
    public RentalRequestResponse confirmReturn(Long requestId, Long currentUserId) {
        RentalRequest request = rentalRequestRepository.findById(requestId)
                .orElseThrow(() -> new IllegalArgumentException("대여 신청 정보를 찾을 수 없습니다. id=" + requestId));

        if (!request.getOwnerId().equals(currentUserId)) {
            throw new IllegalStateException("물품 제공자만 최종 반납 확인을 처리할 수 있습니다.");
        }

        if (request.getStatus() != RentalStatus.RETURN_PENDING && request.getStatus() != RentalStatus.IN_USE) {
            throw new IllegalStateException("반납 신청 상태 건만 반납 완료 처리할 수 있습니다.");
        }

        request.setStatus(RentalStatus.RETURNED);
        request.setReturnedAt(OffsetDateTime.now());

        // Restore ShareItem status to AVAILABLE
        ShareItem item = shareItemRepository.findById(request.getItemId()).orElse(null);
        if (item != null) {
            item.setStatus(ItemStatus.AVAILABLE);
        }

        return convertToResponse(request);
    }

    @Transactional
    public RentalRequestResponse cancelRequest(Long requestId, Long currentUserId) {
        RentalRequest request = rentalRequestRepository.findById(requestId)
                .orElseThrow(() -> new IllegalArgumentException("대여 신청 정보를 찾을 수 없습니다. id=" + requestId));

        if (!request.getRequesterId().equals(currentUserId)) {
            throw new IllegalStateException("대여 신청자만 신청을 취소할 수 있습니다.");
        }

        if (request.getStatus() != RentalStatus.PENDING && request.getStatus() != RentalStatus.APPROVED) {
            throw new IllegalStateException("대여 완료 이전 상태에서만 취소할 수 있습니다.");
        }

        request.setStatus(RentalStatus.CANCELLED);
        return convertToResponse(request);
    }

    private RentalRequestResponse convertToResponse(RentalRequest request) {
        ShareItem item = shareItemRepository.findById(request.getItemId()).orElse(null);
        MemberDto owner = memberService.getMemberById(request.getOwnerId());
        MemberDto requester = memberService.getMemberById(request.getRequesterId());

        ShareItemResponse itemResponse = item != null ? ShareItemResponse.fromEntity(item, owner) : null;
        return RentalRequestResponse.fromEntity(request, itemResponse, requester, owner);
    }
}
