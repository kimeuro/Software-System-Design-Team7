// ===== cnu_game/view/clicker/UiIcon.java =====
package cnu_game.view.clicker;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import javax.swing.AbstractButton;
import javax.swing.Icon;
import javax.swing.JLabel;
import javax.swing.SwingConstants;

/**
 * 상·하단 바와 레벨 박스에 쓰는 아이콘. 이미지 없이 도형으로 그린다.
 * 48x48 좌표계로 그리고 지정한 크기에 맞춰 늘린다.
 */
public class UiIcon implements Icon {

    /** 아이콘 종류 */
    public enum Kind {
        /** 도서관 (펼친 책) */
        LIBRARY,
        /** 편의점 (차양 달린 가게) */
        STORE,
        /** 저장 (플로피 디스크) */
        SAVE,
        /** 장소 변경 (순환 화살표) */
        SWAP,
        /** 상점 (장바구니) */
        CART,
        /** 미니게임 (게임 패드) */
        GAMEPAD,
        /** 학년 진급 (학사모) */
        GRAD_CAP,
        /** 레벨업 (위쪽 화살표) */
        ARROW_UP
    }

    /** 그릴 때 쓰는 좌표계 한 변 길이 */
    private static final double GRID = 48.0;
    /** 편의점 차양 빨간색 */
    private static final Color AWNING_RED = new Color(0xE2574F);
    /** 편의점 유리색 */
    private static final Color GLASS = new Color(0x8CC4EE);

    /** 아이콘 종류 */
    private final Kind kind;
    /** 한 변 길이(px) */
    private final int size;
    /** 주 색 (채우는 색) */
    private final Color color;
    /** 보조 색 (외곽선, 또는 파낸 부분에 칠할 배경색) */
    private final Color detail;

    /**
     * 아이콘을 만든다.
     *
     * @param kind 종류
     * @param size 한 변 길이(px)
     * @param color 주 색
     * @param detail 보조 색. 단색 아이콘은 아이콘이 놓일 배경색을 넣는다
     */
    public UiIcon(Kind kind, int size, Color color, Color detail) {
        this.kind = kind;
        this.size = size;
        this.color = color;
        this.detail = detail;
    }

    /**
     * 버튼 안에 "아이콘 + 글자" 라벨을 넣는다. 버튼 자체 글자는 지운다.
     *
     * @param button 대상 버튼
     * @param text 글자
     * @param icon 아이콘
     * @param font 글꼴
     * @param textColor 글자색
     * @param vertical true면 아이콘 아래에 글자, false면 아이콘 오른쪽에 글자
     * @return 넣은 라벨
     */
    public static JLabel attachFace(AbstractButton button, String text, Icon icon,
                                    Font font, Color textColor, boolean vertical) {
        JLabel face = new JLabel(text, icon, SwingConstants.CENTER);
        face.setFont(font);
        face.setForeground(textColor);
        if (vertical) {
            face.setVerticalTextPosition(SwingConstants.BOTTOM);
            face.setHorizontalTextPosition(SwingConstants.CENTER);
            face.setIconTextGap(2);
        } else {
            face.setIconTextGap(16);
        }
        button.setText("");
        button.setLayout(new BorderLayout());
        button.add(face, BorderLayout.CENTER);
        return face;
    }

    @Override
    public int getIconWidth() {
        return size;
    }

    @Override
    public int getIconHeight() {
        return size;
    }

