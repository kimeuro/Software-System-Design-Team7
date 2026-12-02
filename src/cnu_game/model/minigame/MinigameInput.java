// ===== cnu_game/model/minigame/MinigameInput.java =====
package cnu_game.model.minigame;

import cnu_game.common.MinigameType;

/**
 * 뷰(미니게임 패널)에서 모델로 넘기는 플레이 결과 데이터. 불변 DTO.
 */
public class MinigameInput {

    /** 플레이한 미니게임 종류. */
    private final MinigameType type;

    /** 플레이 중 얻은 점수. */
    private final int score;

    /**
     * 플레이 결과 입력을 생성한다.
     *
     * @param type  플레이한 미니게임 종류
     * @param score 얻은 점수(0 이상)
     */
    public MinigameInput(MinigameType type, int score) {
        this.type = type;
        this.score = score;
    }

    /**
     * 플레이한 미니게임 종류를 반환한다.
     *
     * @return 미니게임 종류
     */
    public MinigameType getType() {
        return type;
    }

    /**
     * 플레이 중 얻은 점수를 반환한다.
     *
     * @return 점수
     */
    public int getScore() {
        return score;
    }
}