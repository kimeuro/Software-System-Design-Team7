package cnu_game.model.boss;

/**
 * 보스전의 진행 단계.
 */
public enum BattlePhase {
    /** 플레이어가 기술을 골라 공격하는 단계. */
    PLAYER_ATTACK,
    /** 보스가 탄막을 쏘고 플레이어가 회피하는 단계. */
    BOSS_ATTACK,
    /** 전투가 끝난 상태. */
    END
}
