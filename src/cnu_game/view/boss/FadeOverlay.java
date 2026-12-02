package cnu_game.view.boss;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.event.MouseAdapter;
import javax.swing.JPanel;
import javax.swing.Timer;

/**
 * 창 전체를 덮는 검은 막. 서서히 어두워지거나 밝아지며 화면 전환을 부드럽게 만든다.
 * 컨트롤러가 창의 글래스 패널로 설치한다. 움직이는 동안은 마우스 입력을 막는다.
 */
public class FadeOverlay extends JPanel {

    /** 현재 불투명도(0=투명, 1=완전히 검정). */
    private float alpha;
    /** 진행 중인 타이머. */
    private Timer timer;

    /** 막을 만든다. 처음에는 보이지 않는다. */
    public FadeOverlay() {
        setOpaque(false);
        setVisible(false);
        addMouseListener(new MouseAdapter() { });
    }

    /**
     * 검은 화면에서 서서히 밝아진다. (보스전 첫 진입용)
     *
     * @param ms 걸리는 시간(ms)
     */
    public void fadeIn(int ms) {
        alpha = 1f;
        setVisible(true);
        animate(1f, 0f, ms, () -> setVisible(false));
    }

    /**
     * 어두워졌다가 중간 동작을 실행하고 다시 밝아진다.
     *
     * @param ms    어두워지는 시간과 밝아지는 시간(각각, ms)
     * @param mid   화면이 완전히 어두울 때 실행할 동작(화면 전환 등), null 가능
     * @param after 다 밝아진 뒤 실행할 동작, null 가능
     */
    public void transition(int ms, Runnable mid, Runnable after) {
        setVisible(true);
        animate(alpha, 1f, ms, () -> {
            if (mid != null) {
                mid.run();
            }
            animate(1f, 0f, ms, () -> {
                setVisible(false);
                if (after != null) {
                    after.run();
                }
            });
        });
    }

    /**
     * 불투명도를 일정 시간 동안 바꾼다.
     *
     * @param from 시작 값
     * @param to   끝 값
     * @param ms   걸리는 시간
     * @param done 끝나면 실행할 동작
     */
    private void animate(float from, float to, int ms, Runnable done) {
        if (timer != null) {
            timer.stop();
        }
        long start = System.nanoTime();
        timer = new Timer(16, null);
        timer.addActionListener(e -> {
            float t = Math.min(1f, (System.nanoTime() - start) / 1_000_000f / ms);
            alpha = from + (to - from) * t;
            repaint();
            if (t >= 1f) {
                ((Timer) e.getSource()).stop();
                done.run();
            }
        });
        timer.start();
    }

    @Override
    protected void paintComponent(Graphics g) {
        int a = Math.max(0, Math.min(255, Math.round(alpha * 255)));
        g.setColor(new Color(0, 0, 0, a));
        g.fillRect(0, 0, getWidth(), getHeight());
    }
}
