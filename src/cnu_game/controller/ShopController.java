// ===== cnu_game/controller/ShopController.java =====
package cnu_game.controller;

import javax.swing.JPanel;

import cnu_game.common.GameConfig;
import cnu_game.common.ItemCategory;
import cnu_game.common.ItemType;
import cnu_game.common.Screen;
import cnu_game.model.shop.PurchaseResult;
import cnu_game.model.shop.Shop;
import cnu_game.view.shop.ShopPanel;

/**
 * UC4 상점 화면의 컨트롤러.
 * 뷰의 구매 요청을 {@link Shop}에 위임하고, 화면 복귀를 처리한다.
 */
public class ShopController {

    /** 공유 객체 보관함. */
    private final GameContext ctx;

    /** 구매 로직을 담당하는 상점 모델. */
    private final Shop shop;

    /** 상점 화면 패널. */
    private final ShopPanel panel;

    /**
     * 상점 컨트롤러를 생성한다. 패널을 상태 리스너로 등록해
     * 용돈이 바뀔 때마다 화면이 자동 갱신되게 한다.
     *
     * @param ctx 공유 객체 보관함
     */
    public ShopController(GameContext ctx) {
        this.ctx = ctx;
        this.shop = new Shop(ctx.getState().getPlayer(), ctx.getEffects());
        this.panel = new ShopPanel(this);
        ctx.getState().addListener(panel);
    }

    /**
     * 아이템 구매를 시도한다.
     *
     * @param item 구매할 아이템
     * @return 구매 결과
     */
    public PurchaseResult purchase(ItemType item) {
        return shop.buy(item);
    }

    /**
     * 아이템 가격을 조회한다. (뷰 표시용)
     *
     * @param item 가격을 조회할 아이템
     * @return 가격
     */
    public int getPrice(ItemType item) {
        return GameConfig.getPrice(item);
    }

    /**
     * 현재 보유 용돈을 조회한다. (뷰 표시용)
     *
     * @return 보유 용돈
     */
    public int getMoney() {
        return ctx.getState().getPlayer().getMoney();
    }

    /**
     * 영구/보스 버프 아이템을 이미 보유 중인지 확인한다. (뷰 표시용)
     *
     * @param item 확인할 아이템
     * @return TIMED가 아닌 아이템을 보유 중이면 true
     */
    public boolean isOwned(ItemType item) {
        return item.getCategory() != ItemCategory.TIMED && ctx.getEffects().isActive(item);
    }

    /**
     * 클리커 화면으로 돌아간다.
     */
    public void goBack() {
        ctx.showScreen(Screen.CLICKER);
    }

    /**
     * 화면 등록용 상점 패널을 돌려준다.
     *
     * @return 상점 화면 패널
     */
    public JPanel getPanel() {
        return panel;
    }
}