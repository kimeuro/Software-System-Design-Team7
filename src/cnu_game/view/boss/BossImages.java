package cnu_game.view.boss;

import cnu_game.model.boss.Bullet;

import javax.imageio.ImageIO;
import java.awt.Graphics2D;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.awt.Shape;
import java.awt.geom.RoundRectangle2D;

/**
 * 보스전 이미지를 읽고 그린다. 보스(학년)별로 다른 파일을 쓴다.
 * 파일이 없으면 그리지 않고 false를 돌려주므로, 호출한 쪽이 기존 도형 그리기로 대체한다.
 * <ul>
 *   <li>보스: boss_{학년}.png</li>
 *   <li>탄막: bullet_{학년}_{0|1|2}.png (0=PENCIL 자리, 1=ERASER 자리, 2=PAPER 자리)</li>
 *   <li>전대생: student_back.png, student_small.png (학년 공통)</li>
 * </ul>
 * 파일 위치: src/cnu_game/resources/
 */
public final class BossImages {

    /** 이미지 폴더 경로. */
    private static final String DIR = "/cnu_game/resources/";
    /** 읽은 이미지 보관함. 없는 파일은 null로 기억한다. */
    private static final Map<String, BufferedImage> CACHE = new HashMap<>();

    /** 인스턴스화를 막는 생성자. */
    private BossImages() {
    }

    /**
     * 이미지를 가져온다.
     *
     * @param name 파일 이름
     * @return 이미지. 없으면 null
     */
    private static BufferedImage get(String name) {
        if (CACHE.containsKey(name)) {
            return CACHE.get(name);
        }
        BufferedImage img = null;
        try (InputStream in = BossImages.class.getResourceAsStream(DIR + name)) {
            if (in != null) {
                img = ImageIO.read(in);
            }
        } catch (IOException e) {
            img = null;
        }
        CACHE.put(name, img);
        return img;
    }

    /**
     * 학년별 보스를 그린다.
     *
     * @param g      그리기 도구
     * @param grade  학년(1~4)
     * @param cx     중심 x
     * @param cy     중심 y
     * @param height 그릴 높이
     * @return 그렸으면 true
     */
    public static boolean drawBoss(Graphics2D g, int grade, double cx, double cy, int height) {
        return draw(g, "boss_" + grade + ".png", cx, cy, height, 0);
    }
    /**
     * 학년별 보스의 작은 얼굴 이미지를 그린다. 회피 화면 위쪽 바에 쓴다.
     * boss_small_{학년}.png가 없으면 boss_{학년}.png를 줄여서 대신 쓴다.
     *
     * @param g      그리기 도구
     * @param grade  학년(1~4)
     * @param cx     중심 x
     * @param cy     중심 y
     * @param height 그릴 높이
     * @return 그렸으면 true
     */
    public static boolean drawBossSmall(Graphics2D g, int grade, double cx, double cy, int height) {
        if (draw(g, "boss_" + grade + "_small.png", cx, cy, height, 0)) {
            return true;
        }
        return draw(g, "boss_" + grade + "_small.png", cx, cy, height, 0);
    }

    /**
     * 학년별 탄막을 그린다. bullet_{학년}_{번호}.png를 먼저 찾고, 없으면 bullet_{학년}.png를 쓴다.
     * 이미지는 위쪽이 앞이라 진행 방향에 맞춰 90도 보정한다.
     *
     * @param g      그리기 도구
     * @param grade  학년(1~4)
     * @param b      탄막
     * @param height 그릴 길이
     * @return 그렸으면 true
     */
    public static boolean drawBullet(Graphics2D g, int grade, Bullet b, int height) {
        double angle = b.getAngle() + Math.PI / 2;
        String numbered = "bullet_" + grade + "_" + b.getType().ordinal() + ".png";
        if (draw(g, numbered, b.getX(), b.getY(), height, angle)) {
            return true;
        }
        return draw(g, "bullet_" + grade + ".png", b.getX(), b.getY(), height, angle);
    }


    /**
     * 학년 공통 이미지(전대생 등)를 그린다.
     *
     * @param g      그리기 도구
     * @param name   파일 이름
     * @param cx     중심 x
     * @param cy     중심 y
     * @param height 그릴 높이
     * @return 그렸으면 true
     */
    public static boolean drawCommon(Graphics2D g, String name, double cx, double cy, int height) {
        return draw(g, name, cx, cy, height, 0);
    }

    /**
     * 이미지를 지정한 중심에 지정한 높이로 그린다. 비율은 유지한다.
     *
     * @param g      그리기 도구
     * @param name   파일 이름
     * @param cx     중심 x
     * @param cy     중심 y
     * @param height 그릴 높이
     * @param angle  회전 각도(라디안)
     * @return 그렸으면 true, 이미지가 없으면 false
     */
    private static boolean draw(Graphics2D g, String name, double cx, double cy, int height, double angle) {
        BufferedImage img = get(name);
        if (img == null) {
            return false;
        }
        double scale = (double) height / img.getHeight();
        AffineTransform old = g.getTransform();
        g.translate(cx, cy);
        g.rotate(angle);
        g.scale(scale, scale);
        g.drawImage(img, -img.getWidth() / 2, -img.getHeight() / 2, null);
        g.setTransform(old);
        return true;
        
    }
    /**
     * 이미지를 지정한 사각형 칸에 가득 채워 그린다. 비율은 유지하고 넘치는 부분은 잘라낸다. 모서리는 둥글게 처리한다.
     *
     * @param g    그리기 도구
     * @param name 파일 이름
     * @param x    칸 왼쪽 x
     * @param y    칸 위쪽 y
     * @param w    칸 너비
     * @param h    칸 높이
     * @param arc  모서리 둥글기
     * @return 그렸으면 true, 이미지가 없으면 false
     */
    public static boolean drawFill(Graphics2D g, String name, int x, int y, int w, int h, int arc) {
        BufferedImage img = get(name);
        if (img == null) {
            return false;
        }
        double scale = Math.max((double) w / img.getWidth(), (double) h / img.getHeight());
        int dw = (int) Math.round(img.getWidth() * scale);
        int dh = (int) Math.round(img.getHeight() * scale);
        Shape oldClip = g.getClip();
        g.setClip(new RoundRectangle2D.Double(x, y, w, h, arc, arc));
        g.drawImage(img, x + (w - dw) / 2, y + (h - dh) / 2, dw, dh, null);
        g.setClip(oldClip);
        return true;
    }

}
