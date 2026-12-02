package cnu_game.view.clicker;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JButton;

/**
 * 모서리가 둥글고 마우스를 올리면 색이 바뀌는 버튼.
 */
public class RoundedButton extends JButton {

    /** 기본 배경색 */
    private final Color base;
    /** 테두리색 */
    private final Color border;
    /** 모서리 둥글기 */
    private final int arc;

    /**
     * 둥근 버튼을 만든다.
     *
     * @param text 버튼 글자 (HTML 가능)
     * @param base 기본 배경색
     * @param border 테두리색
     * @param arc 모서리 둥글기
     */
    public RoundedButton(String text, Color base, Color border, int arc) {
        super(text);
        this.base = base;
        this.border = border;
        this.arc = arc;
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setForeground(UiTheme.TEXT);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        Color c = base;
        if (getModel().isPressed()) {
            c = UiTheme.mix(base, Color.BLACK, 0.2f);
        } else if (getModel().isRollover()) {
            c = UiTheme.mix(base, Color.WHITE, 0.12f);
        }
        g2.setColor(c);
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arc, arc);
        g2.setColor(border);
        g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, arc, arc);
        g2.dispose();
        super.paintComponent(g);
    }
}
