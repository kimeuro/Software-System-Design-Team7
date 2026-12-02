package cnu_game.view.clicker;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import javax.swing.JComponent;

/**
 * 체력, 스트레스처럼 비율을 보여 주는 둥근 게이지.
 */
public class GaugeBar extends JComponent {

    /** 채워진 부분 색 */
    private final Color fill;
    /** 빈 부분 색 */
    private final Color track;
    /** 채움 비율 (0.0~1.0) */
    private double ratio;

    /**
     * 게이지를 만든다.
     *
     * @param fill 채워진 부분 색
     * @param track 빈 부분 색
     */
    public GaugeBar(Color fill, Color track) {
        this.fill = fill;
        this.track = track;
        setOpaque(false);
    }

    /**
     * 값을 설정한다.
     *
     * @param value 현재 값
     * @param max 최댓값 (0 이하면 빈 게이지)
     */
    public void setValue(int value, int max) {
        ratio = (max <= 0) ? 0 : Math.max(0.0, Math.min(1.0, (double) value / max));
        repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(100, 14);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight();
        g2.setClip(new RoundRectangle2D.Float(0, 0, w, h, h, h));
        g2.setColor(track);
        g2.fillRect(0, 0, w, h);
        g2.setColor(fill);
        g2.fillRect(0, 0, (int) Math.round(w * ratio), h);
        g2.dispose();
    }
}
