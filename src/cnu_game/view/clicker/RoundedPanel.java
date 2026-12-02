// ===== cnu_game/view/clicker/RoundedPanel.java =====
package cnu_game.view.clicker;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JPanel;

/**
 * 모서리가 둥근 배경과 테두리를 가진 패널.
 */
public class RoundedPanel extends JPanel {

    /** 배경색 */
    private final Color fill;
    /** 테두리색 */
    private final Color border;
    /** 모서리 둥글기 */
    private final int arc;

    /**
     * 둥근 패널을 만든다.
     *
     * @param fill 배경색
     * @param border 테두리색
     * @param arc 모서리 둥글기
     */
    public RoundedPanel(Color fill, Color border, int arc) {
        this.fill = fill;
        this.border = border;
        this.arc = arc;
        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(fill);
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arc, arc);
        g2.setColor(border);
        g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, arc, arc);
        g2.dispose();
        super.paintComponent(g);
    }
}
