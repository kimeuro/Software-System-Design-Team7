// ===== cnu_game/view/minigame/SeatGrabPanel.java =====
package cnu_game.view.minigame;

import java.awt.BorderLayout;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Random;

import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.Timer;

import cnu_game.common.MinigameType;
import cnu_game.controller.MinigameController;

/**
 * 중도 자리 잡기 미니게임.
 * <p>전대 중앙도서관 열람실 책상이 늘어서 있고, 빈자리가 잠깐씩 나타난다.
 * 다른 학생이 앉기 전에 빈자리를 클릭하면 1점. 이미 앉은 자리를 누르면 -1점.</p>
 */
public class SeatGrabPanel extends AbstractMinigamePanel {

    /** 좌석 격자의 열 수. UI 배치값. */
    private static final int GRID_COLS = 4;

    /** 좌석 격자의 행 수. UI 배치값. */
    private static final int GRID_ROWS = 3;

    /** 전체 좌석 수. */
    private static final int SEAT_COUNT = GRID_COLS * GRID_ROWS;

    /** 장면 위쪽 제목 띠의 높이(px). UI 배치값. */
    private static final int HEADER_HEIGHT = 32;

    /** 빈자리가 유지되는 시간(ms). 짧을수록 어렵다. UI 연출용 값. */
    private static final int SEAT_VISIBLE_MILLIS = 700;

    /** 자리를 잡은 뒤 다음 빈자리가 나타나기까지의 시간(ms). UI 연출용 값. */
    private static final int NEXT_SEAT_DELAY_MILLIS = 200;

    /** 한 번에 오르내리는 점수. */
    private static final int POINT = 1;

    /** 빈자리 문구. UI 문구. */
    private static final String EMPTY_SEAT_TEXT = "빈자리!";

    /** 학생 이모지들(🧑 👩 👨 😴). 유니코드 이스케이프로 표기. */
    private static final String[] FACES = {
            "\uD83E\uDDD1", "\uD83D\uDC69", "\uD83D\uDC68", "\uD83D\uDE34"
    };

    /** 책 이모지(📖). 유니코드 이스케이프로 표기. */
    private static final String BOOK_EMOJI = "\uD83D\uDCD6";

    /** 열람실 장면 컴포넌트. */
    private LibraryScene scene;

    /** 좌석별 학생 이모지. */
    private String[] seatFaces;

    /** 현재 빈자리 번호. -1이면 빈자리 없음. */
    private int targetIndex;

    /** 직전에 빈자리였던 번호. 같은 자리가 연속으로 나오지 않게 한다. */
    private int lastTargetIndex;

    /** 현재 빈자리가 나타난 시각(ms). */
    private long openedAtMillis;

    /** 빈자리가 다른 학생에게 넘어가는 시점을 재는 타이머. */
    private Timer expireTimer;

    /** 다음 빈자리를 예약하는 타이머. */
    private Timer gapTimer;

    /** 시간 막대를 갱신하는 화면 갱신 타이머. */
    private Timer frameTimer;

    /** 플레이 중인지 여부. */
    private boolean playing;

    /** 장면에 표시할 결과 문구. */
    private String message;

    /** 결과 문구가 좋은 결과인지 여부. */
    private boolean messageGood;

    /** 이 패널이 센 현재 점수(0 아래로 내려가지 않게 감점하기 위함). */
    private int ownScore;

    /** 무작위 생성기. */
    private final Random random = new Random();

    /**
     * 자리잡기 패널을 생성한다.
     *
     * @param controller 미니게임 컨트롤러
     */
    public SeatGrabPanel(MinigameController controller) {
        super(controller, MinigameType.SEAT_GRAB);
    }

    /** {@inheritDoc} */
    @Override
    protected String getGameTitle() {
        return "중도 자리 잡기";
    }

    /** {@inheritDoc} */
    @Override
    protected String getRuleText() {
        return "전대 중앙도서관 열람실에 빈자리가 잠깐씩 나타납니다.\n"
                + "초록색 '빈자리!'를 다른 학생이 앉기 전에 클릭하면 1점.\n"
                + "이미 학생이 앉은 자리를 누르면 -1점입니다.";
    }

