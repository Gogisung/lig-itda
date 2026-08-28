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
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/share-items")
@RequiredArgsConstructor
public class ShareItemController {

    private final ShareItemService shareItemService;

    @GetMapping
    public ResponseEntity<List<ShareItemResponse>> getItems(
            @RequestParam(required = false) Category category,
            @RequestParam(required = false) ItemStatus status,
            @RequestParam(required = false) String keyword,
            @RequestHeader(value = "X-User-Id", required = false) UUID userId
    ) {
        List<ShareItemResponse> items = shareItemService.searchItems(category, status, keyword, userId);
        return ResponseEntity.ok(items);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ShareItemResponse> getItemDetail(
            @PathVariable Long id,
            @RequestHeader(value = "X-User-Id", required = false) UUID userId
    ) {
        ShareItemResponse item = shareItemService.getItemDetail(id, userId);
        return ResponseEntity.ok(item);
    }

    @GetMapping("/my")
    public ResponseEntity<List<ShareItemResponse>> getMyItems(
            @RequestHeader(value = "X-User-Id", required = false) UUID userId
    ) {
        List<ShareItemResponse> items = shareItemService.getMyItems(userId);
        return ResponseEntity.ok(items);
    }

    @PostMapping
    public ResponseEntity<ShareItemResponse> createItem(
            @RequestBody ShareItemCreateRequest request,
            @RequestHeader(value = "X-User-Id", required = false) UUID userId
    ) {
        ShareItemResponse created = shareItemService.createItem(request, userId);
        return ResponseEntity.ok(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ShareItemResponse> updateItem(
            @PathVariable Long id,
            @RequestBody ShareItemUpdateRequest request,
            @RequestHeader(value = "X-User-Id", required = false) UUID userId
    ) {
        ShareItemResponse updated = shareItemService.updateItem(id, request, userId);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteItem(
            @PathVariable Long id,
            @RequestHeader(value = "X-User-Id", required = false) UUID userId
    ) {
        shareItemService.deleteItem(id, userId);
        return ResponseEntity.noContent().build();
    }
}
