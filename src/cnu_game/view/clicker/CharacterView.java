// ===== cnu_game/view/clicker/CharacterView.java =====
package cnu_game.view.clicker;

import java.awt.BasicStroke;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import javax.swing.JComponent;
import javax.swing.Timer;

/**
 * 가운데 캐릭터 그림. 이미지 한 장을 변형해서 움직이는 느낌을 낸다.
 * <ul>
 *   <li>숨쉬기: 가만히 있어도 몸이 아주 조금씩 늘었다 줄었다 한다.</li>
 *   <li>통통 튀기: {@link #bounce()}를 부르면 납작하게 눌렸다가 튀어 오르고, 스프링처럼 흔들리며 가라앉는다.</li>
 *   <li>기울기: 튈 때 좌우로 살짝 흔들린다. 누를 때마다 방향이 번갈아 바뀐다.</li>
 * </ul>
 * 이미지가 없으면 점선 자리 표시를 같은 방식으로 움직인다.
 * 마우스 리스너를 달지 않아서 클릭은 부모(무대)로 전달된다.
 */
public class CharacterView extends JComponent {

    /** 화면 갱신 주기(ms) */
    private static final int FRAME_MILLIS = 16;
    /** 한 번에 계산하는 최대 시간(초). 창이 멈췄다 풀릴 때 튀는 것을 막는다 */
    private static final double MAX_STEP_SEC = 0.033;

    /** 누른 직후 세로 눌림 정도 (음수 = 납작) */
    private static final double SQUASH_START = -0.10;
    /** 누른 직후 위로 향하는 속도 */
    private static final double JUMP_VELOCITY = 2.0;
    /** 통통 튀기 스프링의 빠르기 (클수록 빨리 흔들림) */
    private static final double BOUNCE_OMEGA = 20.0;
    /** 통통 튀기 감쇠 (작을수록 오래 흔들림) */
    private static final double BOUNCE_ZETA = 0.30;
    /** 늘어난 정도 대비 실제로 떠오르는 높이 비율 (이미지 높이 기준) */
    private static final double LIFT_RATIO = 0.6;
    /** 누른 직후 기울기 속도 (rad/s). 최대 기울기가 약 1.5~2도가 되는 값 */
    private static final double TILT_KICK = 1.0;
    /** 기울기 스프링의 빠르기 */
    private static final double TILT_OMEGA = 18.0;
    /** 기울기 감쇠 */
    private static final double TILT_ZETA = 0.25;
    /** 숨쉬기 크기 (0.008 = 0.8%) */
    private static final double BREATH_AMPLITUDE = 0.008;
    /** 숨쉬기 한 번에 걸리는 시간(초) */
    private static final double BREATH_PERIOD_SEC = 3.2;

    /** 좌우 여백 비율 (기울고 퍼질 때 잘리지 않게) */
    private static final double SIDE_PAD = 0.08;
    /** 위쪽 여백 비율 (튀어 오를 때 잘리지 않게) */
    private static final double TOP_PAD = 0.12;
    /** 아래쪽 여백(px) */
    private static final int BOTTOM_MARGIN = 2;
    /** 이미지가 없을 때 가정하는 가로 크기 */
    private static final double FALLBACK_W = 480;
    /** 이미지가 없을 때 가정하는 세로 크기 */
    private static final double FALLBACK_H = 800;

    /** 캐릭터 이미지 (없으면 null) */
    private final Image image;
    /** 애니메이션 타이머 */
    private final Timer timer = new Timer(FRAME_MILLIS, e -> tick());

    /** 세로 늘어남 (0이 평소, 음수면 눌림, 양수면 늘어나며 떠오름) */
    private double stretch;
    /** 세로 늘어남의 속도 */
    private double stretchVel;
    /** 기울기(라디안) */
    private double tilt;
    /** 기울기의 속도 */
    private double tiltVel;
    /** 다음에 기울 방향 (1 또는 -1) */
    private int tiltDir = 1;
    /** 숨쉬기 시간(초) */
    private double breathTime;
    /** 마지막으로 계산한 시각(ns). 0이면 아직 없음 */
    private long lastNanos;

    /**
     * 캐릭터 뷰를 만든다.
     *
     * @param image 캐릭터 이미지. null이면 자리 표시
     */
    public CharacterView(Image image) {
        this.image = image;
        setOpaque(false);
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(300, 400);
    }

