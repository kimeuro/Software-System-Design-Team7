// ===== cnu_game/view/minigame/AttendancePanel.java =====
package cnu_game.view.minigame;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.Random;

import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.Timer;

import cnu_game.common.GameConfig;
import cnu_game.common.MinigameType;
import cnu_game.controller.MinigameController;

/**
 * 출석 체크 미니게임.
 * <p>교수님이 칠판에 이름을 불러 준다. 진짜 이름("전대생")일 때만 [네!]를 눌러야 1점.
 * "점대생", "전댄생", "연대생" 같은 비슷한 이름에 낚여 누르면 감점이다.
 * 이름이 보이는 시간은 {@link GameConfig#getAttendanceReactionMillis()}이다.</p>
 */
public class AttendancePanel extends AbstractMinigamePanel {

    /** 주인공의 진짜 이름. UI 문구. */
    private static final String REAL_NAME = "전대생";

    /** 낚시용 비슷한 이름들. UI 문구. */
    private static final String[] FAKE_NAMES = {"점대생", "전댄생", "전대셍", "연대생", "정대생", "전태생"};

    /** 진짜 이름이 불릴 확률(%). UI 연출용 값. */
    private static final int REAL_CALL_PERCENT = 65;

    /** 백분율 기준값. */
    private static final int PERCENT_MAX = 100;

    /** 다음 호명까지 최소 대기 시간(ms). UI 연출용 값. */
    private static final int MIN_GAP_MILLIS = 500;

    /** 다음 호명까지 최대 대기 시간(ms). UI 연출용 값. */
    private static final int MAX_GAP_MILLIS = 1000;

    /** 한 번에 오르내리는 점수. */
    private static final int POINT = 1;

    /** 교수님 이모지(👨). 유니코드 이스케이프로 표기. */
    private static final String PROFESSOR_EMOJI = "\uD83D\uDC68";

    /** 주인공 이모지(🙋). 유니코드 이스케이프로 표기. */
    private static final String HERO_EMOJI = "\uD83D\uDE4B";

    /** 강의실 장면 컴포넌트. */
    private ClassroomScene scene;

    /** 다음 호명을 예약하는 타이머. */
    private Timer waitTimer;

    /** 호명 이름을 칠판에서 지우는 타이머. */
    private Timer hideTimer;

    /** 플레이 중인지 여부. */
    private boolean playing;

    /** 지금 이름이 칠판에 떠 있는지 여부. */
    private boolean callActive;

    /** 지금 떠 있는 이름이 진짜 이름인지 여부. */
    private boolean callIsReal;

    /** 지금 칠판에 떠 있는 이름. */
    private String callName;

    /** 장면에 표시할 결과 문구. */
    private String message;

    /** 결과 문구가 좋은 결과인지 여부. */
    private boolean messageGood;

    /** 이 패널이 센 현재 점수(0 아래로 내려가지 않게 감점하기 위함). */
    private int ownScore;

    /** 무작위 생성기. */
    private final Random random = new Random();

    /**
     * 출석 패널을 생성한다.
     *
     * @param controller 미니게임 컨트롤러
     */
    public AttendancePanel(MinigameController controller) {
        super(controller, MinigameType.ATTENDANCE);
    }

    /** {@inheritDoc} */
    @Override
    protected String getGameTitle() {
        return "출석 체크";
    }

    /** {@inheritDoc} */
    @Override
    protected String getRuleText() {
        return "교수님이 칠판에 이름을 부릅니다.\n"
                + "이름이 '" + REAL_NAME + "'일 때만 [네!]를 누르면 1점.\n"
                + "'점대생', '전댄생', '연대생'처럼 비슷한 이름에 낚여 누르면 -1점!\n"
                + "이름은 금방 사라지고, 아무 때나 누르는 것도 감점입니다.";
    }

