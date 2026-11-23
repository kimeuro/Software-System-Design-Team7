package cnu_game.controller;

import cnu_game.common.EndingType;
import cnu_game.common.Screen;

/**
 * 엔딩 진입점. 이 두 메서드의 이름은 바꾸지 않는다.
 * <p>실제 엔딩 화면과 판정 로직은 UC7 담당자가 채운다. (Use Case 7)</p>
 *
 * <pre>
 * ctx.getEndingController().start(EndingType.EXPELLED);
 * ctx.getEndingController().startClear();
 * </pre>
 */
public class EndingController {
    /** 공유 객체 보관함 */
    private final GameContext ctx;

    /**
     * @param ctx 공유 객체 보관함
     */
    public EndingController(GameContext ctx) { this.ctx = ctx; }

    /**
     * 중도 엔딩을 시작한다.
     *
     * @param type 엔딩 종류 (EXPELLED, HOSPITAL_OVERWORK, HAIR_LOSS)
     */
    public void start(EndingType type) {
        // TODO(UC7 담당): 엔딩 화면 구성
        System.out.println("[엔딩 진입] " + type);
        ctx.showScreen(Screen.ENDING);
    }

    /** 4학년 클리어 엔딩을 시작한다. 평균 학점·용돈으로 엔딩을 내부에서 결정한다. */
    public void startClear() {
        // TODO(UC7 담당): 평균 학점 = ctx.getState().getAverageGpa(), 용돈 = ctx.getState().getPlayer().getMoney()
        System.out.println("[클리어 엔딩 진입]");
        ctx.showScreen(Screen.ENDING);
    }
}