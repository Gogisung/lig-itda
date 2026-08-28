package com.ligaccuver.itda.was.service;

import com.ligaccuver.itda.was.domain.entity.ShareItem;
import com.ligaccuver.itda.was.domain.enums.Category;
import com.ligaccuver.itda.was.domain.enums.ItemStatus;
import com.ligaccuver.itda.was.domain.enums.Role;
import com.ligaccuver.itda.was.dto.MemberDto;
import com.ligaccuver.itda.was.dto.ShareItemCreateRequest;
import com.ligaccuver.itda.was.dto.ShareItemResponse;
import com.ligaccuver.itda.was.dto.ShareItemUpdateRequest;
import com.ligaccuver.itda.was.repository.ShareItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ShareItemService {

    private final ShareItemRepository shareItemRepository;
    private final MemberService memberService;

    public List<ShareItemResponse> searchItems(Category category, ItemStatus status, String keyword, UUID requesterId) {
        boolean isAdmin = isUserAdmin(requesterId);
        String searchKeyword = (keyword != null && !keyword.isBlank())
                ? "%" + keyword.trim().toLowerCase() + "%"
                : null;
        List<ShareItem> items = shareItemRepository.searchItems(category, status, searchKeyword);
        return items.stream()
                .filter(item -> isAdmin || item.getStatus() != ItemStatus.INACTIVE)
                .map(this::convertToResponse)
                .toList();
    }

    public ShareItemResponse getItemDetail(Long id, UUID requesterId) {
        ShareItem item = shareItemRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("해당 공유 물품을 찾을 수 없습니다. id=" + id));

        if (item.getStatus() == ItemStatus.INACTIVE && !isUserAdmin(requesterId)) {
            throw new IllegalStateException("비활성화된 물품은 관리자만 조회할 수 있습니다.");
        }

        return convertToResponse(item);
    }

    public List<ShareItemResponse> getMyItems(UUID ownerId) {
        boolean isAdmin = isUserAdmin(ownerId);
        List<ShareItem> items = shareItemRepository.findByOwnerIdOrderByCreatedAtDesc(ownerId);
        return items.stream()
                .filter(item -> isAdmin || item.getStatus() != ItemStatus.INACTIVE)
                .map(this::convertToResponse)
                .toList();
    }

    private boolean isUserAdmin(UUID userId) {
        if (userId == null) return false;
        MemberDto member = memberService.getMemberById(userId);
        return member != null && member.getRole() == Role.ADMIN;
    }

    @Transactional
    public ShareItemResponse createItem(ShareItemCreateRequest request, UUID defaultOwnerId) {
        UUID ownerId = request.getOwnerId() != null ? request.getOwnerId() : defaultOwnerId;
        if (ownerId == null) {
            throw new IllegalArgumentException("물품 제공자(ownerId) 정보가 유효하지 않습니다.");
        }

        ShareItem item = ShareItem.builder()
                .ownerId(ownerId)
                .title(request.getTitle())
                .category(request.getCategory())
                .description(request.getDescription())
                .itemCondition(request.getItemCondition())
                .location(request.getLocation())
                .maxRentalDays(request.getMaxRentalDays() != null ? request.getMaxRentalDays() : 7)
                .status(ItemStatus.AVAILABLE)
                .imageUrls(request.getImageUrls())
                .build();

        ShareItem saved = shareItemRepository.save(item);
        return convertToResponse(saved);
    }

    @Transactional
    public ShareItemResponse updateItem(Long id, ShareItemUpdateRequest request, UUID requesterId) {
        ShareItem item = shareItemRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("해당 공유 물품을 찾을 수 없습니다. id=" + id));

        if (!item.getOwnerId().equals(requesterId)) {
            throw new IllegalStateException("본인이 등록한 물품만 수정할 수 있습니다.");
        }

        if (request.getTitle() != null) item.setTitle(request.getTitle());
        if (request.getCategory() != null) item.setCategory(request.getCategory());
        if (request.getDescription() != null) item.setDescription(request.getDescription());
        if (request.getItemCondition() != null) item.setItemCondition(request.getItemCondition());
        if (request.getLocation() != null) item.setLocation(request.getLocation());
        if (request.getMaxRentalDays() != null) item.setMaxRentalDays(request.getMaxRentalDays());
        if (request.getStatus() != null) item.setStatus(request.getStatus());
        if (request.getImageUrls() != null) item.setImageUrls(request.getImageUrls());

        return convertToResponse(item);
    }

    @Transactional
    public void deleteItem(Long id, UUID requesterId) {
        ShareItem item = shareItemRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("해당 공유 물품을 찾을 수 없습니다. id=" + id));

        boolean isOwner = item.getOwnerId() != null && item.getOwnerId().equals(requesterId);
        boolean isAdmin = isUserAdmin(requesterId);

        if (!isOwner && !isAdmin) {
            throw new IllegalStateException("본인이 등록한 물품 또는 관리자만 삭제할 수 있습니다.");
        }

        item.setStatus(ItemStatus.INACTIVE);
    }

    private ShareItemResponse convertToResponse(ShareItem item) {
        MemberDto owner = memberService.getMemberById(item.getOwnerId());
        return ShareItemResponse.fromEntity(item, owner);
    }
}
