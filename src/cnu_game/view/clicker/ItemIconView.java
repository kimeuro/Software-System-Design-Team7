// ===== cnu_game/view/clicker/ItemIconView.java =====
package cnu_game.view.clicker;

import cnu_game.common.ItemType;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JComponent;

/**
 * 상점 아이템 아이콘. 이미지 없이 도형으로 가볍게 그린다. 48x48 좌표계로 그리고 크기에 맞춰 늘린다.
 * item이 null이면 장바구니(상점 제목용)를 그린다.
 */
public class ItemIconView extends JComponent {

    /** 아이템 (null이면 장바구니) */
    private final ItemType item;
    /** 외곽선 색 */
    private final Color outline;

    /**
     * 아이콘을 만든다.
     *
     * @param item 아이템. null이면 장바구니
     * @param outline 외곽선 색
     */
    public ItemIconView(ItemType item, Color outline) {
        this.item = item;
        this.outline = outline;
        setOpaque(false);
        setPreferredSize(new Dimension(48, 48));
    }
    @Override
    public Dimension getMinimumSize() {
        return getPreferredSize(); // 줄이 좁아도 아이콘은 줄어들지 않게 한다
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int s = Math.min(getWidth(), getHeight());
        g2.translate((getWidth() - s) / 2, (getHeight() - s) / 2);
        g2.scale(s / 48.0, s / 48.0);
        g2.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        if (item == null) {
            drawCart(g2);
        } else {
            switch (item) {
                case COFFEE: drawCoffee(g2); break;
                case ALBAP: drawAlbap(g2); break;
                case MAJOR_BOOK: drawBook(g2); break;
                case SCHOLARSHIP_FORM: drawForm(g2); break;
                case ENERGY_DRINK: drawDrink(g2); break;
                case SENIOR_ADVICE: drawBubble(g2); break;
                case AI_GLASSES: drawGlasses(g2); break;
                default: break;
            }
        }
        g2.dispose();
    }

    /** 장바구니 */
    private void drawCart(Graphics2D g2) {
        g2.setColor(outline);
        g2.drawLine(5, 9, 11, 9);
        g2.drawLine(11, 9, 16, 30);
        g2.drawPolygon(new int[] {13, 42, 38, 16}, new int[] {14, 14, 30, 30}, 4);
        g2.drawLine(15, 22, 40, 22);
        g2.fillOval(17, 34, 7, 7);
        g2.fillOval(33, 34, 7, 7);
    }

    /** 커피 컵 */
    private void drawCoffee(Graphics2D g2) {
        g2.setColor(new Color(0xF4F0E6));
        g2.fillRoundRect(12, 14, 22, 26, 6, 6);
        g2.setColor(new Color(0x8B5A2B));
        g2.fillRect(12, 22, 22, 8);
        g2.setColor(outline);
        g2.drawRoundRect(12, 14, 22, 26, 6, 6);
        g2.drawRoundRect(10, 10, 26, 5, 3, 3);
        g2.drawArc(32, 20, 10, 12, -90, 180);
    }

    /** 밥그릇 */
    private void drawAlbap(Graphics2D g2) {
        g2.setColor(Color.WHITE);
        g2.fillArc(10, 16, 28, 18, 0, 180);
        g2.setColor(new Color(0xE8783C));
        g2.fillOval(15, 20, 5, 5);
        g2.fillOval(28, 22, 5, 5);
        g2.setColor(new Color(0x6BA368));
        g2.fillOval(22, 18, 5, 5);
        g2.setColor(new Color(0xD9823B));
        g2.fillArc(6, 14, 36, 28, 180, 180);
        g2.setColor(outline);
        g2.drawArc(6, 14, 36, 28, 180, 180);
        g2.drawLine(6, 28, 42, 28);
        g2.drawArc(10, 16, 28, 18, 0, 180);
    }

    /** 책 */
    private void drawBook(Graphics2D g2) {
        g2.setColor(new Color(0x2F7D5A));
        g2.fillRoundRect(10, 8, 28, 34, 4, 4);
        g2.setColor(new Color(0x1E5A40));
        g2.fillRect(10, 8, 6, 34);
        g2.setColor(outline);
        g2.drawRoundRect(10, 8, 28, 34, 4, 4);
        g2.setColor(Color.WHITE);
        g2.fillRect(21, 16, 12, 2);
        g2.fillRect(21, 22, 12, 2);
    }

    /** 서류 */
    private void drawForm(Graphics2D g2) {
        int[] xs = {10, 30, 38, 38, 10};
        int[] ys = {6, 6, 14, 42, 42};
        g2.setColor(Color.WHITE);
        g2.fillPolygon(xs, ys, 5);
        g2.setColor(outline);
        g2.drawPolygon(xs, ys, 5);
        g2.drawLine(30, 6, 30, 14);
        g2.drawLine(30, 14, 38, 14);
        g2.drawLine(15, 20, 33, 20);
        g2.drawLine(15, 26, 33, 26);
        g2.drawLine(15, 32, 25, 32);
        g2.setColor(UiTheme.GOLD);
        g2.fillOval(27, 30, 9, 9);
        g2.setColor(outline);
        g2.drawOval(27, 30, 9, 9);
    }

    /** 음료 캔 */
    private void drawDrink(Graphics2D g2) {
        g2.setColor(new Color(0xBFC7D5));
        g2.fillRoundRect(14, 5, 20, 7, 3, 3);
        g2.setColor(new Color(0x2F6FD1));
        g2.fillRoundRect(14, 9, 20, 34, 6, 6);
        g2.setColor(UiTheme.GOLD);
        g2.fillPolygon(new int[] {26, 18, 24, 22, 30, 24, 27}, new int[] {13, 27, 27, 36, 22, 22, 13}, 7);
        g2.setColor(outline);
        g2.drawRoundRect(14, 9, 20, 34, 6, 6);
        g2.drawRoundRect(14, 5, 20, 7, 3, 3);
    }

    /** 말풍선 */
    private void drawBubble(Graphics2D g2) {
        g2.setColor(new Color(0xFFF4D6));
        g2.fillRoundRect(6, 8, 36, 26, 12, 12);
        g2.fillPolygon(new int[] {14, 12, 22}, new int[] {32, 42, 33}, 3);
        g2.setColor(outline);
        g2.drawRoundRect(6, 8, 36, 26, 12, 12);
        g2.drawPolyline(new int[] {14, 12, 22}, new int[] {33, 42, 33}, 3);
        g2.fillOval(14, 18, 5, 5);
        g2.fillOval(21, 18, 5, 5);
        g2.fillOval(28, 18, 5, 5);
    }

    /** 안경 */
    private void drawGlasses(Graphics2D g2) {
        g2.setColor(new Color(0xCFE8FF));
        g2.fillOval(4, 16, 18, 18);
        g2.fillOval(26, 16, 18, 18);
        g2.setColor(outline);
        g2.drawOval(4, 16, 18, 18);
        g2.drawOval(26, 16, 18, 18);
        g2.drawLine(22, 24, 26, 24);
        g2.drawLine(4, 22, 1, 19);
        g2.drawLine(44, 22, 47, 19);
    }
}