    /** {@inheritDoc} */
    @Override
    protected JComponent createPlayComponent() {
        seatFaces = new String[SEAT_COUNT];
        for (int i = 0; i < SEAT_COUNT; i++) {
            seatFaces[i] = FACES[i % FACES.length];
        }
        targetIndex = -1;
        scene = new LibraryScene();
        JPanel root = new JPanel(new BorderLayout());
        root.setOpaque(false);
        root.add(scene, BorderLayout.CENTER);
        return root;
    }

    /**
     * 빈자리 하나를 새로 연다. 직전과 다른 자리를 고른다.
     */
    private void openRandomSeat() {
        if (!playing) {
            return;
        }
        int next;
        do {
            next = random.nextInt(SEAT_COUNT);
        } while (next == lastTargetIndex);
        targetIndex = next;
        lastTargetIndex = next;
        openedAtMillis = System.currentTimeMillis();
        expireTimer = new Timer(SEAT_VISIBLE_MILLIS, e -> onSeatTaken());
        expireTimer.setRepeats(false);
        expireTimer.start();
        scene.repaint();
    }

    /**
     * 제한 시간 안에 클릭하지 못해 다른 학생이 앉았을 때 처리한다.
     */
    private void onSeatTaken() {
        targetIndex = -1;
        message = "다른 학생이 먼저 앉았다...";
        messageGood = false;
        scheduleOpen();
        scene.repaint();
    }

    /**
     * 잠시 후 다음 빈자리를 열도록 예약한다.
     */
    private void scheduleOpen() {
        gapTimer = new Timer(NEXT_SEAT_DELAY_MILLIS, e -> openRandomSeat());
        gapTimer.setRepeats(false);
        gapTimer.start();
    }

    /**
     * 좌석 클릭을 판정한다.
     *
     * @param index 클릭한 좌석 번호. 좌석이 아니면 -1
     */
    private void onSeatClicked(int index) {
        if (!playing || index < 0) {
            return;
        }
        if (index == targetIndex) {
            if (expireTimer != null) {
                expireTimer.stop();
            }
            targetIndex = -1;
            ownScore += POINT;
            addScore(POINT);
            message = "자리 확보!";
            messageGood = true;
            scheduleOpen();
        } else {
            if (ownScore > 0) {
                ownScore -= POINT;
                addScore(-POINT);
            }
            message = "이미 다른 학생이 앉아 있다!";
            messageGood = false;
        }
        scene.repaint();
    }

    /** {@inheritDoc} */
    @Override
    protected void onPlayStart() {
        stopTimers();
        playing = true;
        ownScore = 0;
        targetIndex = -1;
        lastTargetIndex = -1;
        message = null;
        frameTimer = new Timer(30, e -> scene.repaint());
        frameTimer.start();
        openRandomSeat();
    }

    /** {@inheritDoc} */
    @Override
    protected void onPlayEnd() {
        playing = false;
        targetIndex = -1;
        stopTimers();
    }

    /**
     * 진행 중인 타이머를 모두 멈춘다.
     */
    private void stopTimers() {
        if (expireTimer != null) {
            expireTimer.stop();
        }
        if (gapTimer != null) {
            gapTimer.stop();
        }
        if (frameTimer != null) {
            frameTimer.stop();
        }
    }

    /**
     * 열람실 책상과 의자를 그리고 클릭을 받는 장면 컴포넌트.
     */
    private class LibraryScene extends JComponent {

        /** 열람실 장면을 만들고 마우스 클릭을 연결한다. */
        LibraryScene() {
            addMouseListener(new MouseAdapter() {
                /** {@inheritDoc} */
                @Override
                public void mousePressed(MouseEvent e) {
                    onSeatClicked(seatIndexAt(e.getX(), e.getY()));
                }
            });
        }

