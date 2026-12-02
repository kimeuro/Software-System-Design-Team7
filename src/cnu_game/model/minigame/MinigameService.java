// ===== cnu_game/model/minigame/MinigameService.java =====
package cnu_game.model.minigame;

import java.util.HashSet;
import java.util.Set;

import cnu_game.common.GameConfig;
import cnu_game.common.MinigameType;
import cnu_game.common.StatEvent;
import cnu_game.model.Player;

/**
 * UC5 미니게임의 판정과 보상·패널티 반영.
 * <p>성공 기준과 수치는 전부 {@link GameConfig}에서 가져오고,
 * 스탯 변경은 {@link Player}의 메서드로만 수행한다.</p>
 */
public class MinigameService {

    /** 보상·패널티가 반영될 플레이어. */
    private final Player player;

    /**
     * 미니게임 서비스를 생성한다.
     *
     * @param player 보상·패널티 반영 대상 플레이어
     */
    public MinigameService(Player player) {
        this.player = player;
    }

    /**
     * 플레이 결과를 판정하고 보상 또는 패널티를 반영한다.
     * <p>성공 기준: 점수가 {@code GameConfig.getMinigameSuccessScore(type)} 이상.
     * 성공 시 종목별 보상(지능 포인트, 체력 회복, 스트레스 감소)을,
     * 실패 시 종목별 패널티(체력 감소, 스트레스 증가)를 적용한다. (UC5 5.1, 6)</p>
     *
     * @param input 뷰에서 넘어온 플레이 결과(게임 종류, 점수)
     * @return 판정 결과. 호출자는 {@link MinigameResult#getEvents()}를
     *         ctx.handleEvents(...)에 반드시 넘긴다
     */
    public MinigameResult play(MinigameInput input) {
        MinigameType type = input.getType();
        boolean success = input.getScore() >= GameConfig.getMinigameSuccessScore(type);

        Set<StatEvent> events = new HashSet<>();
        int intelDelta = 0;
        int healthDelta;
        int stressDelta;

        if (success) {
            intelDelta = GameConfig.getMinigameIntelReward(type);
            healthDelta = GameConfig.getMinigameSuccessHealthDelta(type);
            stressDelta = GameConfig.getMinigameSuccessStressDelta(type);
            player.addIntelPoint(intelDelta);
            events.addAll(player.changeHealth(healthDelta));
            events.addAll(player.changeStress(stressDelta));
        } else {
            healthDelta = GameConfig.getMinigameFailHealthDelta(type);
            stressDelta = GameConfig.getMinigameFailStressDelta(type);
            events.addAll(player.changeHealth(healthDelta));
            events.addAll(player.changeStress(stressDelta));
        }

        return new MinigameResult(success, intelDelta, healthDelta, stressDelta, events);
    }
}