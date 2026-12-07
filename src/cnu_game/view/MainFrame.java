// ===== cnu_game/view/MainFrame.java =====
package cnu_game.view;

import cnu_game.common.Screen;

import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLayer;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.util.EnumMap;
import java.util.Map;

/**
 * 게임 창 하나. 화면(패널)들을 겹쳐 두고 하나씩 보여 준다.
 * <p>모든 내용은 16:9 기준 크기({@link ScaleLayerUI#DESIGN_WIDTH} x {@link ScaleLayerUI#DESIGN_HEIGHT}) 안에 배치되고,
 * 창 크기에 맞춰 통째로 확대/축소된다. 비율이 다른 화면에서는 검은 띠(레터박스)가 생긴다.</p>
 *
 * <pre>
 * frame.register(Screen.SHOP, shopPanel);
 * frame.show(Screen.SHOP);
 * </pre>
 */
public class MainFrame extends JFrame {
    /** 화면 전환용 레이아웃 */
    private final CardLayout cardLayout = new CardLayout();
    /** 화면(패널)들이 겹쳐 올라가는 중앙 패널 */
    private final JPanel cardPanel = new JPanel(cardLayout);
    /** 등록된 화면 목록 */
    private final Map<Screen, JPanel> screens = new EnumMap<>(Screen.class);
    /** 위(상태바), 가운데(화면), 아래(메뉴)가 붙는 기준 크기 패널 */
    private final JPanel body = new JPanel(new BorderLayout());
    /** 상단 바 (클리커 화면에서만 보인다) */
    private JPanel topPanel;
    /** 하단 바 (클리커 화면에서만 보인다) */
    private JPanel bottomPanel;
    /** 지금 보이는 화면이 클리커인지 */
    private boolean onClicker = true;
    /** 클리커를 떠나기 전 상단 바 표시 여부 */
    private boolean topWasVisible;
    /** 클리커를 떠나기 전 하단 바 표시 여부 */
    private boolean bottomWasVisible;

    /** 게임 창을 만든다. 종료는 저장 확인(Use Case 8)에서 처리하므로 닫기 버튼은 아무 동작도 하지 않는다. */
    public MainFrame() {
        super("전대생키우기");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);

        body.add(cardPanel, BorderLayout.CENTER);
        JLayer<JComponent> viewport = new JLayer<JComponent>(body, new ScaleLayerUI());

        getContentPane().setBackground(Color.BLACK);
        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(viewport, BorderLayout.CENTER);

        pack();
        setMinimumSize(new Dimension(640, 400));
        setLocationRelativeTo(null);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
    }

    /**
     * 화면을 등록한다.
     *
     * @param screen 화면 종류
     * @param panel  해당 화면의 패널
     */
    public void register(Screen screen, JPanel panel) {
        screens.put(screen, panel);
        cardPanel.add(panel, screen.name());
    }

    /**
     * 화면을 전환한다.
     *
     * @param screen 보여 줄 화면 (미리 register 되어 있어야 한다)
     */
    public void show(Screen screen) {
        boolean toClicker = (screen == Screen.CLICKER);
        if (onClicker && !toClicker) {
            // 클리커를 떠날 때: 지금 상태를 기억하고 바를 숨긴다
            topWasVisible = topPanel != null && topPanel.isVisible();
            bottomWasVisible = bottomPanel != null && bottomPanel.isVisible();
            if (topPanel != null) topPanel.setVisible(false);
            if (bottomPanel != null) bottomPanel.setVisible(false);
        } else if (!onClicker && toClicker) {
            // 클리커로 돌아올 때: 기억해 둔 상태로 되돌린다
            if (topPanel != null) topPanel.setVisible(topWasVisible);
            if (bottomPanel != null) bottomPanel.setVisible(bottomWasVisible);
        }
        onClicker = toClicker;
        cardLayout.show(cardPanel, screen.name());
        revalidate();
        repaint();
    }


    /**
     * 상단 스탯 표시창을 설정한다. (UC1 담당 A)
     *
     * @param panel 상단 패널
     */
    public void setTopPanel(JPanel panel) {
        this.topPanel = panel;
        body.add(panel, BorderLayout.NORTH);
    }

    /**
     * 하단 메뉴 버튼 패널을 설정한다. (UC1 담당 A)
     *
     * @param panel 하단 패널
     */
    public void setBottomPanel(JPanel panel) {
        this.bottomPanel = panel;
        body.add(panel, BorderLayout.SOUTH);
    }
}