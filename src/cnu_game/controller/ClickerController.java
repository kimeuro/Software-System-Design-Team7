// ===== cnu_game/controller/ClickerController.java =====
package cnu_game.controller;

import cnu_game.common.*;
import cnu_game.model.GameStateListener;
import cnu_game.model.ItemEffectManager;
import cnu_game.model.Player;
import cnu_game.model.clicker.ClickResult;
import cnu_game.model.clicker.ClickerService;
import cnu_game.model.clicker.ItemPurchaseService;
import cnu_game.model.levelup.LevelUpService;
import cnu_game.view.BottomMenuPanel;
import cnu_game.view.StatusBarPanel;
import cnu_game.view.clicker.ClickerPanel;
import cnu_game.view.clicker.ClickerStagePanel;
import cnu_game.view.clicker.MinigamePopupPanel;
import cnu_game.view.clicker.ShopPopupPanel;
import cnu_game.view.clicker.TitlePanel;
import cnu_game.view.clicker.UiTheme;
import java.awt.Component;
import java.awt.Container;
import java.awt.Point;
import javax.swing.AbstractButton;
import javax.swing.JPanel;
import javax.swing.Timer;

/**
 * 클리커 화면(UC2)의 컨트롤러.
 * 상·하단 바와 가운데 화면을 만들고, 터치(마우스·스페이스바), 장소 변경, 레벨업, 상점 구매,
 * 아이템 효과 타이머, 시작 화면, 상점·미니게임 팝업을 연결한다.
 */
public class ClickerController {

    /** 아이템 효과 시간을 깎는 주기(ms). 게임 수치가 아니라 화면 갱신 주기다. */
    private static final int TICK_MILLIS = 250;

    /** 공유 객체 보관함 */
    private final GameContext ctx;
    /** 상단 상태 바 */
    private final StatusBarPanel statusBar;
    /** 하단 메뉴 바 */
    private final BottomMenuPanel bottomMenu;
    /** 가운데 화면 */
    private final ClickerPanel clickerPanel;
    /** 상점 팝업 */
    private final ShopPopupPanel shopPopup;
    /** 미니게임 팝업 */
    private final MinigamePopupPanel minigamePopup;
    /** 터치 처리 */
    private final ClickerService clickerService;
    /** 상점 구매 처리 */
    private final ItemPurchaseService purchase;
    /** 아이템 효과 타이머 */
    private final Timer effectTimer;
    /** 레벨업 컨트롤러 (GameController가 연결, 없으면 버튼이 동작하지 않음) */
    private LevelUpController levelUp;
    /** 현재 장소 */
    private Location location = Location.LIBRARY;
    /** 마지막 tick 시각 */
    private long lastTick;
    /** 게임이 시작됐는지 (시작 화면에서는 터치를 막는다) */
    private boolean started = false;
    /** 미니게임 컨트롤러 (GameController가 연결) */
    private MinigameController minigame;
    /**
     * 컨트롤러를 만든다.
     *
     * @param ctx 공유 객체 보관함
     */
    public ClickerController(GameContext ctx) {
        this.ctx = ctx;
        this.statusBar = new StatusBarPanel();
        this.bottomMenu = new BottomMenuPanel();
        this.clickerPanel = new ClickerPanel();
        this.shopPopup = new ShopPopupPanel();
        this.minigamePopup = new MinigamePopupPanel();
        this.clickerService = new ClickerService(ctx.getState().getPlayer(), ctx.getEffects());
        this.purchase = new ItemPurchaseService(ctx.getState().getPlayer(), ctx.getEffects());
        this.effectTimer = new Timer(TICK_MILLIS, e -> tick());
    }

