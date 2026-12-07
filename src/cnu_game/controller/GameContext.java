package cnu_game.controller;

import cnu_game.common.EndingType;
import cnu_game.common.Screen;
import cnu_game.common.StatEvent;
import cnu_game.model.GameState;
import cnu_game.model.ItemEffectManager;
import cnu_game.view.MainFrame;
import cnu_game.common.GameConfig;
import cnu_game.model.Player;
import cnu_game.model.GameStateListener;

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
    /** 창업 엔딩을 이미 띄웠는지. 용돈이 기준 아래로 내려가면(재시작) 다시 false가 된다. */
    private boolean startupShown = false;

    
    
    /** 공유 객체를 만들고, 아이템 효과가 바뀌면 화면에 알리도록 연결한다. */
    public GameContext() {
        effects.setChangeListener(() -> state.fireEffectsChanged(effects));
        endingController = new EndingController(this);
        state.addListener(new GameStateListener() {
            @Override
            public void onStatsChanged(Player player) {
                checkStartup(player.getMoney());
            }

            @Override
            public void onGradeChanged(int grade) {
            }

            @Override
            public void onEffectsChanged(ItemEffectManager e) {
            }
        });
    }

    /**
     * 용돈이 창업 기준에 도달하면 창업 엔딩을 한 번만 띄운다.
     *
     * @param money 현재 용돈
     */
    private void checkStartup(int money) {
        if (money < GameConfig.STARTUP_MONEY) {
            startupShown = false;
            return;
        }
        if (!startupShown) {
            startupShown = true;
            endingController.start(EndingType.STARTUP);
        }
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
            endingController.start(EndingType.HOSPITAL_OVERWORK);
            return;
        }
        if (events.contains(StatEvent.OVERLOAD_STARTED)) {
            endingController.start(EndingType.HAIR_LOSS);
        }
    }

}
