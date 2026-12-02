// ===== cnu_game/view/clicker/PopupOverlay.java =====
package cnu_game.view.clicker;

import java.awt.Graphics;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.AbstractAction;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.KeyStroke;

/**
 * 화면 위에 깔리는 반투명 가림막. 팝업 하나를 가운데에 띄운다.
 * 기본은 가림막(팝업 바깥)을 클릭하거나 ESC를 누르면 닫힌다.
 * 시작 화면처럼 닫히면 안 되는 팝업은 dismissable을 false로 연다.
 */
public class PopupOverlay extends JPanel {

    /** 현재 떠 있는 팝업 (없으면 null) */
    private JComponent current;
    /** 바깥 클릭·ESC로 닫을 수 있는지 */
    private boolean dismissable = true;

    /** 가림막을 만든다. 처음에는 숨겨져 있다. */
    public PopupOverlay() {
        setOpaque(false);
        setLayout(new GridBagLayout());
        setVisible(false);

        // 가림막 자체를 누르면 닫는다. 팝업 안쪽 클릭은 PopupPanel이 막아 준다.
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (dismissable) {
                    close();
                }
            }
        });

        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("ESCAPE"), "closePopup");
        getActionMap().put("closePopup", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (dismissable) {
                    close();
                }
            }
        });
    }

    /**
     * 팝업을 가운데에 띄운다. (바깥 클릭·ESC로 닫기 가능)
     *
     * @param popup 띄울 팝업
     */
    public void open(JComponent popup) {
        open(popup, true);
    }

    /**
     * 팝업을 가운데에 띄운다. 이미 떠 있는 팝업은 교체된다.
     *
     * @param popup 띄울 팝업
     * @param dismissable false면 X 버튼 등 명시적 동작으로만 닫힌다
     */
    public void open(JComponent popup, boolean dismissable) {
        this.dismissable = dismissable;
        removeAll();
        current = popup;
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(12, 12, 12, 12);
        add(popup, gc);
        setVisible(true);
        revalidate();
        repaint();
    }

    /** 팝업을 닫고 가림막을 숨긴다. */
    public void close() {
        removeAll();
        current = null;
        setVisible(false);
        revalidate();
        repaint();
    }

    /**
     * 팝업이 떠 있는지 확인한다.
     *
     * @return 떠 있으면 true
     */
    public boolean isPopupOpen() {
        return current != null;
    }

    @Override
    protected void paintComponent(Graphics g) {
        g.setColor(UiTheme.DIM);
        g.fillRect(0, 0, getWidth(), getHeight());
    }
}
