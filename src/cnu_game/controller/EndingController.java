package cnu_game.controller;

import cnu_game.common.EndingType;
import cnu_game.common.Screen;
import cnu_game.model.GameState;
import cnu_game.model.ending.EndingJudge;
import cnu_game.view.ending.EndingPanel;

import java.awt.event.WindowEvent;

/**
 * 엔딩 진입점. start, startClear의 이름과 시그니처는 바꾸지 않는다. (UC7)
 * 엔딩 화면은 처음 필요할 때 만들어 Screen.ENDING으로 등록한다.
 */
public class EndingController {

    /** 공유 객체 보관함. */
    private final GameContext ctx;
    /** 엔딩 화면. 처음 사용할 때 생성한다. */
    private EndingPanel panel;

    /**
     * 엔딩 컨트롤러를 만든다.
     *
     * @param ctx 공유 객체 보관함
     */
    public EndingController(GameContext ctx) {
        this.ctx = ctx;
    }

    /**
     * 중도 엔딩을 시작한다.
     *
     * @param type 엔딩 종류 (EXPELLED, HOSPITAL_OVERWORK, HAIR_LOSS)
     */
    public void start(EndingType type) {
        show(type);
    }

    /** 4학년 클리어 엔딩을 시작한다. 창업, 평균 학점 순으로 엔딩을 결정한다. */
    public void startClear() {
        GameState state = ctx.getState();
        EndingType type = EndingJudge.judgeClear(state.getAverageGpa(), state.getPlayer().getMoney());
        show(type);
    }

    /**
     * 엔딩 화면을 구성하고 표시한다.
     *
     * @param type 표시할 엔딩
     */
    private void show(EndingType type) {
        if (panel == null) {
            panel = new EndingPanel(this::restart, this::exit);
            ctx.getFrame().register(Screen.ENDING, panel);
        }
        GameState state = ctx.getState();
        panel.showEnding(type, state.getAverageGpa(),
                state.getPlayer().getIntelLevel(), state.getPlayer().getMoney());
        ctx.showScreen(Screen.ENDING);
    }

    /** 게임 상태를 초기화하고 1학년 클리커 화면으로 돌아간다. */
    private void restart() {
        ctx.getState().reset();
        ctx.getEffects().reset();
        ctx.showScreen(Screen.CLICKER);
    }

    /** 창 닫기 요청을 보내 A의 저장 확인 창이 처리하게 한다. */
    private void exit() {
        ctx.getFrame().dispatchEvent(new WindowEvent(ctx.getFrame(), WindowEvent.WINDOW_CLOSING));
    }
}
