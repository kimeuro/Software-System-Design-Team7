// ===== cnu_game/model/levelup/LevelUpService.java =====
package cnu_game.model.levelup;

import cnu_game.common.GameConfig;
import cnu_game.model.GameState;
import cnu_game.model.Player;

/**
 * 지능 레벨업 처리. (UC3)
 * 레벨은 현재 학년의 최대 레벨({@link GameConfig#getMaxIntelLevel(int)})을 넘지 못한다.
 * 보스전 공격력·피해 감소·학점 완화는 GameConfig가 현재 레벨로 계산하므로 여기서 따로 갱신하지 않는다.
 */
public class LevelUpService {

    /** 레벨업 시도 결과 */
    public enum Result {
        /** 레벨업 성공 */
        SUCCESS,
        /** 지능 포인트 부족 */
        NOT_ENOUGH_POINTS,
        /** 이번 학년 최대 레벨 도달 */
        MAX_LEVEL
    }

    // TODO(GameConfig 추가 요청): 레벨업 요구 포인트는 팀 합의 미정. 임시값이며 커밋 전 GameConfig로 교체.
    /** 1레벨에서 2레벨로 갈 때 요구 포인트 */
    private static final int BASE_COST = 10;
    /** 레벨이 1 오를 때마다 늘어나는 요구 포인트 */
    private static final int COST_PER_LEVEL = 5;

    /** 게임 상태 (학년 확인용) */
    private final GameState state;

    /**
     * 서비스를 만든다.
     *
     * @param state 게임 상태
     */
    public LevelUpService(GameState state) {
        this.state = state;
    }

    /**
     * 해당 레벨에서 다음 레벨로 가는 데 필요한 지능 포인트.
     *
     * @param level 현재 레벨 (1 이상)
     * @return 요구 포인트
     */
    public int getRequiredPoints(int level) {
        return BASE_COST + (level - 1) * COST_PER_LEVEL;
    }

    /**
     * 현재 레벨이 이번 학년 최대인지 확인한다.
     *
     * @return 최대 레벨이면 true
     */
    public boolean isMaxLevel() {
        return state.getPlayer().getIntelLevel() >= GameConfig.getMaxIntelLevel(state.getGrade());
    }

    /**
     * 지금 레벨업이 가능한지 확인만 한다. 스탯은 바꾸지 않는다.
     *
     * @return 가능하면 SUCCESS, 아니면 이유
     */
    public Result check() {
        Player p = state.getPlayer();
        if (isMaxLevel()) {
            return Result.MAX_LEVEL;
        }
        if (p.getIntelPoint() < getRequiredPoints(p.getIntelLevel())) {
            return Result.NOT_ENOUGH_POINTS;
        }
        return Result.SUCCESS;
    }

    /**
     * 레벨업을 시도한다. 성공하면 요구 포인트를 차감하고 레벨을 1 올린다.
     *
     * @return 결과
     */
    public Result levelUp() {
        Result r = check();
        if (r != Result.SUCCESS) {
            return r;
        }
        Player p = state.getPlayer();
        int level = p.getIntelLevel();
        p.addIntelPoint(-getRequiredPoints(level));
        p.setIntelLevel(level + 1);
        return Result.SUCCESS;
    }
}
