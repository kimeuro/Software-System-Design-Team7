// ===== cnu_game/controller/MinigameController.java =====
package cnu_game.controller;

import java.awt.CardLayout;
import java.util.EnumMap;
import java.util.Map;

import javax.swing.JPanel;

import cnu_game.common.MinigameType;
import cnu_game.common.Screen;
import cnu_game.model.minigame.MinigameInput;
import cnu_game.model.minigame.MinigameResult;
import cnu_game.model.minigame.MinigameService;
import cnu_game.view.minigame.AbstractMinigamePanel;
import cnu_game.view.minigame.AttendancePanel;
import cnu_game.view.minigame.CourseRegistrationPanel;
import cnu_game.view.minigame.CrammingPanel;
import cnu_game.view.minigame.MinigameSelectPanel;
import cnu_game.view.minigame.SeatGrabPanel;
import cnu_game.view.minigame.ShuttleBusPanel;

/**
 * UC5 미니게임 컨트롤러.
 * <p>선택 화면은 {@link Screen#MINIGAME_SELECT}, 플레이 화면은
 * {@link Screen#MINIGAME_PLAY}에 등록된다. 플레이 화면은 게임 5종 패널을
 * 내부 CardLayout으로 전환한다. 플레이 종료 시 {@link MinigameService}의
 * 판정 결과를 ctx.handleEvents(...)에 넘긴다.</p>
 */
public class MinigameController {

    /** 공유 객체 보관함. */
    private final GameContext ctx;

    /** 판정·보상 반영 모델. */
    private final MinigameService service;

    /** 미니게임 선택 화면. */
    private final MinigameSelectPanel selectPanel;

    /** 게임 5종을 담는 플레이 루트 패널. */
    private final JPanel playRoot;

    /** 플레이 루트 패널의 카드 레이아웃. */
    private final CardLayout cards;

    /** 미니게임 종류별 게임 패널. */
    private final Map<MinigameType, AbstractMinigamePanel> gamePanels;

    /** 선택 화면으로 돌아갈 때 실행할 동작 (클리커의 미니게임 팝업 열기) */
    private Runnable onBackToSelect;

    /**
     * 미니게임 컨트롤러를 생성한다.
     *
     * @param ctx 공유 객체 보관함
     */
    public MinigameController(GameContext ctx) {
        this.ctx = ctx;
        this.service = new MinigameService(ctx.getState().getPlayer());
        this.selectPanel = new MinigameSelectPanel(this);
        this.cards = new CardLayout();
        this.playRoot = new JPanel(cards);
        this.gamePanels = new EnumMap<>(MinigameType.class);

        registerGame(new ShuttleBusPanel(this));
        registerGame(new AttendancePanel(this));
        registerGame(new SeatGrabPanel(this));
        registerGame(new CrammingPanel(this));
        registerGame(new CourseRegistrationPanel(this));
    }

    /**
     * 게임 패널을 플레이 루트와 종류별 맵에 등록한다.
     *
     * @param panel 등록할 게임 패널
     */
    private void registerGame(AbstractMinigamePanel panel) {
        gamePanels.put(panel.getType(), panel);
        playRoot.add(panel, panel.getType().name());
    }

    /**
     * 선택 화면에서 특정 미니게임을 시작한다. (규칙 안내 단계부터)
     *
     * @param type 시작할 미니게임 종류
     */
    public void startGame(MinigameType type) {
        AbstractMinigamePanel panel = gamePanels.get(type);
        panel.prepare();
        cards.show(playRoot, type.name());
        ctx.showScreen(Screen.MINIGAME_PLAY);
    }

    /**
     * 플레이 종료를 처리한다. 판정 후 발생한 사건을 ctx.handleEvents(...)에
     * 넘기고 결과를 반환한다.
     *
     * @param input 뷰에서 넘어온 플레이 결과
     * @return 판정 결과(뷰가 결과 화면 표시에 사용)
     */
    public MinigameResult finishGame(MinigameInput input) {
        MinigameResult result = service.play(input);
        ctx.handleEvents(result.getEvents());
        return result;
    }

    /**
     * 미니게임 선택 화면으로 돌아간다.
     */
    public void backToSelect() {
        ctx.showScreen(Screen.CLICKER);
        if (onBackToSelect != null) {
            onBackToSelect.run();
        }
    }
    /**
     * 선택 화면 복귀 시 실행할 동작을 지정한다.
     *
     * @param action 클리커 화면의 미니게임 팝업을 여는 동작
     */
    public void setOnBackToSelect(Runnable action) {
        this.onBackToSelect = action;
    }
    /**
     * 미니게임을 끝내고 클리커 화면으로 돌아간다.
     */
    public void exitToClicker() {
        ctx.showScreen(Screen.CLICKER);
    }

    /**
     * Screen.MINIGAME_SELECT에 등록할 선택 패널을 반환한다.
     *
     * @return 미니게임 선택 패널
     */
    public JPanel getSelectPanel() {
        return selectPanel;
    }

    /**
     * Screen.MINIGAME_PLAY에 등록할 플레이 패널을 반환한다.
     *
     * @return 게임 5종을 담은 플레이 루트 패널
     */
    public JPanel getPlayPanel() {
        return playRoot;
    }
}