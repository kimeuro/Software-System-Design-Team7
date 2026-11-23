package cnu_game.common;

/**
 * 게임 화면 종류.
 * <p>MainFrame이 이 값으로 화면(패널)을 등록하고 전환한다.</p>
 */

public enum Screen {
    /** 메인 클리커 화면 */
    CLICKER,
    /** 상점 화면 */
    SHOP,
    /** 미니게임 선택 화면 */
    MINIGAME_SELECT,
    /** 미니게임 플레이 화면 */
    MINIGAME_PLAY,
    /** 보스전 플레이어 공격 단계 화면 */
    BOSS_ATTACK,
    /** 보스전 탄막 회피 단계 화면 */
    BOSS_DODGE,
    /** 엔딩 화면 */
    ENDING
}