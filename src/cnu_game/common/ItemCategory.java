package cnu_game.common;

/**
 * 상점 아이템의 효과 유형. (Use Case 4)
 */

public enum ItemCategory {
    /** 구매 후 1분간 지속되는 효과 */
    TIMED,
    /** 구매 즉시 영구 적용되는 효과 */
    PERMANENT,
    /** 다음 보스전 입장 시 자동 적용되는 대기 버프 */
    BOSS_BUFF
}