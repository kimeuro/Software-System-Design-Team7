// ===== cnu_game/view/clicker/SceneLayerView.java =====
package cnu_game.view.clicker;

import cnu_game.common.Location;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import javax.swing.JComponent;

/**
 * 클리커 무대의 그림 한 겹을 그린다.
 * <ul>
 *   <li>BACKDROP: 장소별 배경. 무대를 가득 채우고, 넘치는 부분은 잘라 낸다.</li>
 *   <li>FOREGROUND: 캐릭터 앞에 놓는 도서관 책상 / 편의점 카운터.</li>
 * </ul>
 * 이미지는 클래스패스 /images/ 폴더에서 읽고, 없으면 그리지 않는다.
 */
public class SceneLayerView extends JComponent {

    /** 그림 겹의 종류 */
    public enum Layer {
        /** 캐릭터 뒤의 배경 */
        BACKDROP,
        /** 캐릭터 앞의 책상, 카운터 */
        FOREGROUND
    }

    /** 도서관 배경에서 보일 위치 (0이면 위쪽, 1이면 아래쪽 기준) */
    private static final double LIBRARY_ANCHOR_Y = 0.30;
    /** 편의점 배경에서 보일 위치 (0이면 위쪽, 1이면 아래쪽 기준) */
    private static final double STORE_ANCHOR_Y = 0.25;
    /** 책상 가로 크기 (무대 너비 대비) */
    private static final double DESK_WIDTH_RATIO = 0.56;
    /** 책상 최대 높이 (무대 높이 대비) */
    private static final double DESK_MAX_HEIGHT_RATIO = 0.42;
    /** 카운터 높이 (무대 높이 대비) */
    private static final double COUNTER_HEIGHT_RATIO = 1;
    /** 카운터 그림에서 왼쪽 조각(모니터 부분)이 끝나는 위치 (그림 너비 대비) */
    private static final double COUNTER_LEFT_END = 0.30;
    /** 카운터 그림에서 오른쪽 조각(컵, 과자 부분)이 시작되는 위치 (그림 너비 대비) */
    private static final double COUNTER_RIGHT_START = 0.60;
    /** 조각 사이에 틈이 생기지 않게 겹치는 폭(px) */
    private static final int SEAM_OVERLAP = 1;

    /** 도서관 배경 */
    private final Image libraryBg = UiTheme.loadImage("library_bg.png");
    /** 도서관 책상 */
    private final Image libraryDesk = UiTheme.loadImage("library_desk.png");
    /** 편의점 배경 */
    private final Image storeBg = UiTheme.loadImage("convenience_bg.png");
    /** 편의점 카운터 */
    private final Image storeCounter = UiTheme.loadImage("convenience_counter.png");

    /** 이 컴포넌트가 맡은 겹 */
    private final Layer layer;
    /** 현재 장소 */
    private Location place = Location.LIBRARY;

    /**
     * 그림 겹 하나를 만든다.
     *
     * @param layer 배경인지 전경인지
     */
    public SceneLayerView(Layer layer) {
        this.layer = layer;
        setOpaque(layer == Layer.BACKDROP);
    }