    @Override
    public void addNotify() {
        super.addNotify();
        lastNanos = 0;
        timer.start();
    }

    @Override
    public void removeNotify() {
        timer.stop();
        super.removeNotify();
    }

    /** 통통 튀는 동작을 시작한다. 이미 움직이는 중이어도 다시 눌림부터 시작한다. */
    public void bounce() {
        stretch = SQUASH_START;
        stretchVel = JUMP_VELOCITY;
        tiltVel = tiltDir * TILT_KICK;
        tiltDir = -tiltDir;
    }

    /**
     * 캐릭터 이미지의 윗부분 y 좌표(부모 기준). 떠오르는 글자 위치에 쓴다.
     *
     * @return 평소 자세일 때 머리 위쪽의 y
     */
    public int getImageTop() {
        double[] size = fitSize();
        return (int) (getY() + getHeight() - BOTTOM_MARGIN - size[1]);
    }

    /** 타이머가 부를 때마다 시간을 흘리고 다시 그린다. */
    private void tick() {
        if (!isShowing()) {
            lastNanos = 0;
            return;
        }
        long now = System.nanoTime();
        double dt = (lastNanos == 0) ? FRAME_MILLIS / 1000.0 : (now - lastNanos) / 1e9;
        lastNanos = now;
        dt = Math.min(dt, MAX_STEP_SEC);

        breathTime += dt;

        // 스프링 계산: 가속도 = -k*값 - c*속도
        double a = -BOUNCE_OMEGA * BOUNCE_OMEGA * stretch
                - 2 * BOUNCE_ZETA * BOUNCE_OMEGA * stretchVel;
        stretchVel += a * dt;
        stretch += stretchVel * dt;

        double b = -TILT_OMEGA * TILT_OMEGA * tilt - 2 * TILT_ZETA * TILT_OMEGA * tiltVel;
        tiltVel += b * dt;
        tilt += tiltVel * dt;

        if (Math.abs(stretch) < 1e-4 && Math.abs(stretchVel) < 1e-3) {
            stretch = 0;
            stretchVel = 0;
        }
        if (Math.abs(tilt) < 1e-4 && Math.abs(tiltVel) < 1e-3) {
            tilt = 0;
            tiltVel = 0;
        }
        repaint();
    }

    /**
     * 이미지(또는 자리 표시)가 들어갈 크기를 계산한다. 여백을 빼고 비율을 지킨다.
     *
     * @return {가로, 세로}
     */
    private double[] fitSize() {
        double iw = FALLBACK_W;
        double ih = FALLBACK_H;
        if (image != null && image.getWidth(null) > 0) {
            iw = image.getWidth(null);
            ih = image.getHeight(null);
        }
        double boxW = getWidth() * (1 - 2 * SIDE_PAD);
        double boxH = getHeight() * (1 - TOP_PAD) - BOTTOM_MARGIN;
        double scale = Math.min(boxW / iw, boxH / ih);
        return new double[] {iw * scale, ih * scale};
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

        double[] size = fitSize();
        int dw = (int) Math.round(size[0]);
        int dh = (int) Math.round(size[1]);

        double breath = Math.sin(2 * Math.PI * breathTime / BREATH_PERIOD_SEC) * BREATH_AMPLITUDE;
        double sy = 1 + stretch + breath;
        double sx = 1 - (stretch + breath) * 0.5; // 늘어나면 가늘어지고, 눌리면 퍼진다
        double lift = Math.max(0, stretch) * dh * LIFT_RATIO;

        // 발밑 가운데를 기준점으로 삼아 변형한다.
        g2.translate(getWidth() / 2.0, getHeight() - BOTTOM_MARGIN - lift);
        g2.rotate(tilt);
        g2.scale(sx, sy);

        if (image != null && image.getWidth(null) > 0) {
            g2.drawImage(image, -dw / 2, -dh, dw, dh, null);
        } else {
            g2.setColor(UiTheme.mix(UiTheme.CENTER_BG, UiTheme.POPUP_TEXT, 0.35f));
            g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND,
                    0, new float[] {10f, 8f}, 0));
            g2.drawRoundRect(-dw / 2, -dh, dw, dh, 30, 30);
            g2.setFont(UiTheme.font(Font.BOLD, 18));
            String text = "캐릭터 일러스트 자리";
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(text, -fm.stringWidth(text) / 2, -dh / 2);
        }
        g2.dispose();
    }
}