package com.ligaccuver.itda.was.controller;

import com.ligaccuver.itda.was.domain.enums.Category;
import com.ligaccuver.itda.was.domain.enums.ItemStatus;
import com.ligaccuver.itda.was.dto.ShareItemCreateRequest;
import com.ligaccuver.itda.was.dto.ShareItemResponse;
import com.ligaccuver.itda.was.dto.ShareItemUpdateRequest;
import com.ligaccuver.itda.was.service.ShareItemService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/share-items")
@RequiredArgsConstructor
public class ShareItemController {

    private final ShareItemService shareItemService;

    /**
     * 공유 물품 목록 조회 (검색 및 카테고리/상태 필터링)
     */
    @GetMapping
    public ResponseEntity<List<ShareItemResponse>> getItems(
            @RequestParam(required = false) Category category,
            @RequestParam(required = false) ItemStatus status,
            @RequestParam(required = false) String keyword
    ) {
        List<ShareItemResponse> items = shareItemService.searchItems(category, status, keyword);
        return ResponseEntity.ok(items);
    }

    /**
     * 공유 물품 상세 조회
     */
    @GetMapping("/{id}")
    public ResponseEntity<ShareItemResponse> getItemDetail(@PathVariable Long id) {
        ShareItemResponse item = shareItemService.getItemDetail(id);
        return ResponseEntity.ok(item);
    }

    /**
     * 내가 등록한 물품 목록 조회
     */
    @GetMapping("/my")
    public ResponseEntity<List<ShareItemResponse>> getMyItems(
            @RequestHeader(value = "X-User-Id", defaultValue = "1") Long userId
    ) {
        List<ShareItemResponse> items = shareItemService.getMyItems(userId);
        return ResponseEntity.ok(items);
    }

    /**
     * 신규 물품 등록
     */
    @PostMapping
    public ResponseEntity<ShareItemResponse> createItem(
            @RequestBody ShareItemCreateRequest request,
            @RequestHeader(value = "X-User-Id", defaultValue = "1") Long userId
    ) {
        ShareItemResponse created = shareItemService.createItem(request, userId);
        return ResponseEntity.ok(created);
    }

    /**
     * 물품 정보 수정
     */
    @PutMapping("/{id}")
    public ResponseEntity<ShareItemResponse> updateItem(
            @PathVariable Long id,
            @RequestBody ShareItemUpdateRequest request,
            @RequestHeader(value = "X-User-Id", defaultValue = "1") Long userId
    ) {
        ShareItemResponse updated = shareItemService.updateItem(id, request, userId);
        return ResponseEntity.ok(updated);
    }

    /**
     * 물품 삭제/숨김 처리
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteItem(
            @PathVariable Long id,
            @RequestHeader(value = "X-User-Id", defaultValue = "1") Long userId
    ) {
        shareItemService.deleteItem(id, userId);
        return ResponseEntity.noContent().build();
    }
}
