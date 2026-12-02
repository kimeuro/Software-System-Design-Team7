// ===== cnu_game/view/BottomMenuPanel.java =====
package cnu_game.view;

import cnu_game.view.clicker.RoundedButton;
import cnu_game.view.clicker.UiIcon;
import cnu_game.view.clicker.UiTheme;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JPanel;

/**
 * 화면 아래쪽 메뉴 바. 장소 변경, 상점, 미니게임, 학년 진급 버튼이 아이콘과 함께 있다.
 * 버튼 동작은 Runnable로 받는다.
 */
public class BottomMenuPanel extends JPanel {

    /** 버튼 높이 */
    private static final int BUTTON_HEIGHT = 72;
    /** 아이콘 크기 */
    private static final int ICON_SIZE = 40;

    /** 장소 변경 버튼 */
    private final RoundedButton locationButton;
    /** 상점 버튼 */
    private final RoundedButton shopButton;
    /** 미니게임 버튼 */
    private final RoundedButton minigameButton;
    /** 학년 진급 버튼 */
    private final RoundedButton promoteButton;
    /** 장소 변경 동작 */
    private Runnable onLocation;
    /** 상점 동작 */
    private Runnable onShop;
    /** 미니게임 동작 */
    private Runnable onMinigame;
    /** 학년 진급 동작 */
    private Runnable onPromote;

    /** 메뉴 바를 만든다. */
    public BottomMenuPanel() {
        setBackground(UiTheme.BAR_BG);
        setLayout(new GridLayout(1, 4, 14, 0));
        setBorder(BorderFactory.createEmptyBorder(12, 14, 14, 14));

        locationButton = createButton("장소 변경", UiIcon.Kind.SWAP, UiTheme.BOX_BORDER, UiTheme.TEXT);
        shopButton = createButton("상점", UiIcon.Kind.CART, UiTheme.BOX_BORDER, UiTheme.TEXT);
        minigameButton = createButton("미니게임", UiIcon.Kind.GAMEPAD, UiTheme.BOX_BORDER, UiTheme.TEXT);
        promoteButton = createButton("학년 진급", UiIcon.Kind.GRAD_CAP, UiTheme.GOLD, UiTheme.GOLD);

        locationButton.addActionListener(e -> fire(onLocation));
        shopButton.addActionListener(e -> fire(onShop));
        minigameButton.addActionListener(e -> fire(onMinigame));
        promoteButton.addActionListener(e -> fire(onPromote));

        add(locationButton);
        add(shopButton);
        add(minigameButton);
        add(promoteButton);
    }

    /**
     * 장소 변경 버튼 동작을 정한다.
     *
     * @param action 실행할 동작
     */
    public void setOnLocation(Runnable action) {
        this.onLocation = action;
    }

    /**
     * 상점 버튼 동작을 정한다.
     *
     * @param action 실행할 동작
     */
    public void setOnShop(Runnable action) {
        this.onShop = action;
    }

    /**
     * 미니게임 버튼 동작을 정한다.
     *
     * @param action 실행할 동작
     */
    public void setOnMinigame(Runnable action) {
        this.onMinigame = action;
    }

    /**
     * 학년 진급 버튼 동작을 정한다.
     *
     * @param action 실행할 동작
     */
    public void setOnPromote(Runnable action) {
        this.onPromote = action;
    }

    /**
     * 아이콘이 붙은 메뉴 버튼을 만든다.
     *
     * @param text 글자
     * @param kind 아이콘 종류
     * @param border 테두리 색
     * @param color 글자·아이콘 색
     * @return 버튼
     */
    private static RoundedButton createButton(String text, UiIcon.Kind kind, Color border, Color color) {
        RoundedButton button = new RoundedButton("", UiTheme.BOX_BG, border, 22);
        UiIcon.attachFace(button, text, new UiIcon(kind, ICON_SIZE, color, UiTheme.BOX_BG),
                UiTheme.font(Font.BOLD, 26), color, false);
        button.setPreferredSize(new Dimension(200, BUTTON_HEIGHT));
        button.setFocusable(false);
        return button;
    }

    /**
     * 동작이 정해져 있으면 실행한다.
     *
     * @param action 실행할 동작 (null 가능)
     */
    private static void fire(Runnable action) {
        if (action != null) {
            action.run();
        }
    }
}
