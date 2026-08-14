package com.ligaccuver.itda.was.config;

import com.ligaccuver.itda.was.domain.entity.Member;
import com.ligaccuver.itda.was.domain.entity.ShareItem;
import com.ligaccuver.itda.was.domain.enums.Category;
import com.ligaccuver.itda.was.domain.enums.ItemCondition;
import com.ligaccuver.itda.was.domain.enums.ItemStatus;
import com.ligaccuver.itda.was.repository.MemberRepository;
import com.ligaccuver.itda.was.repository.ShareItemRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final MemberRepository memberRepository;
    private final ShareItemRepository shareItemRepository;

    @Override
    public void run(String... args) throws Exception {
        if (memberRepository.count() == 0) {
            log.info("Seeding initial Member data...");
            Member m1 = memberRepository.save(Member.builder()
                    .name("홍길동")
                    .email("hong@ligaccuver.com")
                    .department("수행1팀")
                    .phone("010-1234-5678")
                    .build());

            Member m2 = memberRepository.save(Member.builder()
                    .name("김철수")
                    .email("kim@ligaccuver.com")
                    .department("플랫폼개발팀")
                    .phone("010-8765-4321")
                    .build());

            Member m3 = memberRepository.save(Member.builder()
                    .name("이영희")
                    .email("lee@ligaccuver.com")
                    .department("디자인팀")
                    .phone("010-5555-7777")
                    .build());

            if (shareItemRepository.count() == 0) {
                log.info("Seeding initial ShareItem data...");
                shareItemRepository.saveAll(List.of(
                        ShareItem.builder()
                                .ownerId(m1.getId())
                                .title("맥북 프로 16인치 M2 Max")
                                .category(Category.IT)
                                .description("테스트 및 시연용으로 대여 가능합니다. 충전기 포함되어 있습니다.")
                                .itemCondition(ItemCondition.EXCELLENT)
                                .location("판교사옥 5층 탕비실 옆")
                                .maxRentalDays(14)
                                .status(ItemStatus.AVAILABLE)
                                .imageUrls("https://cdn.pixabay.com/photo/2014/05/02/21/49/laptop-336373_1280.jpg")
                                .build(),
                        ShareItem.builder()
                                .ownerId(m2.getId())
                                .title("리팩터링 2판 (마틴 파울러)")
                                .category(Category.BOOK)
                                .description("깨끗하게 읽은 책입니다. 자유롭게 대여해서 읽어보세요.")
                                .itemCondition(ItemCondition.NEW)
                                .location("3층 개발팀 라운지 책장")
                                .maxRentalDays(7)
                                .status(ItemStatus.AVAILABLE)
                                .imageUrls("https://cdn.pixabay.com/photo/2015/05/15/14/47/computer-768608_1280.jpg")
                                .build(),
                        ShareItem.builder()
                                .ownerId(m3.getId())
                                .title("닌텐도 스위치 OLED + 게임 타이틀 3종")
                                .category(Category.LEISURE)
                                .description("주말이나 회식 후 사내 휴게실에서 이용하실 수 있습니다.")
                                .itemCondition(ItemCondition.GOOD)
                                .location("4층 휴게실 B존")
                                .maxRentalDays(3)
                                .status(ItemStatus.AVAILABLE)
                                .imageUrls("https://cdn.pixabay.com/photo/2021/09/07/07/11/game-console-6603120_1280.jpg")
                                .build(),
                        ShareItem.builder()
                                .ownerId(m1.getId())
                                .title("캠핑용 접이식 의자 2인 세트")
                                .category(Category.LEISURE)
                                .description("주말 캠핑이나 야외 활동 시 편하게 사용하세요.")
                                .itemCondition(ItemCondition.GOOD)
                                .location("판교사옥 지하1층 주차장 A존")
                                .maxRentalDays(5)
                                .status(ItemStatus.AVAILABLE)
                                .imageUrls("https://cdn.pixabay.com/photo/2016/11/21/16/03/camp-1846142_1280.jpg")
                                .build()
                ));
            }
            log.info("Data seeding completed successfully!");
        }
    }
}
