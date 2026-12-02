// ===== cnu_game/view/clicker/CloseXButton.java =====
package cnu_game.view.clicker;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JButton;

/**
 * 팝업 오른쪽 위의 닫기(X) 버튼. 글꼴 없이 선 두 개로 X를 그린다.
 * 마우스를 올리면 배경이 은은하게 밝아진다.
 */
public class CloseXButton extends JButton {

    /** 버튼 가로 크기(px) */
    private static final int WIDTH = 44;
    /** 버튼 세로 크기(px) */
    private static final int HEIGHT = 40;
    /** X 한쪽 길이(px) */
    private static final int ARM = 8;
    /** X 선 굵기 */
    private static final float THICKNESS = 3.4f;

    /** 닫기 버튼을 만든다. */
    public CloseXButton() {
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setFocusable(false);
        setOpaque(false);
        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        setMinimumSize(new Dimension(WIDTH, HEIGHT));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            if (getModel().isPressed()) {
                g2.setColor(new Color(255, 255, 255, 70));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
            } else if (getModel().isRollover()) {
                g2.setColor(new Color(255, 255, 255, 38));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
            }
            int cx = getWidth() / 2;
            int cy = getHeight() / 2;
            g2.setColor(UiTheme.TEXT);
            g2.setStroke(new BasicStroke(THICKNESS, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawLine(cx - ARM, cy - ARM, cx + ARM, cy + ARM);
            g2.drawLine(cx + ARM, cy - ARM, cx - ARM, cy + ARM);
        } finally {
            g2.dispose();
        }
    }
}