    /**
     * 장소를 바꾸고 다시 그린다.
     *
     * @param place 현재 장소
     */
    public void setPlace(Location place) {
        this.place = place;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            if (layer == Layer.BACKDROP) {
                paintBackdrop(g2);
            } else {
                paintForeground(g2);
            }
        } finally {
            g2.dispose();
        }
    }

    /**
     * 배경을 무대에 가득 채워 그린다. 비율은 유지하고 넘치는 부분은 잘린다.
     *
     * @param g2 그래픽
     */
    private void paintBackdrop(Graphics2D g2) {
        boolean library = place == Location.LIBRARY;
        Color fallback = library ? UiTheme.LIBRARY_BG : UiTheme.STORE_BG;
        g2.setColor(fallback);
        g2.fillRect(0, 0, getWidth(), getHeight());

        Image img = library ? libraryBg : storeBg;
        if (!isReady(img)) {
            return;
        }
        int iw = img.getWidth(null);
        int ih = img.getHeight(null);
        int w = getWidth();
        int h = getHeight();
        double s = Math.max((double) w / iw, (double) h / ih);
        int dw = (int) Math.ceil(iw * s);
        int dh = (int) Math.ceil(ih * s);
        double anchor = library ? LIBRARY_ANCHOR_Y : STORE_ANCHOR_Y;
        int dx = (w - dw) / 2;
        int dy = -(int) Math.round((dh - h) * anchor);
        g2.drawImage(img, dx, dy, dw, dh, null);
    }

    /**
     * 장소에 맞는 전경을 그린다.
     *
     * @param g2 그래픽
     */
    private void paintForeground(Graphics2D g2) {
        if (place == Location.LIBRARY) {
            paintDesk(g2);
        } else {
            paintCounter(g2);
        }
    }

    /**
     * 도서관 책상을 아래쪽 가운데에 비율을 지켜 그린다.
     *
     * @param g2 그래픽
     */
    private void paintDesk(Graphics2D g2) {
        if (!isReady(libraryDesk)) {
            return;
        }
        int iw = libraryDesk.getWidth(null);
        int ih = libraryDesk.getHeight(null);
        int w = getWidth();
        int h = getHeight();
        int dw = (int) Math.round(w * DESK_WIDTH_RATIO);
        int dh = (int) Math.round((double) dw * ih / iw);
        int maxH = (int) Math.round(h * DESK_MAX_HEIGHT_RATIO);
        if (dh > maxH) {
            dh = maxH;
            dw = (int) Math.round((double) dh * iw / ih);
        }
        g2.drawImage(libraryDesk, (w - dw) / 2, h - dh, dw, dh, null);
    }

    /**
     * 편의점 카운터를 무대 아래쪽에 양끝까지 길게 그린다.
     * 그림을 세 조각으로 나눠, 왼쪽(모니터)과 오른쪽(컵, 과자)은 원래 비율로 두고
     * 가운데 빈 면만 가로로 늘린다.
     *
     * @param g2 그래픽
     */
    private void paintCounter(Graphics2D g2) {
        if (!isReady(storeCounter)) {
            return;
        }
        int iw = storeCounter.getWidth(null);
        int ih = storeCounter.getHeight(null);
        int w = getWidth();
        int h = getHeight();
        int dh = (int) Math.round(h * COUNTER_HEIGHT_RATIO);
        int y = h - dh;
        double s = (double) dh / ih;

        int leftSrcEnd = (int) Math.round(iw * COUNTER_LEFT_END);
        int rightSrcStart = (int) Math.round(iw * COUNTER_RIGHT_START);
        int leftDst = (int) Math.round(leftSrcEnd * s);
        int rightDst = (int) Math.round((iw - rightSrcStart) * s);
        int midDst = w - leftDst - rightDst;

        if (midDst <= 0) {
            // 무대가 너무 좁으면 통째로 늘려서 그린다
            g2.drawImage(storeCounter, 0, y, w, dh, null);
            return;
        }
        g2.drawImage(storeCounter, 0, y, leftDst + SEAM_OVERLAP, y + dh,
                0, 0, leftSrcEnd, ih, null);
        g2.drawImage(storeCounter, leftDst, y, leftDst + midDst + SEAM_OVERLAP, y + dh,
                leftSrcEnd, 0, rightSrcStart, ih, null);
        g2.drawImage(storeCounter, leftDst + midDst, y, w, y + dh,
                rightSrcStart, 0, iw, ih, null);
    }

    /**
     * 이미지를 그릴 수 있는 상태인지 확인한다.
     *
     * @param img 확인할 이미지 (null 가능)
     * @return 크기를 알 수 있으면 true
     */
    private static boolean isReady(Image img) {
        return img != null && img.getWidth(null) > 0 && img.getHeight(null) > 0;
    }
}