        /**
         * 화면 좌표에 해당하는 좌석 번호를 구한다.
         *
         * @param x 클릭 x좌표
         * @param y 클릭 y좌표
         * @return 좌석 번호. 좌석 영역 밖이면 -1
         */
        private int seatIndexAt(int x, int y) {
            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= HEADER_HEIGHT || y < HEADER_HEIGHT) {
                return -1;
            }
            int col = Math.min(GRID_COLS - 1, x * GRID_COLS / w);
            int row = Math.min(GRID_ROWS - 1, (y - HEADER_HEIGHT) * GRID_ROWS / (h - HEADER_HEIGHT));
            return row * GRID_COLS + col;
        }

        /** {@inheritDoc} */
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();

            // 마룻바닥
            g2.setColor(new Color(205, 176, 134));
            g2.fillRect(0, 0, w, h);
            g2.setColor(new Color(190, 160, 118));
            for (int y = HEADER_HEIGHT; y < h; y += 24) {
                g2.drawLine(0, y, w, y);
            }

            // 위쪽 제목 띠(책장)
            g2.setColor(new Color(110, 76, 48));
            g2.fillRect(0, 0, w, HEADER_HEIGHT);
            g2.setColor(Color.WHITE);
            g2.setFont(baseFont(Font.BOLD, 14));
            String header = (message != null) ? message : "전대 중앙도서관 열람실";
            if (message != null) {
                g2.setColor(messageGood ? new Color(160, 240, 170) : new Color(255, 170, 160));
            }
            drawCentered(g2, header, w / 2, HEADER_HEIGHT / 2);

            int cw = w / GRID_COLS;
            int ch = (h - HEADER_HEIGHT) / GRID_ROWS;
            long now = System.currentTimeMillis();
            for (int i = 0; i < SEAT_COUNT; i++) {
                drawSeat(g2, i, (i % GRID_COLS) * cw, HEADER_HEIGHT + (i / GRID_COLS) * ch, cw, ch, now);
            }
            g2.dispose();
        }

        /**
         * 좌석 하나(책상 + 의자 + 학생)를 그린다.
         *
         * @param g2    그래픽스
         * @param index 좌석 번호
         * @param cx    칸 왼쪽 x
         * @param cy    칸 위쪽 y
         * @param cw    칸 너비
         * @param ch    칸 높이
         * @param now   현재 시각(ms)
         */
        private void drawSeat(Graphics2D g2, int index, int cx, int cy, int cw, int ch, long now) {
            boolean isTarget = (index == targetIndex);

            // 책상
            int deskX = cx + 12;
            int deskY = cy + 8;
            int deskW = cw - 24;
            int deskH = (int) (ch * 0.42);
            g2.setColor(new Color(150, 104, 66));
            g2.fillRoundRect(deskX, deskY, deskW, deskH, 10, 10);
            g2.setColor(new Color(176, 128, 86));
            g2.fillRoundRect(deskX + 4, deskY + 4, deskW - 8, deskH / 2, 8, 8);

            // 의자
            int chairW = (int) (cw * 0.5);
            int chairH = (int) (ch * 0.34);
            int chairX = cx + (cw - chairW) / 2;
            int chairY = deskY + deskH + 6;
            g2.setColor(isTarget ? new Color(70, 200, 100) : new Color(72, 92, 128));
            g2.fillRoundRect(chairX, chairY, chairW, chairH, 12, 12);

            if (isTarget) {
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(3f));
                g2.drawRoundRect(chairX - 3, chairY - 3, chairW + 6, chairH + 6, 14, 14);
                g2.setFont(baseFont(Font.BOLD, 14));
                drawCentered(g2, EMPTY_SEAT_TEXT, chairX + chairW / 2, chairY + chairH / 2);

                double left = 1.0 - (now - openedAtMillis) / (double) SEAT_VISIBLE_MILLIS;
                left = Math.max(0.0, Math.min(1.0, left));
                g2.setColor(new Color(255, 235, 120));
                g2.fillRect(chairX, chairY + chairH + 4, (int) (chairW * left), 5);
            } else {
                g2.setColor(new Color(90, 60, 40));
                g2.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 20));
                drawCentered(g2, BOOK_EMOJI, cx + cw / 2, deskY + deskH / 2);
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 26));
                drawCentered(g2, seatFaces[index], chairX + chairW / 2, chairY + chairH / 2);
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
