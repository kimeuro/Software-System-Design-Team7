// ===== cnu_game/view/minigame/ShuttleBusPanel.java =====
package cnu_game.view.minigame;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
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
 * 셔틀버스 타기 미니게임.
 * <p>전대 정문 앞 도로로 색깔이 다른 버스가 무작위 속도로 달려 온다.
 * 노란색 "전대 셔틀"이 초록색 정류장 구간 안에 있을 때 [탑승!]을 누르면 1점이다.
 * 다른 색 버스를 타면 1점이 깎이고(0점 아래로는 내려가지 않는다),
 * 버스 한 대당 시도는 한 번뿐이다. 정류장 구간의 폭은 실제 판정 범위
 * ({@link GameConfig#getShuttleSuccessRange()})와 같다.</p>
 */
public class ShuttleBusPanel extends AbstractMinigamePanel {

    /** 위치 좌표의 최댓값(왼쪽 끝 0, 오른쪽 끝 이 값). UI 좌표값. */
    private static final double POSITION_MAX = 100.0;

    /** 정류장 중앙의 위치 좌표. UI 좌표값. */
    private static final double STOP_CENTER = 50.0;

    /** 버스가 화면 왼쪽 밖에서 출발하는 위치. UI 연출용 값. */
    private static final double BUS_START_POSITION = -20.0;

    /** 버스가 화면 오른쪽 밖으로 사라지는 위치. UI 연출용 값. */
    private static final double BUS_END_POSITION = 120.0;

    /** 버스 최저 속도(초당 좌표 이동량). UI 연출용 값. */
    private static final double BUS_MIN_SPEED_PER_SEC = 50.0;

    /** 버스 최고 속도(초당 좌표 이동량). UI 연출용 값. */
    private static final double BUS_MAX_SPEED_PER_SEC = 110.0;

    /** 다음 버스가 노란색일 확률(0~1). UI 연출용 값. */
    private static final double YELLOW_BUS_CHANCE = 0.5;

    /** 화면 갱신 주기(ms). UI 연출용 값. */
    private static final int TICK_MILLIS = 16;

    /** 1초의 나노초 수. */
    private static final double NANOS_PER_SECOND = 1_000_000_000.0;

    /** 노란 버스가 BUS_COLORS에서 차지하는 위치. */
    private static final int YELLOW_INDEX = 0;

    /** 버스 색 목록. 0번이 노란색(타야 하는 버스). UI 연출용 값. */
    private static final Color[] BUS_COLORS = {
            new Color(250, 200, 30), new Color(215, 60, 55), new Color(55, 105, 200),
            new Color(60, 160, 90), new Color(140, 85, 185)
    };

    /** 버스 옆면에 적는 노선 이름. BUS_COLORS와 같은 순서. UI 문구. */
    private static final String[] BUS_LABELS = {"전대 셔틀", "급행", "시내", "마을", "공항"};

    /** 배경 건물 이름. UI 문구. */
    private static final String[] BUILDING_NAMES = {"공대", "도서관", "정문", "인문대", "학생회관"};

    /** 배경 건물 색. UI 연출용 값. */
    private static final Color[] BUILDING_COLORS = {
            new Color(196, 188, 170), new Color(176, 170, 160), new Color(206, 196, 176),
            new Color(184, 180, 168), new Color(200, 190, 172)
    };

    /** 도로 장면을 그리는 컴포넌트. */
    private RoadScene scene;

    /** 버스를 움직이는 타이머. */
    private Timer busTimer;

    /** 현재 버스 위치 좌표. */
    private double busPosition;

    /** 이번 버스의 속도(초당 좌표 이동량). 버스가 새로 출발할 때마다 무작위로 정한다. */
    private double busSpeed;

    /** 이번 버스의 색 번호(BUS_COLORS의 위치). */
    private int busColorIndex;

    /** 직전 갱신 시각(나노초). */
    private long lastTickNanos;

    /** 이번 버스에서 이미 탑승 버튼을 눌렀는지 여부. */
    private boolean attemptedThisPass;

    /** 플레이 중인지 여부. */
    private boolean playing;

    /** 이 게임에서 지금까지 얻은 점수. 감점이 0점 아래로 내려가지 않게 따로 센다. */
    private int currentScore;

    /** 화면 상단에 표시할 결과 문구. null이면 표시하지 않는다. */
    private String message;

    /** 결과 문구가 성공 문구인지 여부. */
    private boolean messageGood;

    /** 버스 속도와 색을 정하는 무작위 생성기. */
    private final Random random = new Random();

    /**
     * 셔틀버스 패널을 생성한다.
     *
     * @param controller 미니게임 컨트롤러
     */
    public ShuttleBusPanel(MinigameController controller) {
        super(controller, MinigameType.SHUTTLE_BUS);
    }

    /** {@inheritDoc} */
    @Override
    protected String getGameTitle() {
        return "셔틀버스 타기";
    }

    /** {@inheritDoc} */
    @Override
    protected String getRuleText() {
        return "전대 정문 정류장으로 색깔이 다른 버스들이 들어옵니다.\n"
                + "타야 하는 버스는 노란색 '전대 셔틀'뿐입니다!\n"
                + "노란 버스가 초록색 정류장 구간 안에 있을 때 [탑승!]을 누르면 1점.\n"
                + "다른 색 버스를 타면 -1점입니다. 노란 버스를 놓치면 점수는 오르지 않습니다.\n"
                + "버스마다 속도가 다르고, 버스 한 대당 기회는 딱 한 번입니다.";
    }

    /** {@inheritDoc} */
    @Override
    protected JComponent createPlayComponent() {
        JPanel root = new JPanel(new BorderLayout(0, 10));
        root.setOpaque(false);

        scene = new RoadScene();
        root.add(scene, BorderLayout.CENTER);

        RoundedButton rideButton = new RoundedButton("탑승!");
        rideButton.setFont(baseFont(Font.BOLD, 20));
        rideButton.setPreferredSize(new Dimension(130, 50));
        rideButton.addActionListener(e -> onRidePressed());
        root.add(rideButton, BorderLayout.SOUTH);
        return root;
    }

    /**
     * 버스가 정류장 구간 안에 있는지 확인한다.
     *
     * @return 구간 안이면 true
     */
    private boolean isInStopZone() {
        return Math.abs(busPosition - STOP_CENTER) <= GameConfig.getShuttleSuccessRange();
    }

    /**
     * 탑승 버튼 클릭을 판정한다. 버스 한 대당 한 번만 인정한다.
     * 노란 버스를 정류장 구간에서 탔을 때만 1점, 다른 색 버스를 타면 -1점이다.
     */
    private void onRidePressed() {
        if (!playing || attemptedThisPass) {
            return;
        }
        attemptedThisPass = true;
        if (busColorIndex != YELLOW_INDEX) {
            boolean penalized = currentScore > 0;
            if (penalized) {
                currentScore--;
                addScore(-1);
            }
            message = penalized ? "노란 버스가 아니다! 잘못 탔다 (-1)" : "노란 버스가 아니다! 잘못 탔다";
            messageGood = false;
        } else if (isInStopZone()) {
            currentScore++;
            addScore(1);
            message = "탑승 성공!";
            messageGood = true;
        } else {
            message = "버스를 놓쳤다...";
            messageGood = false;
        }
        scene.repaint();
    }

    /**
     * 다음 버스의 속도와 색을 무작위로 정한다.
     * 속도는 최저~최고 사이 값이고, 노란색은 일정 확률로 나온다.
     */
    private void pickNextBus() {
        busSpeed = BUS_MIN_SPEED_PER_SEC
                + random.nextDouble() * (BUS_MAX_SPEED_PER_SEC - BUS_MIN_SPEED_PER_SEC);
        if (random.nextDouble() < YELLOW_BUS_CHANCE) {
            busColorIndex = YELLOW_INDEX;
        } else {
            busColorIndex = 1 + random.nextInt(BUS_COLORS.length - 1);
        }
    }

    /**
     * 타이머 한 틱마다 버스를 움직인다. 화면 밖으로 나가면 새 버스가 출발한다.
     */
    private void onTick() {
        long now = System.nanoTime();
        double deltaSec = (now - lastTickNanos) / NANOS_PER_SECOND;
        lastTickNanos = now;
        busPosition += busSpeed * deltaSec;
        if (busPosition > BUS_END_POSITION) {
            busPosition = BUS_START_POSITION;
            attemptedThisPass = false;
            message = null;
            pickNextBus();
        }
        scene.repaint();
    }

    /** {@inheritDoc} */
    @Override
    protected void onPlayStart() {
        if (busTimer != null) {
            busTimer.stop();
        }
        playing = true;
        currentScore = 0;
        busPosition = BUS_START_POSITION;
        pickNextBus();
        attemptedThisPass = false;
        message = null;
        lastTickNanos = System.nanoTime();
        busTimer = new Timer(TICK_MILLIS, e -> onTick());
        busTimer.start();
    }

    /** {@inheritDoc} */
    @Override
    protected void onPlayEnd() {
        playing = false;
        if (busTimer != null) {
            busTimer.stop();
        }
    }

    /**
     * 도로·정류장·버스를 직접 그리는 장면 컴포넌트.
     */
    private class RoadScene extends JComponent {

        /** {@inheritDoc} */
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            int roadTop = (int) (h * 0.58);
            int roadBottom = (int) (h * 0.90);

            // 하늘 + 배경 건물
            g2.setPaint(new GradientPaint(0, 0, new Color(150, 205, 240),
                    0, roadTop, new Color(225, 242, 250)));
            g2.fillRect(0, 0, w, roadTop);
            drawBuildings(g2, w, roadTop);

            // 인도, 도로, 잔디
            g2.setColor(new Color(205, 200, 185));
            g2.fillRect(0, roadTop - 10, w, 10);
            g2.setColor(new Color(72, 74, 80));
            g2.fillRect(0, roadTop, w, roadBottom - roadTop);
            g2.setColor(new Color(112, 172, 100));
            g2.fillRect(0, roadBottom, w, h - roadBottom);

            // 차선
            g2.setColor(Color.WHITE);
            int laneY = (roadTop + roadBottom) / 2 - 2;
            for (int x = 0; x < w; x += 44) {
                g2.fillRect(x, laneY, 24, 4);
            }

            // 정류장 구간(판정 범위와 같은 폭)
            double range = GameConfig.getShuttleSuccessRange();
            int zoneLeft = (int) ((STOP_CENTER - range) / POSITION_MAX * w);
            int zoneRight = (int) ((STOP_CENTER + range) / POSITION_MAX * w);
            g2.setColor(isInStopZone() ? new Color(90, 230, 120, 170) : new Color(70, 200, 100, 110));
            g2.fillRect(zoneLeft, roadTop, zoneRight - zoneLeft, roadBottom - roadTop);
            g2.setColor(new Color(30, 150, 70));
            g2.setStroke(new BasicStroke(3f));
            g2.drawRect(zoneLeft, roadTop, zoneRight - zoneLeft, roadBottom - roadTop);
            g2.setColor(new Color(20, 90, 45));
            g2.setFont(baseFont(Font.BOLD, 14));
            int stopCx = (zoneLeft + zoneRight) / 2;
            drawCentered(g2, "정류장", stopCx, (roadBottom + h) / 2);

            // 정류장 표지판
            g2.setColor(new Color(90, 90, 90));
            g2.setStroke(new BasicStroke(4f));
            g2.drawLine(stopCx, roadTop - 56, stopCx, roadTop - 8);
            g2.setColor(new Color(30, 100, 200));
            g2.fillRoundRect(stopCx - 46, roadTop - 84, 92, 28, 10, 10);
            g2.setColor(Color.WHITE);
            g2.setFont(baseFont(Font.BOLD, 13));
            drawCentered(g2, "전대 정문", stopCx, roadTop - 70);

            // 버스
            drawBus(g2, w, roadTop, roadBottom);

            // 안내 배너와 결과 문구
            drawBanner(g2, w);
            if (message != null) {
                g2.setFont(baseFont(Font.BOLD, 18));
                g2.setColor(messageGood ? new Color(20, 120, 50) : new Color(190, 40, 40));
                drawCentered(g2, message, w / 2, 62);
            }
            g2.dispose();
        }

        /**
         * 배경의 전대 건물들을 그린다.
         *
         * @param g2      그래픽스
         * @param w       화면 너비
         * @param roadTop 도로 윗면의 y좌표
         */
        private void drawBuildings(Graphics2D g2, int w, int roadTop) {
            int count = BUILDING_NAMES.length;
            int slotW = w / count;
            for (int i = 0; i < count; i++) {
                int bh = (int) (roadTop * (0.40 + 0.07 * (i % 3)));
                int bx = i * slotW + 6;
                int bw = slotW - 12;
                int by = roadTop - 10 - bh;
                g2.setColor(BUILDING_COLORS[i]);
                g2.fillRect(bx, by, bw, bh);
                g2.setColor(new Color(150, 190, 215));
                for (int wy = by + 10; wy + 12 < by + bh - 8; wy += 22) {
                    for (int wx = bx + 10; wx + 12 < bx + bw - 10; wx += 22) {
                        g2.fillRect(wx, wy, 12, 12);
                    }
                }
                g2.setColor(DARK_TEXT);
                g2.setFont(baseFont(Font.BOLD, 12));
                drawCentered(g2, BUILDING_NAMES[i], bx + bw / 2, by - 8);
            }
        }

        /**
         * 현재 버스를 그린다. 색과 노선 이름은 이번 버스의 값을 따른다.
         *
         * @param g2         그래픽스
         * @param w          화면 너비
         * @param roadTop    도로 윗면의 y좌표
         * @param roadBottom 도로 아랫면의 y좌표
         */
        private void drawBus(Graphics2D g2, int w, int roadTop, int roadBottom) {
            int roadH = roadBottom - roadTop;
            int busW = Math.max(110, w / 5);
            int busH = (int) (roadH * 0.78);
            int cx = (int) (busPosition / POSITION_MAX * w);
            int x = cx - busW / 2;
            int y = roadTop + (roadH - busH) / 2 - 2;
            Color body = BUS_COLORS[busColorIndex];

            // 차체
            g2.setColor(body);
            g2.fillRoundRect(x, y, busW, busH, 16, 16);
            g2.setColor(body.darker().darker());
            g2.setStroke(new BasicStroke(2f));
            g2.drawRoundRect(x, y, busW, busH, 16, 16);

            // 창문(오른쪽 끝은 앞유리)
            int winGap = 6;
            int winCount = 4;
            int winY = y + busH / 8;
            int winH = busH / 3;
            int winW = (busW * 4 / 5 - 8 - winGap * (winCount - 1)) / winCount;
            g2.setColor(new Color(200, 230, 245));
            for (int i = 0; i < winCount; i++) {
                g2.fillRoundRect(x + 8 + i * (winW + winGap), winY, winW, winH, 6, 6);
            }
            g2.fillRoundRect(x + busW - busW / 5, winY, busW / 5 - 8, winH + busH / 8, 6, 6);

            // 노선 이름
            g2.setColor(busColorIndex == YELLOW_INDEX ? DARK_TEXT : Color.WHITE);
            g2.setFont(baseFont(Font.BOLD, 13));
            drawCentered(g2, BUS_LABELS[busColorIndex], x + busW * 2 / 5, y + busH * 7 / 10);

            // 앞 헤드라이트와 바퀴
            g2.setColor(new Color(255, 250, 200));
            g2.fillOval(x + busW - 9, y + busH * 3 / 5, 7, 9);
            int wheelD = busH / 4;
            int wheelY = y + busH - wheelD / 2;
            g2.setColor(new Color(30, 30, 30));
            g2.fillOval(x + busW / 5, wheelY, wheelD, wheelD);
            g2.fillOval(x + busW * 3 / 5, wheelY, wheelD, wheelD);
            g2.setColor(new Color(170, 170, 170));
            int hubD = Math.max(4, wheelD / 3);
            g2.fillOval(x + busW / 5 + (wheelD - hubD) / 2, wheelY + (wheelD - hubD) / 2, hubD, hubD);
            g2.fillOval(x + busW * 3 / 5 + (wheelD - hubD) / 2, wheelY + (wheelD - hubD) / 2, hubD, hubD);
        }

        /**
         * 화면 위쪽에 "노란 셔틀만 탑승!" 안내 배너를 그린다.
         *
         * @param g2 그래픽스
         * @param w  화면 너비
         */
        private void drawBanner(Graphics2D g2, int w) {
            String text = "노란 셔틀만 탑승!";
            g2.setFont(baseFont(Font.BOLD, 15));
            FontMetrics fm = g2.getFontMetrics();
            int bannerW = fm.stringWidth(text) + 56;
            int bannerX = (w - bannerW) / 2;
            g2.setColor(new Color(255, 255, 255, 220));
            g2.fillRoundRect(bannerX, 8, bannerW, 30, 16, 16);
            g2.setColor(BUS_COLORS[YELLOW_INDEX]);
            g2.fillRoundRect(bannerX + 10, 14, 24, 18, 6, 6);
            g2.setColor(DARK_TEXT);
            g2.drawString(text, bannerX + 42, 29);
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