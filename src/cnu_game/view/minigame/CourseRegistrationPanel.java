// ===== cnu_game/view/minigame/CourseRegistrationPanel.java =====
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
 * 수강신청 대전 미니게임.
 * <p>수강신청 사이트 화면 뒤에서 오픈 카운트다운이 흐른다. 카운트다운이 0이 되는 순간
 * [수강신청]을 누르면 1점. 허용 오차는 {@link GameConfig#getCourseClickToleranceMillis()}이며,
 * 너무 일찍 누르면 서버 오류, 늦으면 마감이다. 라운드마다 여석 1석인 과목이 바뀐다.</p>
 */
public class CourseRegistrationPanel extends AbstractMinigamePanel {

    /** 라운드 시작부터 오픈까지의 카운트다운 시간(ms). UI 연출용 값. */
    private static final int COUNTDOWN_MILLIS = 2000;

    /** 라운드가 끝나고 다음 라운드가 시작되기까지의 간격(ms). UI 연출용 값. */
    private static final int ROUND_GAP_MILLIS = 600;

    /** 화면 갱신·마감 확인 주기(ms). UI 연출용 값. */
    private static final int TICK_MILLIS = 30;

    /** 1초의 밀리초 수. */
    private static final double MILLIS_PER_SECOND = 1000.0;

    /** 한 번에 오르내리는 점수. */
    private static final int POINT = 1;

    /** 화면에 표시하는 과목 목록(학수번호, 과목명, 학점). UI 문구. */
    private static final String[][] COURSES = {
            {"CSE201", "자료구조", "3"},
            {"CSE301", "운영체제", "3"},
            {"CSE305", "알고리즘", "3"},
            {"CSE310", "데이터베이스", "3"}
    };

    /** 수강신청 사이트 화면 컴포넌트. */
    private SiteScene scene;

    /** 화면 갱신과 마감 확인을 하는 타이머. */
    private Timer tickTimer;

    /** 다음 라운드를 예약하는 타이머. */
    private Timer roundTimer;

    /** 플레이 중인지 여부. */
    private boolean playing;

    /** 라운드가 진행 중인지 여부. */
    private boolean roundActive;

    /** 이번 라운드에서 이미 버튼을 눌렀는지 여부. */
    private boolean attempted;

    /** 서버가 열리는 시각(ms). */
    private long openAtMillis;

    /** 여석이 1석인 과목의 줄 번호. */
    private int targetRow;

    /** 화면에 표시할 결과 문구. */
    private String message;

    /** 결과 문구가 좋은 결과인지 여부. */
    private boolean messageGood;

    /** 무작위 생성기. */
    private final Random random = new Random();

    /**
     * 수강신청 패널을 생성한다.
     *
     * @param controller 미니게임 컨트롤러
     */
    public CourseRegistrationPanel(MinigameController controller) {
        super(controller, MinigameType.COURSE_REGISTRATION);
    }

    /** {@inheritDoc} */
    @Override
    protected String getGameTitle() {
        return "수강신청 대전";
    }

    /** {@inheritDoc} */
    @Override
    protected String getRuleText() {
        return "수강신청 서버 오픈 카운트다운이 0이 되는 순간 [수강신청]을 누르세요!\n"
                + "노란 줄 과목은 여석이 단 1석입니다.\n"
                + "너무 일찍 누르면 서버 오류, 늦으면 마감! (허용 오차 ±"
                + GameConfig.getCourseClickToleranceMillis() + "ms)\n"
                + "라운드마다 여석이 남은 과목이 바뀝니다.";
    }

    /** {@inheritDoc} */
    @Override
    protected JComponent createPlayComponent() {
        JPanel root = new JPanel(new BorderLayout(0, 10));
        root.setOpaque(false);

        scene = new SiteScene();
        root.add(scene, BorderLayout.CENTER);

        RoundedButton applyButton = new RoundedButton("수강신청");
        applyButton.setFont(baseFont(Font.BOLD, 20));
        applyButton.setPreferredSize(new Dimension(130, 50));
        applyButton.addActionListener(e -> onApplyPressed());
        root.add(applyButton, BorderLayout.SOUTH);
        return root;
    }

    /**
     * 새 라운드를 시작한다. 여석 1석 과목을 무작위로 고르고 오픈 시각을 정한다.
     */
    private void startRound() {
        if (!playing) {
            return;
        }
        roundActive = true;
        attempted = false;
        message = null;
        targetRow = random.nextInt(COURSES.length);
        openAtMillis = System.currentTimeMillis() + COUNTDOWN_MILLIS;
        scene.repaint();
    }

    /**
     * 라운드를 끝내고 잠시 후 다음 라운드를 예약한다.
     *
     * @param text 표시할 결과 문구
     * @param good 좋은 결과인지 여부
     */
    private void finishRound(String text, boolean good) {
        roundActive = false;
        message = text;
        messageGood = good;
        if (roundTimer != null) {
            roundTimer.stop();
        }
        roundTimer = new Timer(ROUND_GAP_MILLIS, e -> startRound());
        roundTimer.setRepeats(false);
        roundTimer.start();
    }

    /**
     * [수강신청] 버튼 클릭을 판정한다. 라운드당 한 번만 인정한다.
     */
    private void onApplyPressed() {
        if (!playing || !roundActive || attempted) {
            return;
        }
        attempted = true;
        long diff = System.currentTimeMillis() - openAtMillis;
        long tolerance = GameConfig.getCourseClickToleranceMillis();
        if (diff < -tolerance) {
            finishRound("서버 오픈 전! 너무 일찍 눌렀다 (" + (-diff) + "ms 빠름)", false);
        } else if (diff <= tolerance) {
            addScore(POINT);
            finishRound("수강신청 성공! (오차 " + diff + "ms)", true);
        } else {
            finishRound("마감! 너무 늦었다 (" + diff + "ms 늦음)", false);
        }
        scene.repaint();
    }

    /**
     * 타이머 한 틱마다 화면을 갱신하고, 누르지 않은 채 마감 시각이 지났는지 확인한다.
     */
    private void onTick() {
        if (!playing) {
            return;
        }
        if (roundActive && !attempted
                && System.currentTimeMillis() > openAtMillis + GameConfig.getCourseClickToleranceMillis()) {
            finishRound("마감! 여석이 사라졌다...", false);
        }
        scene.repaint();
    }

    /** {@inheritDoc} */
    @Override
    protected void onPlayStart() {
        stopTimers();
        playing = true;
        message = null;
        tickTimer = new Timer(TICK_MILLIS, e -> onTick());
        tickTimer.start();
        startRound();
    }

    /** {@inheritDoc} */
    @Override
    protected void onPlayEnd() {
        playing = false;
        roundActive = false;
        stopTimers();
    }

    /**
     * 진행 중인 타이머를 모두 멈춘다.
     */
    private void stopTimers() {
        if (tickTimer != null) {
            tickTimer.stop();
        }
        if (roundTimer != null) {
            roundTimer.stop();
        }
    }

    /**
     * 수강신청 사이트 화면을 그리는 장면 컴포넌트.
     */
    private class SiteScene extends JComponent {

        /** {@inheritDoc} */
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();

            g2.setColor(new Color(225, 228, 232));
            g2.fillRect(0, 0, w, h);

            // 브라우저 제목 줄
            g2.setColor(new Color(60, 64, 70));
            g2.fillRect(0, 0, w, 26);
            Color[] dots = {new Color(235, 95, 90), new Color(245, 190, 60), new Color(95, 200, 95)};
            for (int i = 0; i < dots.length; i++) {
                g2.setColor(dots[i]);
                g2.fillOval(10 + i * 18, 8, 11, 11);
            }
            g2.setColor(new Color(220, 220, 225));
            g2.setFont(baseFont(Font.PLAIN, 12));
            g2.drawString("전대 수강신청 - 브라우저", 74, 18);

            // 주소 줄
            g2.setColor(new Color(240, 242, 245));
            g2.fillRect(0, 26, w, 30);
            g2.setColor(Color.WHITE);
            g2.fillRoundRect(12, 31, w - 24, 20, 12, 12);
            g2.setColor(new Color(110, 115, 125));
            g2.drawString("전대 종합정보시스템 > 수강신청 > 2학기 수강신청", 22, 46);

            // 학교 배너
            g2.setColor(BUTTON_COLOR);
            g2.fillRect(0, 56, w, 38);
            g2.setColor(Color.WHITE);
            g2.setFont(baseFont(Font.BOLD, 18));
            g2.drawString("CNU 수강신청", 16, 81);

            // 카운트다운
            drawCountdown(g2, w);

            // 과목 표
            int tableTop = 160;
            drawTable(g2, w, tableTop);

            // 결과 문구
            if (message != null) {
                g2.setColor(messageGood ? new Color(20, 120, 50) : new Color(190, 40, 40));
                g2.setFont(baseFont(Font.BOLD, 18));
                drawCentered(g2, message, w / 2, tableTop + 28 + COURSES.length * 32 + 24);
            }
            g2.dispose();
        }

        /**
         * 오픈 카운트다운 문구를 그린다.
         *
         * @param g2 그래픽스
         * @param w  화면 너비
         */
        private void drawCountdown(Graphics2D g2, int w) {
            String text;
            Color color;
            if (roundActive) {
                long remain = openAtMillis - System.currentTimeMillis();
                if (remain > 0) {
                    text = String.format("오픈까지 %.1f초", remain / MILLIS_PER_SECOND);
                    color = DARK_TEXT;
                } else {
                    text = "지금! 수강신청!";
                    color = new Color(210, 40, 40);
                }
            } else {
                text = "다음 신청 준비 중...";
                color = new Color(130, 135, 145);
            }
            g2.setColor(color);
            g2.setFont(baseFont(Font.BOLD, 32));
            drawCentered(g2, text, w / 2, 125);
        }

        /**
         * 과목 표를 그린다. 여석이 1석인 과목은 노란색으로 강조한다.
         *
         * @param g2       그래픽스
         * @param w        화면 너비
         * @param tableTop 표의 위쪽 y좌표
         */
        private void drawTable(Graphics2D g2, int w, int tableTop) {
            int codeX = (int) (w * 0.05);
            int nameX = (int) (w * 0.24);
            int creditX = (int) (w * 0.58);
            int seatX = (int) (w * 0.76);

            g2.setColor(new Color(40, 90, 70));
            g2.fillRect(0, tableTop, w, 28);
            g2.setColor(Color.WHITE);
            g2.setFont(baseFont(Font.BOLD, 13));
            g2.drawString("학수번호", codeX, tableTop + 19);
            g2.drawString("과목명", nameX, tableTop + 19);
            g2.drawString("학점", creditX, tableTop + 19);
            g2.drawString("여석", seatX, tableTop + 19);

            for (int i = 0; i < COURSES.length; i++) {
                int rowY = tableTop + 28 + i * 32;
                boolean isTarget = (i == targetRow);
                g2.setColor(isTarget ? new Color(255, 240, 170)
                        : (i % 2 == 0 ? Color.WHITE : new Color(244, 246, 248)));
                g2.fillRect(0, rowY, w, 32);
                g2.setColor(new Color(210, 214, 220));
                g2.drawLine(0, rowY + 31, w, rowY + 31);

                g2.setColor(DARK_TEXT);
                g2.setFont(baseFont(isTarget ? Font.BOLD : Font.PLAIN, 14));
                g2.drawString(COURSES[i][0], codeX, rowY + 21);
                g2.drawString(COURSES[i][1], nameX, rowY + 21);
                g2.drawString(COURSES[i][2], creditX, rowY + 21);
                g2.setColor(isTarget ? new Color(210, 40, 40) : new Color(150, 155, 165));
                g2.drawString(isTarget ? "1 (신청 가능)" : "0 (마감)", seatX, rowY + 21);
            }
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