    /** {@inheritDoc} */
    @Override
    protected JComponent createPlayComponent() {
        JPanel root = new JPanel(new BorderLayout(0, 10));
        root.setOpaque(false);

        scene = new ClassroomScene();
        root.add(scene, BorderLayout.CENTER);

        RoundedButton answerButton = new RoundedButton("네! (제 이름이에요)");
        answerButton.setFont(baseFont(Font.BOLD, 20));
        answerButton.setPreferredSize(new Dimension(130, 50));
        answerButton.addActionListener(e -> onAnswerPressed());
        root.add(answerButton, BorderLayout.SOUTH);
        return root;
    }

    /**
     * 무작위 대기 후 다음 호명을 예약한다.
     */
    private void scheduleNextCall() {
        if (!playing) {
            return;
        }
        int delay = MIN_GAP_MILLIS + random.nextInt(MAX_GAP_MILLIS - MIN_GAP_MILLIS + 1);
        waitTimer = new Timer(delay, e -> showCall());
        waitTimer.setRepeats(false);
        waitTimer.start();
    }

    /**
     * 칠판에 이름을 띄운다. 진짜 이름이거나 낚시 이름 중 하나다.
     */
    private void showCall() {
        if (!playing) {
            return;
        }
        callIsReal = random.nextInt(PERCENT_MAX) < REAL_CALL_PERCENT;
        callName = callIsReal ? REAL_NAME : FAKE_NAMES[random.nextInt(FAKE_NAMES.length)];
        callActive = true;
        message = null;
        hideTimer = new Timer(GameConfig.getAttendanceReactionMillis(), e -> onCallExpired());
        hideTimer.setRepeats(false);
        hideTimer.start();
        scene.repaint();
    }

    /**
     * 이름이 눌리지 않은 채 사라졌을 때 처리한다.
     */
    private void onCallExpired() {
        if (!callActive) {
            return;
        }
        if (callIsReal) {
            message = "앗, 대답을 못 했다!";
            messageGood = false;
        } else {
            message = "잘 참았다! 낚시 이름이었다.";
            messageGood = true;
        }
        endCall();
    }

    /**
     * 현재 호명을 마무리하고 다음 호명을 예약한다.
     */
    private void endCall() {
        callActive = false;
        if (hideTimer != null) {
            hideTimer.stop();
        }
        scene.repaint();
        scheduleNextCall();
    }

    /**
     * [네!] 버튼 클릭을 판정한다.
     */
    private void onAnswerPressed() {
        if (!playing) {
            return;
        }
        if (!callActive) {
            penalize("아직 안 불렀는데 대답했다!");
            return;
        }
        if (callIsReal) {
            ownScore += POINT;
            addScore(POINT);
            message = "출석 인정!";
            messageGood = true;
        } else {
            penalizeScore();
            message = "낚였다! 교수님은 '" + callName + "'을(를) 부르셨다.";
            messageGood = false;
        }
        endCall();
    }

    /**
     * 감점하고 문구를 표시한다.
     *
     * @param text 표시할 문구
     */
    private void penalize(String text) {
        penalizeScore();
        message = text;
        messageGood = false;
        scene.repaint();
    }

    /**
     * 점수를 0 아래로 내려가지 않게 1점 감점한다.
     */
    private void penalizeScore() {
        if (ownScore > 0) {
            ownScore -= POINT;
            addScore(-POINT);
        }
    }

    /** {@inheritDoc} */
    @Override
    protected void onPlayStart() {
        stopTimers();
        playing = true;
        ownScore = 0;
        callActive = false;
        message = "교수님이 출석부를 펼쳤다...";
        messageGood = true;
        scene.repaint();
        scheduleNextCall();
    }

    /** {@inheritDoc} */
    @Override
    protected void onPlayEnd() {
        playing = false;
        callActive = false;
        stopTimers();
    }

    /**
     * 진행 중인 타이머를 모두 멈춘다.
     */
    private void stopTimers() {
        if (waitTimer != null) {
            waitTimer.stop();
        }
        if (hideTimer != null) {
            hideTimer.stop();
        }
    }

    /**
     * 칠판과 교수님, 주인공 책상을 그리는 장면 컴포넌트.
     */
    private class ClassroomScene extends JComponent {

        /** {@inheritDoc} */
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();