    @Override
    public void paintIcon(Component c, Graphics g, int x, int y) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g2.translate(x, y);
        g2.scale(size / GRID, size / GRID);
        switch (kind) {
            case LIBRARY: drawLibrary(g2); break;
            case STORE: drawStore(g2); break;
            case SAVE: drawSave(g2); break;
            case SWAP: drawSwap(g2); break;
            case CART: drawCart(g2); break;
            case GAMEPAD: drawGamepad(g2); break;
            case GRAD_CAP: drawGradCap(g2); break;
            case ARROW_UP: drawArrowUp(g2); break;
            default: break;
        }
        g2.dispose();
    }

    /**
     * 끝과 모서리가 둥근 선 굵기를 만든다.
     *
     * @param width 굵기
     * @return 선 모양
     */
    private static BasicStroke stroke(float width) {
        return new BasicStroke(width, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND);
    }

    /**
     * 펼친 책을 그린다.
     *
     * @param g2 그래픽
     */
    private void drawLibrary(Graphics2D g2) {
        int[] leftX = {5, 24, 24, 5};
        int[] rightX = {43, 24, 24, 43};
        int[] pageY = {10, 15, 40, 35};
        g2.setColor(UiTheme.GOLD); // 표지
        g2.fillPolygon(new int[] {2, 24, 46, 46, 24, 2}, new int[] {14, 19, 14, 39, 44, 39}, 6);
        g2.setColor(color); // 종이
        g2.fillPolygon(leftX, pageY, 4);
        g2.fillPolygon(rightX, pageY, 4);
        g2.setColor(detail);
        g2.setStroke(stroke(1.6f));
        g2.drawPolygon(leftX, pageY, 4);
        g2.drawPolygon(rightX, pageY, 4);
        for (int i = 0; i < 3; i++) {
            int y = 17 + i * 6;
            g2.drawLine(9, y, 20, y + 3);
            g2.drawLine(39, y, 28, y + 3);
        }
    }

    /**
     * 차양 달린 가게를 그린다.
     *
     * @param g2 그래픽
     */
    private void drawStore(Graphics2D g2) {
        g2.setColor(color); // 벽
        g2.fillRect(7, 20, 34, 22);
        g2.setColor(GLASS); // 창문, 문
        g2.fillRect(11, 25, 12, 10);
        g2.fillRect(27, 25, 9, 17);
        for (int i = 0; i < 5; i++) { // 차양 줄무늬
            g2.setColor(i % 2 == 0 ? AWNING_RED : Color.WHITE);
            g2.fillPolygon(new int[] {9 + 6 * i, 15 + 6 * i, 12 + 8 * i, 4 + 8 * i},
                    new int[] {7, 7, 20, 20}, 4);
        }
        g2.setColor(detail);
        g2.setStroke(stroke(1.6f));
        g2.drawRect(7, 20, 34, 22);
        g2.drawRect(11, 25, 12, 10);
        g2.drawRect(27, 25, 9, 17);
        g2.drawPolygon(new int[] {9, 39, 44, 4}, new int[] {7, 7, 20, 20}, 4);
    }

    /**
     * 플로피 디스크를 그린다.
     *
     * @param g2 그래픽
     */
    private void drawSave(Graphics2D g2) {
        g2.setColor(color);
        g2.fillPolygon(new int[] {7, 34, 41, 41, 7}, new int[] {7, 7, 14, 41, 41}, 5);
        g2.setColor(detail);
        g2.fillRect(14, 7, 16, 11);  // 위쪽 셔터
        g2.fillRect(13, 26, 22, 15); // 아래쪽 라벨
        g2.setColor(color);
        g2.fillRect(24, 9, 4, 7);    // 셔터 홈
    }

    /**
     * 순환 화살표를 그린다.
     *
     * @param g2 그래픽
     */
    private void drawSwap(Graphics2D g2) {
        g2.setColor(color);
        g2.setStroke(stroke(4f));
        g2.drawPolyline(new int[] {8, 8, 36}, new int[] {25, 15, 15}, 3);
        g2.fillPolygon(new int[] {34, 43, 34}, new int[] {7, 15, 23}, 3);
        g2.drawPolyline(new int[] {40, 40, 12}, new int[] {23, 33, 33}, 3);
        g2.fillPolygon(new int[] {14, 5, 14}, new int[] {25, 33, 41}, 3);
    }

    /**
     * 장바구니를 그린다.
     *
     * @param g2 그래픽
     */
    private void drawCart(Graphics2D g2) {
        g2.setColor(color);
        g2.setStroke(stroke(3.5f));
        g2.drawPolyline(new int[] {3, 10, 16, 39}, new int[] {8, 8, 31, 31}, 4);
        g2.fillPolygon(new int[] {13, 45, 40, 16}, new int[] {13, 13, 27, 27}, 4);
        g2.fillOval(15, 35, 7, 7);
        g2.fillOval(32, 35, 7, 7);
    }

    /**
     * 게임 패드를 그린다.
     *
     * @param g2 그래픽
     */
    private void drawGamepad(Graphics2D g2) {
        g2.setColor(color);
        g2.fillRoundRect(5, 13, 38, 20, 20, 20);
        g2.fillOval(2, 18, 18, 22);
        g2.fillOval(28, 18, 18, 22);
        g2.setColor(detail);
        g2.fillRect(9, 22, 11, 3);  // 십자키
        g2.fillRect(13, 18, 3, 11);
        g2.fill(new Ellipse2D.Double(34, 17, 4, 4)); // 버튼 4개
        g2.fill(new Ellipse2D.Double(34, 26, 4, 4));
        g2.fill(new Ellipse2D.Double(29.5, 21.5, 4, 4));
        g2.fill(new Ellipse2D.Double(38.5, 21.5, 4, 4));
    }

    /**
     * 학사모를 그린다.
     *
     * @param g2 그래픽
     */
    private void drawGradCap(Graphics2D g2) {
        g2.setColor(color);
        g2.fillPolygon(new int[] {24, 46, 24, 2}, new int[] {8, 18, 28, 18}, 4);
        Path2D.Double base = new Path2D.Double();
        base.moveTo(11, 25.5);
        base.lineTo(24, 31.5);
        base.lineTo(37, 25.5);
        base.lineTo(37, 33);
        base.lineTo(24, 39);
        base.lineTo(11, 33);
        base.closePath();
        g2.fill(base);
        g2.setStroke(stroke(2f)); // 술
        g2.drawLine(42, 20, 42, 31);
        g2.fillOval(40, 30, 4, 7);
    }

    /**
     * 위쪽 화살표를 그린다.
     *
     * @param g2 그래픽
     */
    private void drawArrowUp(Graphics2D g2) {
        g2.setColor(color);
        g2.fillPolygon(new int[] {24, 42, 31, 31, 17, 17, 6},
                new int[] {5, 24, 24, 43, 43, 24, 24}, 7);
    }
}
