// ===== cnu_game/view/ScaleLayerUI.java =====
package cnu_game.view;

import javax.swing.JComponent;
import javax.swing.JLayer;
import javax.swing.JPanel;
import javax.swing.plaf.LayerUI;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * 화면을 16:9 기준 크기(1280x720)로 그린 뒤, 창 크기에 맞춰 통째로 확대/축소하는 래퍼.
 * <ul>
 *   <li>가로세로 중 더 작은 쪽 배율을 써서 비율을 지키고, 남는 곳은 검은 띠(레터박스)로 채운다.</li>
 *   <li>안쪽 컴포넌트는 항상 기준 크기로 배치되므로, 창을 줄여도 요소가 움직이지 않고 크기만 변한다.</li>
 *   <li>마우스 이벤트는 확대 배율을 되돌려 안쪽 컴포넌트에 전달한다. (휠, 툴팁은 지원하지 않는다)</li>
 * </ul>
 */
public class ScaleLayerUI extends LayerUI<JComponent> {

    /** 기준 화면 가로(px) */
    public static final int DESIGN_WIDTH = 1280;
    /** 기준 화면 세로(px) */
    public static final int DESIGN_HEIGHT = 720;
    /** 다시 그릴 영역을 조금 넉넉하게 잡는 여유(px) */
    private static final int REPAINT_MARGIN = 2;

    /** 현재 배율 */
    private double scale = 1.0;
    /** 레터박스 때문에 생기는 가로 시작 위치(px) */
    private int offsetX;
    /** 레터박스 때문에 생기는 세로 시작 위치(px) */
    private int offsetY;
    /** 이 UI가 붙은 레이어 */
    private JLayer<?> layer;
    /** 마우스를 누른 채로 움직이는 동안 이벤트를 받는 컴포넌트 */
    private Component pressedTarget;
    /** 마우스가 올라가 있는 컴포넌트 */
    private Component hoverTarget;

    /** 레이어 위의 투명 유리판이 받은 마우스 이벤트를 안쪽 컴포넌트로 넘겨 주는 리스너 */
    private final MouseAdapter forwarder = new MouseAdapter() {
        @Override public void mousePressed(MouseEvent e)  { forward(e); }
        @Override public void mouseReleased(MouseEvent e) { forward(e); }
        @Override public void mouseClicked(MouseEvent e)  { forward(e); }
        @Override public void mouseEntered(MouseEvent e)  { forward(e); }
        @Override public void mouseExited(MouseEvent e)   { forward(e); }
        @Override public void mouseMoved(MouseEvent e)    { forward(e); }
        @Override public void mouseDragged(MouseEvent e)  { forward(e); }
    };

    @Override
    public void installUI(JComponent c) {
        super.installUI(c);
        layer = (JLayer<?>) c;
        JPanel glass = layer.getGlassPane();
        glass.setOpaque(false);
        glass.setFocusable(false);
        // 유리판은 기본값이 숨김이다. 켜지 않으면 클릭이 확대 전 위치의 컴포넌트로 그대로 들어가 버튼 위치가 어긋난다.
        glass.setVisible(true);
        glass.addMouseListener(forwarder);
        glass.addMouseMotionListener(forwarder);
    }

    @Override
    public void uninstallUI(JComponent c) {
        JPanel glass = layer.getGlassPane();
        glass.removeMouseListener(forwarder);
        glass.removeMouseMotionListener(forwarder);
        layer = null;
        super.uninstallUI(c);
    }

    @Override
    public Dimension getPreferredSize(JComponent c) {
        return new Dimension(DESIGN_WIDTH, DESIGN_HEIGHT);
    }

    @Override
    public Dimension getMinimumSize(JComponent c) {
        return new Dimension(DESIGN_WIDTH / 4, DESIGN_HEIGHT / 4);
    }

    /**
     * 창 크기에 맞는 배율과 레터박스 위치를 계산한다.
     *
     * @param w 레이어 가로
     * @param h 레이어 세로
     */
    private void updateGeometry(int w, int h) {
        if (w <= 0 || h <= 0) {
            return;
        }
        scale = Math.min((double) w / DESIGN_WIDTH, (double) h / DESIGN_HEIGHT);
        offsetX = (int) Math.round((w - DESIGN_WIDTH * scale) / 2.0);
        offsetY = (int) Math.round((h - DESIGN_HEIGHT * scale) / 2.0);
    }

