package cnu_game.common;

/**
 * Player 스탯을 바꾼 결과로 발생한 사건.
 * <p>스탯 변경 메서드가 반환하며, GameContext.handleEvents()에서 처리한다.</p>
 */
public enum StatEvent {
    /** 스트레스 100 도달 (과부하 시작) */
    OVERLOAD_STARTED,
    /** 체력 0 도달 (병원행) */
    HOSPITAL
}
