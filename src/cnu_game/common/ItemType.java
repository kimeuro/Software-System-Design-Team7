package cnu_game.common;

/**
 * 상점에서 판매하는 아이템 종류.
 * <p>각 아이템은 자신의 효과 유형({@link ItemCategory})을 가진다.</p>
 */

public enum ItemType {
    /** 커피: 1분간 도서관 터치 시 스트레스 증가 무시 */
    COFFEE(ItemCategory.TIMED),
    /** 약매알밥: 1분간 편의점 터치 시 체력 감소 무시 */
    ALBAP(ItemCategory.TIMED),
    /** 전공서적: 지능 포인트 획득량 1.5배 (영구) */
    MAJOR_BOOK(ItemCategory.PERMANENT),
    /** 장학금 신청서: 터치 시 3% 확률로 추가 용돈 (영구) */
    SCHOLARSHIP_FORM(ItemCategory.PERMANENT),
    /** 에너지드링크: 보스전에서 일정 시간 피해 무효화 */
    ENERGY_DRINK(ItemCategory.BOSS_BUFF),
    /** 선배의 조언: 보스전에서 추가 목숨 1개 */
    SENIOR_ADVICE(ItemCategory.BOSS_BUFF),
    /** AI 안경: 보스전 공격력 100배, 발동 실패 시 퇴학 */
    AI_GLASSES(ItemCategory.BOSS_BUFF);

    private final ItemCategory category;

    ItemType(ItemCategory category) { this.category = category; }

    /**
     * 아이템의 효과 유형을 반환한다.
     *
     * @return 효과 유형 (TIMED / PERMANENT / BOSS_BUFF)
     */
    public ItemCategory getCategory() { return category; }
}