    @Override
    public void doLayout(JLayer<? extends JComponent> l) {
        updateGeometry(l.getWidth(), l.getHeight());
        Component view = l.getView();
        if (view != null) {
            view.setBounds(0, 0, DESIGN_WIDTH, DESIGN_HEIGHT);
        }
        Component glass = l.getGlassPane();
        if (glass != null) {
            glass.setBounds(0, 0, l.getWidth(), l.getHeight());
        }
    }

    @Override
    public void paint(Graphics g, JComponent c) {
        updateGeometry(c.getWidth(), c.getHeight());
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setColor(Color.BLACK);
            g2.fillRect(0, 0, c.getWidth(), c.getHeight());
            g2.translate(offsetX, offsetY);
            g2.scale(scale, scale);
            g2.clipRect(0, 0, DESIGN_WIDTH, DESIGN_HEIGHT);
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            super.paint(g2, c);
        } finally {
            g2.dispose();
        }
    }

    /**
     * 안쪽 컴포넌트가 "여기 다시 그려 줘"라고 알려 오면, 기준 좌표를 화면 좌표로 바꿔서 그 부분만 다시 그린다.
     */
    @Override
    public void paintImmediately(int x, int y, int width, int height, JLayer<? extends JComponent> l) {
        if (x <= 0 && y <= 0 && width >= l.getWidth() && height >= l.getHeight()) {
            l.paintImmediately(0, 0, l.getWidth(), l.getHeight());
            return;
        }
        int x0 = offsetX + (int) Math.floor(x * scale) - REPAINT_MARGIN;
        int y0 = offsetY + (int) Math.floor(y * scale) - REPAINT_MARGIN;
        int x1 = offsetX + (int) Math.ceil((x + width) * scale) + REPAINT_MARGIN;
        int y1 = offsetY + (int) Math.ceil((y + height) * scale) + REPAINT_MARGIN;
        Rectangle r = new Rectangle(x0, y0, x1 - x0, y1 - y0)
                .intersection(new Rectangle(0, 0, l.getWidth(), l.getHeight()));
        if (r.width <= 0 || r.height <= 0) {
            return;
        }
        l.paintImmediately(r.x, r.y, r.width, r.height);
    }

    /**
     * 화면(확대된) 좌표를 기준(1280x720) 좌표로 바꾼다. 범위를 벗어나도 그대로 계산한다.
     *
     * @param p 화면 좌표
     * @return 기준 좌표
     */
    private Point toDesign(Point p) {
        return new Point((int) Math.floor((p.x - offsetX) / scale),
                (int) Math.floor((p.y - offsetY) / scale));
    }

    /**
     * 기준 좌표가 기준 화면 안인지 확인한다.
     *
     * @param dp 기준 좌표
     * @return 안이면 true (레터박스 위면 false)
     */
    private static boolean inside(Point dp) {
        return dp.x >= 0 && dp.y >= 0 && dp.x < DESIGN_WIDTH && dp.y < DESIGN_HEIGHT;
    }

    /**
     * 해당 종류의 마우스 리스너를 가진 컴포넌트인지 확인한다.
     *
     * @param c  확인할 컴포넌트
     * @param id 마우스 이벤트 종류
     * @return 이벤트를 받을 수 있으면 true
     */
    private static boolean interested(Component c, int id) {
        if (id == MouseEvent.MOUSE_MOVED || id == MouseEvent.MOUSE_DRAGGED) {
            return c.getMouseMotionListeners().length > 0;
        }
        return c.getMouseListeners().length > 0;
    }

    /**
     * 기준 좌표 아래에서 이벤트를 받을 컴포넌트를 찾는다. 가장 깊은 곳에서 시작해 부모 쪽으로 올라간다.
     *
     * @param dp 기준 좌표
     * @param id 마우스 이벤트 종류
     * @return 받을 컴포넌트 (없으면 null)
     */
    private Component findTarget(Point dp, int id) {
        Component view = layer.getView();
        Component c = javax.swing.SwingUtilities.getDeepestComponentAt(view, dp.x, dp.y);
        while (c != null) {
            if (interested(c, id)) {
                return c;
            }
            if (c == view) {
                break;
            }
            c = c.getParent();
        }
        return null;
    }

    /**
     * 기준 좌표를 대상 컴포넌트 안쪽 좌표로 바꾼다.
     *
     * @param dp     기준 좌표
     * @param target 대상 컴포넌트
     * @return 대상 컴포넌트 기준 좌표
     */
    private Point toLocal(Point dp, Component target) {
        Component view = layer.getView();
        int x = dp.x;
        int y = dp.y;
        for (Component c = target; c != null && c != view; c = c.getParent()) {
            x -= c.getX();
            y -= c.getY();
        }
        return new Point(x, y);
    }

    /**
     * 좌표를 바꾼 새 마우스 이벤트를 만들어 대상에게 직접 전달한다.
     *
     * @param target 받을 컴포넌트 (null이면 무시)
     * @param src    원래 이벤트
     * @param id     보낼 이벤트 종류
     * @param dp     기준 좌표
     */
    private void send(Component target, MouseEvent src, int id, Point dp) {
        if (target == null) {
            return;
        }
        Point p = toLocal(dp, target);
        boolean buttonEvent = id == MouseEvent.MOUSE_PRESSED
                || id == MouseEvent.MOUSE_RELEASED || id == MouseEvent.MOUSE_CLICKED;
        target.dispatchEvent(new MouseEvent(target, id, src.getWhen(), src.getModifiersEx(),
                p.x, p.y, buttonEvent ? src.getClickCount() : 0,
                buttonEvent && src.isPopupTrigger(),
                buttonEvent ? src.getButton() : MouseEvent.NOBUTTON));
    }

    /**
     * 마우스가 올라간 컴포넌트가 바뀌면 이전 것에는 나감, 새것에는 들어옴 이벤트를 보낸다.
     *
     * @param next 새로 올라간 컴포넌트 (없으면 null)
     * @param src  원래 이벤트
     * @param dp   기준 좌표
     */
    private void changeHover(Component next, MouseEvent src, Point dp) {
        if (next == hoverTarget) {
            return;
        }
        Component prev = hoverTarget;
        hoverTarget = next;
        send(prev, src, MouseEvent.MOUSE_EXITED, dp);
        send(next, src, MouseEvent.MOUSE_ENTERED, dp);
        layer.getGlassPane().setCursor(next != null ? next.getCursor() : Cursor.getDefaultCursor());
    }

    /**
     * 유리판이 받은 마우스 이벤트를 알맞은 컴포넌트로 전달한다.
     *
     * @param e 유리판이 받은 이벤트 (화면 좌표)
     */
    private void forward(MouseEvent e) {
        if (layer == null || layer.getView() == null) {
            return;
        }
        Point dp = toDesign(e.getPoint());
        boolean in = inside(dp);
        int id = e.getID();
        Component buttonTarget = in ? findTarget(dp, MouseEvent.MOUSE_PRESSED) : null;
        Component motionTarget = in ? findTarget(dp, MouseEvent.MOUSE_MOVED) : null;

        switch (id) {
            case MouseEvent.MOUSE_PRESSED:
                changeHover(buttonTarget, e, dp);
                pressedTarget = buttonTarget;
                send(buttonTarget, e, id, dp);
                break;
            case MouseEvent.MOUSE_RELEASED:
                send(pressedTarget != null ? pressedTarget : buttonTarget, e, id, dp);
                pressedTarget = null;
                changeHover(buttonTarget, e, dp);
                break;
            case MouseEvent.MOUSE_CLICKED:
                send(buttonTarget, e, id, dp);
                break;
            case MouseEvent.MOUSE_DRAGGED:
                if (pressedTarget != null) {
                    // 누른 채로 버튼 밖으로 나가면 나감 이벤트를 보내 클릭이 취소되게 한다
                    changeHover(buttonTarget == pressedTarget ? pressedTarget : null, e, dp);
                    send(pressedTarget, e, id, dp);
                } else {
                    changeHover(buttonTarget, e, dp);
                    send(motionTarget, e, id, dp);
                }
                break;
            case MouseEvent.MOUSE_MOVED:
                changeHover(buttonTarget, e, dp);
                send(motionTarget, e, id, dp);
                break;
            case MouseEvent.MOUSE_ENTERED:
                changeHover(buttonTarget, e, dp);
                break;
            case MouseEvent.MOUSE_EXITED:
                changeHover(null, e, dp);
                break;
            default:
                break;
        }
    }
}