    /** 상단/하단 바를 프레임에 붙이고 모든 버튼·입력·리스너를 연결한다. 시작 화면 동안은 바를 숨긴다. */
    public void install() {
        ctx.getState().addListener(statusBar);
        ctx.getState().addListener(shopPopup);
        ctx.getFrame().setTopPanel(statusBar);
        ctx.getFrame().setBottomPanel(bottomMenu);
        statusBar.setVisible(false);
        bottomMenu.setVisible(false);

        ClickerStagePanel stage = clickerPanel.getStage();

        // 터치: 마우스는 클릭 위치에, 스페이스바는 캐릭터 머리 위에 글자를 띄운다.
        stage.setOnClick(this::handleClick);
        clickerPanel.setOnSpace(() -> handleClick(null));

        // 하단 버튼
        bottomMenu.setOnMinigame(this::openMinigamePopup);
        bottomMenu.setOnLocation(this::toggleLocation);
        bottomMenu.setOnShop(() -> clickerPanel.openPopup(shopPopup));
        bottomMenu.setOnMinigame(() -> clickerPanel.openPopup(minigamePopup));
        shopPopup.setOnClose(clickerPanel::closePopup);
        minigamePopup.setOnClose(clickerPanel::closePopup);
        minigamePopup.setOnPlay(type -> {
            clickerPanel.closePopup();
            if (minigame != null) {
                minigame.startGame(type);
            }
        });
        bottomMenu.setOnPromote(() -> ctx.showScreen(Screen.BOSS_ATTACK));

        // 상점 구매 (C의 ShopController가 오면 handleBuy 내부만 교체)
        shopPopup.setMaxBossBuffCount(ItemPurchaseService.MAX_BOSS_BUFF_COUNT);
        shopPopup.setOnBuy(this::handleBuy);

        // 레벨업 박스
        stage.setOnLevelUp(this::handleLevelUp);

        // 스탯·학년·효과가 바뀌면 가운데 화면도 갱신
        ctx.getState().addListener(new GameStateListener() {
            @Override
            public void onStatsChanged(Player player) {
                refreshLevelBox();
            }

            @Override
            public void onGradeChanged(int grade) {
                refreshLevelBox();
            }

            @Override
            public void onEffectsChanged(ItemEffectManager effects) {
                stage.showEffects(effects);
            }
        });

        statusBar.showAll(ctx.getState());
        shopPopup.refresh(ctx.getState().getPlayer());
        syncShopCounts();

        // 스페이스바가 버튼을 누르지 않도록 모든 버튼의 키보드 포커스를 끈다.
        disableFocus(statusBar);
        disableFocus(bottomMenu);
        disableFocus(stage);
        disableFocus(shopPopup);
        disableFocus(minigamePopup);
        // 시작 화면에서는 게임 요소를 숨긴다.
        stage.setGameUiVisible(false);
    }

    /**
     * 레벨업 컨트롤러를 연결한다. (GameController가 호출)
     *
     * @param levelUp 레벨업 컨트롤러
     */
    public void setLevelUpController(LevelUpController levelUp) {
        this.levelUp = levelUp;
        refreshLevelBox();
    }
    public void setMinigameController(MinigameController m) {
        this.minigame = m;
        m.setOnBackToSelect(this::openMinigamePopup);
    }
    /**
     * 시작 화면을 띄운다.
     *
     * @param onNewGame 새 게임 동작
     * @param onLoad 불러오기 동작
     * @param onExit 종료 동작
     * @param canLoad 저장 데이터가 있으면 true
     */
    public void showTitle(Runnable onNewGame, Runnable onLoad, Runnable onExit, boolean canLoad) {
        TitlePanel title = new TitlePanel(onNewGame, onLoad, onExit);
        title.setLoadEnabled(canLoad);
        clickerPanel.openPopup(title, false);
    }
    /** 미니게임 선택 팝업을 연다. (미니게임에서 돌아올 때도 사용) */
    private void openMinigamePopup() {
        clickerPanel.openPopup(minigamePopup);
    }
    /** 시작 화면을 닫고 바를 보여 주며, 화면을 현재 상태로 채우고 효과 타이머를 켠다. */
    public void startGame() {
        started = true;
        clickerPanel.closePopup();
        clickerPanel.getStage().setGameUiVisible(true);
        statusBar.setVisible(true);
        bottomMenu.setVisible(true);

        location = Location.LIBRARY;
        statusBar.showLocation(location);
        clickerPanel.getStage().showLocation(location);
        statusBar.showAll(ctx.getState());
        shopPopup.refresh(ctx.getState().getPlayer());
        purchase.resetCounts();
        syncShopCounts();
        refreshLevelBox();
        clickerPanel.getStage().showEffects(ctx.getEffects());

        lastTick = System.currentTimeMillis();
        effectTimer.start();
        ctx.getFrame().revalidate();
        ctx.getFrame().repaint();
    }

