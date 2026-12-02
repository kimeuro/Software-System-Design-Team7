// ===== cnu_game/controller/LevelUpController.java =====
package cnu_game.controller;

import cnu_game.model.levelup.LevelUpService;

/**
 * 지능 레벨업 컨트롤러. (UC3)
 * 레벨업 버튼은 클리커 화면에 있어서, ClickerController가 이 컨트롤러를 호출한다.
 */
public class LevelUpController {

    /** 공유 객체 보관함 */
    private final GameContext ctx;
    /** 레벨업 서비스 */
    private final LevelUpService service;

    /**
     * 컨트롤러를 만든다.
     *
     * @param ctx 공유 객체 보관함
     */
    public LevelUpController(GameContext ctx) {
        this.ctx = ctx;
        this.service = new LevelUpService(ctx.getState());
    }

    /**
     * 레벨업을 시도한다.
     *
     * @return 결과
     */
    public LevelUpService.Result levelUp() {
        return service.levelUp();
    }

    /**
     * 레벨업 서비스를 돌려준다. (요구 포인트 표시용)
     *
     * @return 서비스
     */
    public LevelUpService getService() {
        return service;
    }
}
