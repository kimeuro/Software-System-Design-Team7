package cnu_game.controller;

import cnu_game.common.Screen;
import javax.swing.SwingUtilities;
import javax.swing.JFrame;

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

            ClickerController clicker = new ClickerController(ctx);
            LevelUpController levelUp = new LevelUpController(ctx);
            SaveController save = new SaveController(ctx);

            // A: 화면 등록과 상·하단 바
            ctx.getFrame().register(Screen.CLICKER, clicker.getPanel());
            clicker.install();
            clicker.setLevelUpController(levelUp);
            save.installWindowClosing();
            clicker.getStatusBar().setSaveAction(save::requestExit);

            // B: 보스전 화면 등록
            BossBattleController boss = new BossBattleController(ctx);
            ctx.getFrame().register(Screen.BOSS_ATTACK, boss.getAttackPanel());
            ctx.getFrame().register(Screen.BOSS_DODGE, boss.getDodgePanel());

            // C: 미니게임 (선택은 A의 팝업, 플레이만 전체 화면)
            MinigameController minigame = new MinigameController(ctx);
            ctx.getFrame().register(Screen.MINIGAME_PLAY, minigame.getPlayPanel());
            clicker.setMinigameController(minigame);

            // TODO: 각자 화면 등록
            //   ctx.getFrame().register(Screen.ENDING, ...);

            // UC1: 시작 화면 (새 게임 / 불러오기 / 종료)
            Runnable begin = () -> {
                save.setGameStarted(true);
                clicker.startGame();
            };
            clicker.showTitle(
                    () -> { if (save.newGame()) begin.run(); },
                    () -> { if (save.loadGame()) begin.run(); },
                    save::exit,
                    save.hasSave());
            // 제목 표시줄이 있는 전체 화면(최대화)으로 시작한다.
            // 복원 버튼을 누르면 1280x800 창이 된다.
            JFrame frame = ctx.getFrame();
            frame.setSize(1280, 800);
            frame.setLocationRelativeTo(null);
            frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
            ctx.showScreen(Screen.CLICKER);
            ctx.getFrame().setVisible(true);
        });
    }

}
