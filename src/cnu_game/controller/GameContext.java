package cnu_game.controller;

import cnu_game.common.Screen;
import cnu_game.common.StatEvent;
import cnu_game.model.GameState;
import cnu_game.model.ItemEffectManager;
import cnu_game.view.MainFrame;

import java.util.Set;

/**
 * 공유 객체 보관함. 각 컨트롤러는 생성자로 이것만 받는다.
 * <p>모든 컨트롤러가 같은 Player, 같은 {@link ItemEffectManager}를 보게 된다.</p>
 *
 * <pre>
 * new ShopController(ctx), new BossBattleController(ctx) ...
 * </pre>
 */
public class GameContext {
    /** 게임 진행 상태(학년, 플레이어, 학점 기록) */
    private final GameState state = new GameState();
    /** 아이템 효과 관리자 */
    private final ItemEffectManager effects = new ItemEffectManager();
    /** 게임 창 */
    private final MainFrame frame = new MainFrame();
    /** 엔딩 진입점 */
    private final EndingController endingController;

    /** 공유 객체를 만들고, 아이템 효과가 바뀌면 화면에 알리도록 연결한다. */
    public GameContext() {
        effects.setChangeListener(() -> state.fireEffectsChanged(effects));
        endingController = new EndingController(this);
    }

    /** @return 게임 진행 상태 */
    public GameState getState()                   { return state; }

    /** @return 아이템 효과 관리자 */
    public ItemEffectManager getEffects()         { return effects; }

    /** @return 게임 창 */
    public MainFrame getFrame()                   { return frame; }

    /** @return 엔딩 컨트롤러 */
    public EndingController getEndingController() { return endingController; }

    /**
     * 화면을 전환한다.
     *
     * @param screen 보여 줄 화면
     */
    public void showScreen(Screen screen) { frame.show(screen); }

    /**
     * Player의 changeHealth/changeStress가 돌려준 사건을 처리하는 단일 창구.
     * 스탯을 바꿀 때마다 호출한다.
     *
     * <pre>
     * ctx.handleEvents(player.changeStress(1));
     * </pre>
     *
     * @param events 발생한 사건들 (비어 있으면 아무 일도 하지 않는다)
     */
    public void handleEvents(Set<StatEvent> events) {
        if (events.contains(StatEvent.HOSPITAL)) {
            state.increaseHospitalCount();
            // TODO(팀 합의): 유급/병원 엔딩 조건 충족 시
            //   endingController.start(EndingType.HOSPITAL_OVERWORK);
        }
        if (events.contains(StatEvent.OVERLOAD_STARTED)) {
            // TODO(팀 합의): 탈모 엔딩 조건 충족 시
            //   endingController.start(EndingType.HAIR_LOSS);
        }
    }
}
