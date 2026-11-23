package cnu_game.controller;

import javax.swing.SwingUtilities;

/**
 * 프로그램 진입점. main은 이 파일 하나뿐이다. (UC1 담당 A가 확장)
 * <p>각자 만든 화면은 여기서 register 한다.</p>
 */
public class GameController {
    /**
     * 게임을 실행한다.
     *
     * @param args 사용하지 않음
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            GameContext ctx = new GameContext();

            // TODO(A): 저장 데이터 불러오기 (UC1)
            // TODO(A): ctx.getFrame().setTopPanel(new StatusBarPanel(ctx));
            // TODO(A): ctx.getFrame().setBottomPanel(new BottomMenuPanel(ctx));
            // TODO: 각자 화면 등록
            //   ctx.getFrame().register(Screen.CLICKER, new ClickerController(ctx).getPanel());
            //   ctx.getFrame().register(Screen.SHOP,    new ShopController(ctx).getPanel());
            //   ctx.getFrame().register(Screen.BOSS_ATTACK, new BossBattleController(ctx).getAttackPanel());

            ctx.getFrame().setVisible(true);
        });
    }
}