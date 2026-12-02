// ===== cnu_game/model/minigame/MinigameResult.java =====
package cnu_game.model.minigame;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import cnu_game.common.StatEvent;

/**
 * 미니게임 판정 결과 DTO.
 * <p>성공 여부, 적용된 스탯 변화량, 스탯 변경 중 발생한 사건을 담는다.
 * 컨트롤러는 {@link #getEvents()}를 ctx.handleEvents(...)에 반드시 넘긴다.</p>
 */
public class MinigameResult {

    /** 성공 여부. */
    private final boolean success;

    /** 성공 보상으로 지급된 지능 포인트(실패 시 0). */
    private final int intelDelta;

    /** 적용된 체력 변화량(양수면 성공 보상 회복, 음수면 패널티 감소). */
    private final int healthDelta;

    /** 적용된 스트레스 변화량(음수면 감소). */
    private final int stressDelta;

    /** 스탯 변경 중 발생한 사건(병원행, 과부하 등). */
    private final Set<StatEvent> events;

    /**
     * 판정 결과를 생성한다.
     *
     * @param success     성공 여부
     * @param intelDelta  지급된 지능 포인트
     * @param healthDelta 적용된 체력 변화량
     * @param stressDelta 적용된 스트레스 변화량
     * @param events      스탯 변경 중 발생한 사건 집합
     */
    public MinigameResult(boolean success, int intelDelta, int healthDelta,
                          int stressDelta, Set<StatEvent> events) {
        this.success = success;
        this.intelDelta = intelDelta;
        this.healthDelta = healthDelta;
        this.stressDelta = stressDelta;
        this.events = Collections.unmodifiableSet(new HashSet<>(events));
    }

    /**
     * 성공 여부를 반환한다.
     *
     * @return 성공이면 true
     */
    public boolean isSuccess() {
        return success;
    }

    /**
     * 지급된 지능 포인트를 반환한다.
     *
     * @return 지능 포인트 변화량(실패 시 0)
     */
    public int getIntelDelta() {
        return intelDelta;
    }

    /**
     * 적용된 체력 변화량을 반환한다.
     *
     * @return 체력 변화량(음수면 감소)
     */
    public int getHealthDelta() {
        return healthDelta;
    }

    /**
     * 적용된 스트레스 변화량을 반환한다.
     *
     * @return 스트레스 변화량(음수면 감소)
     */
    public int getStressDelta() {
        return stressDelta;
    }

    /**
     * 스탯 변경 중 발생한 사건 집합을 반환한다.
     *
     * @return 수정 불가능한 사건 집합
     */
    public Set<StatEvent> getEvents() {
        return events;
    }
}