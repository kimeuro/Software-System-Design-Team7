// ===== cnu_game/view/clicker/TitlePanel.java =====
package cnu_game.view.clicker;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.MouseAdapter;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.SwingConstants;

/**
 * 게임 시작 화면. 새 게임, 불러오기, 종료 버튼이 있다. (UC1)
 * 버튼 동작은 Runnable로 받고, 이 클래스는 저장 로직을 모른다.
 */
public class TitlePanel extends RoundedPanel {

    /** 새 게임 버튼 */
    private final RoundedButton newGameButton;
    /** 불러오기 버튼 */
    private final RoundedButton loadButton;
    /** 종료 버튼 */
    private final RoundedButton exitButton;

    /**
     * 시작 화면을 만든다.
     *
     * @param onNewGame 새 게임 버튼 동작
     * @param onLoad 불러오기 버튼 동작
     * @param onExit 종료 버튼 동작
     */
    public TitlePanel(Runnable onNewGame, Runnable onLoad, Runnable onExit) {
        super(UiTheme.BAR_BG, UiTheme.GOLD, 32);
        setLayout(new GridBagLayout());
        setBorder(BorderFactory.createEmptyBorder(36, 60, 40, 60));
        addMouseListener(new MouseAdapter() { }); // 클릭이 가림막으로 내려가지 않게

        JLabel title = new JLabel("전대생키우기", SwingConstants.CENTER);
        title.setFont(UiTheme.font(Font.BOLD, 48));
        title.setForeground(UiTheme.TEXT);

        newGameButton = createButton("새 게임", onNewGame);
        loadButton = createButton("불러오기", onLoad);
        exitButton = createButton("종료", onExit);

        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0;
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.weightx = 1.0;

        gc.gridy = 0;
        gc.insets = new Insets(0, 0, 4, 0);
        add(title, gc);
        gc.gridy = 1;
        gc.insets = new Insets(0, 0, 32, 0);
        gc.gridy = 2;
        gc.insets = new Insets(0, 0, 14, 0);
        add(newGameButton, gc);
        gc.gridy = 3;
        add(loadButton, gc);
        gc.gridy = 4;
        gc.insets = new Insets(0, 0, 0, 0);
        add(exitButton, gc);
    }

    /**
     * 불러오기 버튼을 켜거나 끈다. 저장 데이터가 없으면 끈다.
     *
     * @param enabled 켜면 true
     */
    public void setLoadEnabled(boolean enabled) {
        loadButton.setEnabled(enabled);
        loadButton.setForeground(enabled ? UiTheme.TEXT : UiTheme.mix(UiTheme.TEXT, Color.GRAY, 0.6f));
    }

    /**
     * 시작 화면용 큰 버튼을 만든다.
     *
     * @param text 글자
     * @param action 동작
     * @return 버튼
     */
    private RoundedButton createButton(String text, Runnable action) {
        RoundedButton b = new RoundedButton(text, UiTheme.BOX_BG, UiTheme.BOX_BORDER, 22);
        b.setFont(UiTheme.font(Font.BOLD, 24));
        b.setPreferredSize(new Dimension(300, 58));
        if (action != null) {
            b.addActionListener(e -> action.run());
        }
        return b;
    }
}