    /**
     * 터치 1회를 처리하고 결과를 화면에 띄운다.
     *
     * @param at 글자를 띄울 위치. null이면 캐릭터 머리 위
     */
    private void handleClick(Point at) {
        if (!started || clickerPanel.isPopupOpen()) {
            return;
        }
        ClickResult r = clickerService.click(location);
        ctx.handleEvents(r.getEvents());

        ClickerStagePanel stage = clickerPanel.getStage();
        stage.bounceCharacter();
        Point pos = (at != null) ? at : stage.getCharacterTop();
        if (location == Location.LIBRARY) {
            stage.spawnFloatingText("+" + r.getIntelGained() + " 지능", UiTheme.FLOAT_INTEL, pos);
        } else {
            stage.spawnFloatingText("+" + (r.getMoneyGained() - r.getScholarshipBonus()) + "원",
                    UiTheme.FLOAT_MONEY, pos);
        }
        if (r.isScholarshipHit()) {
            Point above = new Point(pos.x, pos.y - 34);
            stage.spawnFloatingText("장학금 +" + r.getScholarshipBonus() + "원!", UiTheme.GOLD, above);
        }
    }

    /**
     * 상점 구매 버튼을 처리하고 결과를 가운데 안내 글자로 띄운다.
     *
     * @param item 구매할 아이템
     */
    private void handleBuy(ItemType item) {
        if (!started) {
            return;
        }
        ItemPurchaseService.Result r = purchase.buy(item, location);
        String name = ShopPopupPanel.nameOf(item);
        switch (r) {
            case PURCHASED:
                if (ItemPurchaseService.isSinglePurchase(item)) {
                    clickerPanel.showToast(name + " 구매 완료!");
                } else if (item.getCategory() == ItemCategory.BOSS_BUFF) {
                    clickerPanel.showToast(name + " 보유 " + purchase.getBossBuffCount(item)
                            + " / " + ItemPurchaseService.MAX_BOSS_BUFF_COUNT);
                } else {
                    clickerPanel.showToast(name + " 구매 완료! "
                            + (GameConfig.TIMED_ITEM_MILLIS / 60_000L) + "분간 효과");
                }
                break;
            case REFRESHED:
                clickerPanel.showToast(name + " 효과 시간이 갱신됐어요");
                break;
            case NOT_ENOUGH_MONEY:
                clickerPanel.showToast(String.format("용돈이 부족합니다 (%,d원 필요)", GameConfig.getPrice(item)));
                break;
            case WRONG_LOCATION:
                clickerPanel.showToast(locationName(purchase.getRequiredLocation(item)) + "에서 구매하십시오");
                break;
            case ALREADY_OWNED:
                clickerPanel.showToast("이미 구매한 아이템입니다");
                break;
            case MAX_COUNT:
                clickerPanel.showToast("최대 " + ItemPurchaseService.MAX_BOSS_BUFF_COUNT + "개까지 보유할 수 있습니다");
                break;
            default:
                break;
        }
        syncShopCounts();
    }