            // 벽, 칠판
            g2.setColor(new Color(236, 228, 206));
            g2.fillRect(0, 0, w, h);
            int bx = (int) (w * 0.05);
            int by = (int) (h * 0.04);
            int bw = (int) (w * 0.90);
            int bh = (int) (h * 0.56);
            g2.setColor(new Color(139, 94, 60));
            g2.fillRoundRect(bx, by, bw, bh, 16, 16);
            g2.setColor(new Color(34, 78, 58));
            g2.fillRoundRect(bx + 8, by + 8, bw - 16, bh - 16, 12, 12);
            g2.setColor(new Color(215, 230, 215));
            g2.setFont(baseFont(Font.PLAIN, 13));
            g2.drawString("출석 체크 · 전대 강의실", bx + 20, by + 28);

            // 교수님
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 44));
            drawCentered(g2, PROFESSOR_EMOJI, bx + 50, by + bh - 52);
            g2.setColor(new Color(215, 230, 215));
            g2.setFont(baseFont(Font.PLAIN, 12));
            drawCentered(g2, "교수님", bx + 50, by + bh - 22);

            // 말풍선 또는 대기 문구
            if (callActive) {
                int bubbleW = (int) (bw * 0.46);
                int bubbleH = (int) (bh * 0.58);
                int bubbleX = bx + (bw - bubbleW) / 2;
                int bubbleY = by + (int) (bh * 0.16);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(bubbleX, bubbleY, bubbleW, bubbleH, 24, 24);
                int[] tailX = {bubbleX + 6, bubbleX - 26, bubbleX + 22};
                int[] tailY = {bubbleY + bubbleH / 2, bubbleY + bubbleH / 2 + 22, bubbleY + bubbleH - 18};
                g2.fillPolygon(tailX, tailY, tailX.length);
                g2.setColor(DARK_TEXT);
                g2.setFont(baseFont(Font.PLAIN, 13));
                drawCentered(g2, "교수님 호명", bubbleX + bubbleW / 2, bubbleY + 22);
                g2.setFont(baseFont(Font.BOLD, 44));
                drawCentered(g2, callName + "!", bubbleX + bubbleW / 2, bubbleY + bubbleH / 2 + 12);
            } else {
                g2.setColor(new Color(215, 230, 215));
                g2.setFont(baseFont(Font.PLAIN, 22));
                drawCentered(g2, "...출석부를 넘기는 중...", bx + bw / 2, by + bh / 2);
            }

            // 바닥, 주인공 책상
            int floorY = (int) (h * 0.66);
            g2.setColor(new Color(196, 166, 124));
            g2.fillRect(0, floorY, w, h - floorY);
            int deskW = (int) (w * 0.34);
            int deskH = (int) (h * 0.18);
            int deskX = (w - deskW) / 2;
            int deskY = (int) (h * 0.80);
            g2.setColor(new Color(150, 105, 70));
            g2.fillRoundRect(deskX, deskY, deskW, deskH, 14, 14);
            g2.setColor(new Color(30, 50, 100));
            g2.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 38));
            drawCentered(g2, HERO_EMOJI, w / 2, deskY - 18);
            g2.setColor(Color.WHITE);
            g2.fillRoundRect(w / 2 - 52, deskY + deskH / 2 - 12, 104, 24, 8, 8);
            g2.setColor(DARK_TEXT);
            g2.setFont(baseFont(Font.BOLD, 14));
            drawCentered(g2, REAL_NAME + " (나)", w / 2, deskY + deskH / 2);

            // 결과 문구
            if (message != null) {
                g2.setColor(messageGood ? new Color(20, 120, 50) : new Color(190, 40, 40));
                g2.setFont(baseFont(Font.BOLD, 17));
                drawCentered(g2, message, w / 2, (int) (h * 0.63));
            }
            g2.dispose();
        }

        /**
         * 글자를 지정한 점을 중심으로 그린다.
         *
         * @param g2   그래픽스
         * @param text 그릴 글자
         * @param cx   중심 x
         * @param cy   중심 y
         */
        private void drawCentered(Graphics2D g2, String text, int cx, int cy) {
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(text, cx - fm.stringWidth(text) / 2, cy + (fm.getAscent() - fm.getDescent()) / 2);
        }
    }
}
