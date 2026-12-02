package cnu_game.view.boss;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Shape;
import java.awt.geom.Line2D;
import java.awt.geom.RoundRectangle2D;

/**
 * 보스전 화면들이 같이 쓰는 색상과 그리기 도구.
 */
public final class BossUi {

    /** 화면 글꼴 이름. */
    public static final String FONT = "맑은 고딕";
    /** 진한 초록(바 배경, 하단 영역). */
    public static final Color DARK = new Color(0x0E5A3C);
    /** 더 진한 초록(테두리). */
    public static final Color DARK_LINE = new Color(0x0A3F2A);
    /** 크림색(상자, 글자). */
    public static final Color CREAM = new Color(0xF3EBD6);
    /** 버튼 기본색. */
    public static final Color BTN = new Color(0x2E7D55);
    /** 초록 체력바. */
    public static final Color BAR_GREEN = new Color(0x1FAA62);
    /** 빨강 체력바. */
    public static final Color BAR_RED = new Color(0xE05A47);

    /** 인스턴스화를 막는 생성자. */
    private BossUi() {
    }

    /**
     * 둥근 체력바를 그린다.
     *
     * @param g2    그래픽
     * @param x     왼쪽
     * @param y     위
     * @param w     너비
     * @param h     높이
     * @param ratio 채움 비율(0~1)
     * @param fill  채움 색
     * @param track 바탕 색
     * @param text  바 안에 쓸 글자(없으면 null)
     */
    public static void drawBar(Graphics2D g2, int x, int y, int w, int h, double ratio,
                               Color fill, Color track, String text) {
        double r = Math.max(0.0, Math.min(1.0, ratio));
        Shape shape = new RoundRectangle2D.Double(x, y, w, h, h, h);
        g2.setColor(track);
        g2.fill(shape);
        Shape old = g2.getClip();
        g2.clip(shape);
        g2.setColor(fill);
        g2.fillRect(x, y, (int) Math.round(w * r), h);
        g2.setClip(old);
        g2.setColor(Color.WHITE);
        g2.setStroke(new BasicStroke(2f));
        g2.draw(shape);
        if (text != null) {
            g2.setFont(new Font(FONT, Font.BOLD, Math.max(10, (int) (h * 0.72))));
            drawCentered(g2, text, x + w / 2, y + h / 2);
        }
    }

    /**
     * 글자를 가운데 정렬로 그린다.
     *
     * @param g2   그래픽(글꼴과 색은 미리 지정)
     * @param text 글자
     * @param cx   가운데 x
     * @param cy   가운데 y
     */
    public static void drawCentered(Graphics2D g2, String text, int cx, int cy) {
        FontMetrics fm = g2.getFontMetrics();
        int tx = cx - fm.stringWidth(text) / 2;
        int ty = cy - fm.getHeight() / 2 + fm.getAscent();
        g2.drawString(text, tx, ty);
    }

    /**
     * 외곽선이 있는 팔다리(굵은 선)를 그린다.
     *
     * @param g2    그래픽
     * @param x1    시작 x
     * @param y1    시작 y
     * @param x2    끝 x
     * @param y2    끝 y
     * @param width 굵기
     * @param fill  안쪽 색
     * @param line  외곽선 색
     */
    public static void limb(Graphics2D g2, double x1, double y1, double x2, double y2,
                            double width, Color fill, Color line) {
        Line2D l = new Line2D.Double(x1, y1, x2, y2);
        g2.setStroke(new BasicStroke((float) width, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.setColor(line);
        g2.draw(l);
        g2.setStroke(new BasicStroke((float) (width * 0.7), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.setColor(fill);
        g2.draw(l);
    }
}