    /** 보스 버프 보유 개수를 상점 팝업에 알리고 줄 표시를 갱신한다. */
    private void syncShopCounts() {
        for (ItemType t : ItemType.values()) {
            if (t.getCategory() == ItemCategory.BOSS_BUFF) {
                shopPopup.setBossBuffCount(t, purchase.getBossBuffCount(t));
            }
        }
        shopPopup.updateItems(ctx.getEffects());
    }

    /** 도서관과 편의점을 번갈아 바꾼다. */
    private void toggleLocation() {
        if (!started) {
            return;
        }
        location = (location == Location.LIBRARY) ? Location.CONVENIENCE_STORE : Location.LIBRARY;
        statusBar.showLocation(location);
        clickerPanel.getStage().showLocation(location);
    }

    /** 레벨업 버튼을 처리하고 결과를 화면에 띄운다. */
    private void handleLevelUp() {
        if (levelUp == null || !started) {
            return;
        }
        ClickerStagePanel stage = clickerPanel.getStage();
        Point pos = stage.getLevelBoxTop();
        LevelUpService.Result r = levelUp.levelUp();
        switch (r) {
            case SUCCESS:
                stage.spawnFloatingText("지능 Lv." + ctx.getState().getPlayer().getIntelLevel() + "!",
                        UiTheme.GOLD, pos);
                break;
            case NOT_ENOUGH_POINTS:
                stage.spawnFloatingText("지능 PT 부족", UiTheme.FLOAT_WARN, pos);
                break;
            case MAX_LEVEL:
                stage.spawnFloatingText("이번 학년 최대 레벨", UiTheme.FLOAT_WARN, pos);
                break;
            default:
                break;
        }
        refreshLevelBox();
    }

    /** 레벨 박스(현재 레벨, 요구 PT, 버튼 상태, 화살표 색)를 다시 그린다. */
    private void refreshLevelBox() {
        Player p = ctx.getState().getPlayer();
        int level = p.getIntelLevel();
        if (levelUp == null) {
            clickerPanel.getStage().showLevel(level, 0, true, false);
            return;
        }
        LevelUpService s = levelUp.getService();
        boolean canLevelUp = (s.check() == LevelUpService.Result.SUCCESS);
        clickerPanel.getStage().showLevel(level, s.getRequiredPoints(level), s.isMaxLevel(), canLevelUp);
    }


    /** 지난 tick 이후 흐른 시간만큼 아이템 효과 시간을 깎는다. */
    private void tick() {
        long now = System.currentTimeMillis();
        long delta = now - lastTick;
        lastTick = now;
        ctx.getEffects().tick(delta);
    }

    /**
     * 장소 표시 이름.
     *
     * @param l 장소
     * @return 한국어 이름
     */
    private static String locationName(Location l) {
        return (l == Location.LIBRARY) ? "도서관" : "편의점";
    }

    /**
     * 컨테이너 안의 모든 버튼이 키보드 포커스를 받지 않게 한다.
     * 포커스가 있으면 스페이스바가 터치 대신 그 버튼을 눌러 버린다.
     *
     * @param c 대상 컨테이너
     */
    private static void disableFocus(Container c) {
        for (Component child : c.getComponents()) {
            if (child instanceof AbstractButton) {
                child.setFocusable(false);
            }
            if (child instanceof Container) {
                disableFocus((Container) child);
            }
        }
    }

    /** @return 클리커 가운데 화면 패널 */
    public JPanel getPanel() { return clickerPanel; }

    /** @return 상단 상태 바 (SaveController가 저장 버튼 연결에 사용) */
    public StatusBarPanel getStatusBar() { return statusBar; }

    /** @return 하단 메뉴 바 */
    public BottomMenuPanel getBottomMenu() { return bottomMenu; }

    /** @return 상점 팝업 */
    public ShopPopupPanel getShopPopup() { return shopPopup; }

    /** @return 미니게임 팝업 (C의 MinigameController가 플레이 동작 연결에 사용) */
    public MinigamePopupPanel getMinigamePopup() { return minigamePopup; }
}
