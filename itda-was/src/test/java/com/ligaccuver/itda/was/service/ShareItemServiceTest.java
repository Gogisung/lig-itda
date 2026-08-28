package com.ligaccuver.itda.was.service;

import com.ligaccuver.itda.was.domain.entity.ShareItem;
import com.ligaccuver.itda.was.domain.enums.Category;
import com.ligaccuver.itda.was.domain.enums.ItemCondition;
import com.ligaccuver.itda.was.domain.enums.ItemStatus;
import com.ligaccuver.itda.was.domain.enums.Role;
import com.ligaccuver.itda.was.dto.MemberDto;
import com.ligaccuver.itda.was.dto.ShareItemResponse;
import com.ligaccuver.itda.was.repository.ShareItemRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;

@ExtendWith(MockitoExtension.class)
class ShareItemServiceTest {

    @Mock
    private ShareItemRepository shareItemRepository;

    @Mock
    private MemberService memberService;

    @InjectMocks
    private ShareItemService shareItemService;

    @Test
    @DisplayName("INACTIVE 물품 상세 조회 - ADMIN 권한일 때는 정상 반환")
    void getItemDetail_inactiveItem_adminCanView() {
        // given
        UUID adminId = UUID.randomUUID();
        ShareItem inactiveItem = ShareItem.builder()
                .id(1L)
                .title("비활성화 물품")
                .status(ItemStatus.INACTIVE)
                .ownerId(adminId)
                .build();

        given(shareItemRepository.findById(1L)).willReturn(Optional.of(inactiveItem));
        given(memberService.getMemberById(adminId)).willReturn(MemberDto.builder().id(adminId).role(Role.ADMIN).build());

        // when
        ShareItemResponse response = shareItemService.getItemDetail(1L, adminId);

        // then
        assertThat(response).isNotNull();
        assertThat(response.getStatus()).isEqualTo(ItemStatus.INACTIVE);
    }

    @Test
    @DisplayName("INACTIVE 물품 상세 조회 - USER 권한일 때는 예외 발생")
    void getItemDetail_inactiveItem_userCannotView() {
        // given
        UUID userId = UUID.randomUUID();
        ShareItem inactiveItem = ShareItem.builder()
                .id(1L)
                .title("비활성화 물품")
                .status(ItemStatus.INACTIVE)
                .ownerId(UUID.randomUUID())
                .build();

        given(shareItemRepository.findById(1L)).willReturn(Optional.of(inactiveItem));
        given(memberService.getMemberById(userId)).willReturn(MemberDto.builder().id(userId).role(Role.USER).build());

        // then
        assertThatThrownBy(() -> shareItemService.getItemDetail(1L, userId))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("비활성화된 물품은 관리자만 조회할 수 있습니다.");
    }

    @Test
    @DisplayName("물품 검색 - 일반 사용자는 INACTIVE 상태 물품이 검색 결과에서 제외됨")
    void searchItems_userFiltersInactiveItems() {
        // given
        UUID userId = UUID.randomUUID();
        ShareItem activeItem = ShareItem.builder().id(1L).title("활성 물품").status(ItemStatus.AVAILABLE).ownerId(userId).build();
        ShareItem inactiveItem = ShareItem.builder().id(2L).title("비활성 물품").status(ItemStatus.INACTIVE).ownerId(userId).build();

        given(shareItemRepository.searchItems(null, null, null)).willReturn(List.of(activeItem, inactiveItem));
        given(memberService.getMemberById(userId)).willReturn(MemberDto.builder().id(userId).role(Role.USER).build());

        // when
        List<ShareItemResponse> result = shareItemService.searchItems(null, null, null, userId);

        // then
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getId()).isEqualTo(1L);
    }

    @Test
    @DisplayName("물품 검색 - ADMIN 사용자는 INACTIVE 상태 물품도 검색 결과에 포함됨")
    void searchItems_adminIncludesInactiveItems() {
        // given
        UUID adminId = UUID.randomUUID();
        ShareItem activeItem = ShareItem.builder().id(1L).title("활성 물품").status(ItemStatus.AVAILABLE).ownerId(adminId).build();
        ShareItem inactiveItem = ShareItem.builder().id(2L).title("비활성 물품").status(ItemStatus.INACTIVE).ownerId(adminId).build();

        given(shareItemRepository.searchItems(null, null, null)).willReturn(List.of(activeItem, inactiveItem));
        given(memberService.getMemberById(adminId)).willReturn(MemberDto.builder().id(adminId).role(Role.ADMIN).build());

        // when
        List<ShareItemResponse> result = shareItemService.searchItems(null, null, null, adminId);

        // then
        assertThat(result).hasSize(2);
    }

    @Test
    @DisplayName("물품 삭제 - ADMIN 사용자는 타인의 물품도 삭제(INACTIVE)할 수 있음")
    void deleteItem_byAdmin_success() {
        // given
        UUID adminId = UUID.randomUUID();
        UUID ownerId = UUID.randomUUID();
        ShareItem item = ShareItem.builder().id(1L).title("테스트 물품").status(ItemStatus.AVAILABLE).ownerId(ownerId).build();

        given(shareItemRepository.findById(1L)).willReturn(Optional.of(item));
        given(memberService.getMemberById(adminId)).willReturn(MemberDto.builder().id(adminId).role(Role.ADMIN).build());

        // when
        shareItemService.deleteItem(1L, adminId);

        // then
        assertThat(item.getStatus()).isEqualTo(ItemStatus.INACTIVE);
    }

    @Test
    @DisplayName("물품 삭제 - 소유자도 아니고 ADMIN도 아닌 사용자는 삭제 불가 예외 발생")
    void deleteItem_byNonOwnerNonAdmin_throwsException() {
        // given
        UUID userId = UUID.randomUUID();
        UUID ownerId = UUID.randomUUID();
        ShareItem item = ShareItem.builder().id(1L).title("테스트 물품").status(ItemStatus.AVAILABLE).ownerId(ownerId).build();

        given(shareItemRepository.findById(1L)).willReturn(Optional.of(item));
        given(memberService.getMemberById(userId)).willReturn(MemberDto.builder().id(userId).role(Role.USER).build());

        // then
        assertThatThrownBy(() -> shareItemService.deleteItem(1L, userId))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("본인이 등록한 물품 또는 관리자만 삭제할 수 있습니다.");
    }
}
