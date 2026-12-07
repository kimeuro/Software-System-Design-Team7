// ===== cnu_game/view/minigame/AbstractMinigamePanel.java =====
package cnu_game.view.minigame;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.RenderingHints;

import javax.swing.BorderFactory;
import java.awt.CardLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import javax.swing.Timer;

import cnu_game.common.GameConfig;
import cnu_game.common.MinigameType;
import cnu_game.controller.MinigameController;
import cnu_game.model.minigame.MinigameInput;
import cnu_game.model.minigame.MinigameResult;

/**
 * 미니게임 패널의 공통 골격. (진초록 테마)
 * <p>규칙 안내 → 플레이(제한 시간) → 결과의 3단계를 CardLayout으로 공통화한다.
 * 각 단계는 진초록 배경 중앙의 크림색 둥근 카드로 표시된다.
 * 하위 클래스는 제목, 규칙 설명, 플레이 영역, 플레이 시작·종료 처리만 구현한다.</p>
 *
 * <p>주의: {@link #createPlayComponent()}는 상위 클래스 생성자에서 호출되므로,
 * 하위 클래스는 그 안에서 쓰는 필드를 필드 초기화식 없이 선언하고
 * {@code createPlayComponent()} 내부에서 직접 생성해야 한다.</p>
 */
public abstract class AbstractMinigamePanel extends JPanel {

    /** 바깥 배경색(진초록). */
    static final Color BG_COLOR = new Color(24, 61, 44);

    /** 카드(크림색) 배경색. */
    static final Color PANEL_COLOR = new Color(250, 247, 238);

    /** 카드 테두리색. */
    static final Color PANEL_BORDER = new Color(240, 234, 214);

    /** 밝은 글자색(크림색). */
    static final Color LIGHT_TEXT = new Color(245, 240, 225);

    /** 어두운 글자색(진초록). */
    static final Color DARK_TEXT = new Color(20, 50, 35);

    /** 버튼 배경색(진초록). */
    static final Color BUTTON_COLOR = new Color(16, 77, 50);

    /** 규칙 안내 카드 이름. */
    private static final String CARD_RULE = "RULE";

    /** 플레이 카드 이름. */
    private static final String CARD_PLAY = "PLAY";

    /** 결과 카드 이름. */
    private static final String CARD_RESULT = "RESULT";

    /** 남은 시간 표시 갱신 주기(ms). UI 연출용 값. */
    private static final int TIMER_TICK_MILLIS = 100;

    /** 플레이 종료를 위임할 컨트롤러. */
    protected final MinigameController controller;

    /** 이 패널이 담당하는 미니게임 종류. */
    private final MinigameType type;

    /** 3단계 전환용 카드 레이아웃. */
    private final CardLayout cards;

    /** 남은 시간 표시 라벨. */
    private final JLabel timeLabel;

    /** 현재 점수 표시 라벨. */
    private final JLabel scoreLabel;

    /** 결과 제목(성공/실패) 라벨. */
    private final JLabel resultTitleLabel;

    /** 결과 상세(점수, 스탯 변화) 표시 영역. */
    private final JTextArea resultDetailArea;

    /** 제한 시간 카운트다운 타이머. */
    private Timer countdownTimer;

    /** 남은 플레이 시간(ms). */
    private int remainingMillis;

    /** 현재 점수. */
    private int score;

    /**
     * 공통 골격을 생성한다.
     *
     * @param controller 미니게임 컨트롤러
     * @param type       이 패널이 담당하는 미니게임 종류
     */
    protected AbstractMinigamePanel(MinigameController controller, MinigameType type) {
        this.controller = controller;
        this.type = type;
        this.cards = new CardLayout();
        this.timeLabel = new JLabel("", SwingConstants.CENTER);
        this.scoreLabel = new JLabel("", SwingConstants.CENTER);
        this.resultTitleLabel = new JLabel("", SwingConstants.CENTER);
        this.resultDetailArea = new JTextArea();

        setLayout(cards);
        setBackground(BG_COLOR);
        add(buildRuleCard(), CARD_RULE);
        add(buildPlayCard(), CARD_PLAY);
        add(buildResultCard(), CARD_RESULT);
    }

    /**
     * 이 패널이 담당하는 미니게임 종류를 돌려준다.
     *
     * @return 미니게임 종류
     */
    public MinigameType getType() {
        return type;
    }

    /**
     * 규칙 안내 카드를 만든다. 크림색 둥근 카드에 제목·규칙·성공 보상·버튼을 담는다.
     *
     * @return 규칙 안내 화면 패널
     */
    private JPanel buildRuleCard() {
        JPanel card = new RoundedPanel(PANEL_COLOR, PANEL_BORDER);
        card.setLayout(new BorderLayout(0, 14));
        card.setBorder(BorderFactory.createEmptyBorder(22, 26, 22, 26));
        card.setPreferredSize(new Dimension(520, 440));

        JLabel title = new JLabel(getGameTitle(), SwingConstants.CENTER);
        title.setForeground(DARK_TEXT);
        title.setFont(baseFont(Font.BOLD, 22));
        card.add(title, BorderLayout.NORTH);

        JTextArea ruleArea = new JTextArea(getRuleText() + "\n\n" + getBenefitText());
        ruleArea.setEditable(false);
        ruleArea.setLineWrap(true);
        ruleArea.setWrapStyleWord(true);
        ruleArea.setOpaque(false);
        ruleArea.setForeground(DARK_TEXT);
        ruleArea.setFont(baseFont(Font.PLAIN, 15));
        card.add(ruleArea, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        buttons.setOpaque(false);
        JButton startButton = new RoundedButton("시작");
        startButton.addActionListener(e -> startPlay());
        buttons.add(startButton);
        JButton backButton = new RoundedButton("뒤로");
        backButton.addActionListener(e -> controller.backToSelect());
        buttons.add(backButton);
        card.add(buttons, BorderLayout.SOUTH);

        return wrapCenter(card);
    }


    /**
     * 플레이 카드를 만든다. 상단에 남은 시간·점수, 중앙에 크림색 플레이 영역을 둔다.
     *
     * @return 플레이 화면 패널
     */
    private JPanel buildPlayCard() {
        JPanel outer = new JPanel(new BorderLayout(0, 10));
        outer.setBackground(BG_COLOR);
        outer.setBorder(BorderFactory.createEmptyBorder(14, 18, 18, 18));

        JPanel header = new JPanel(new GridLayout(1, 2));
        header.setOpaque(false);
        timeLabel.setForeground(LIGHT_TEXT);
        timeLabel.setFont(baseFont(Font.BOLD, 17));
        scoreLabel.setForeground(LIGHT_TEXT);
        scoreLabel.setFont(baseFont(Font.BOLD, 17));
        header.add(timeLabel);
        header.add(scoreLabel);
        outer.add(header, BorderLayout.NORTH);

        JPanel playArea = new RoundedPanel(PANEL_COLOR, PANEL_BORDER);
        playArea.setLayout(new BorderLayout());
        playArea.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        playArea.add(createPlayComponent(), BorderLayout.CENTER);
        outer.add(playArea, BorderLayout.CENTER);
        return outer;
    }

    /**
     * 결과 카드를 만든다. 크림색 둥근 카드에 결과 제목·상세·버튼을 담는다.
     *
     * @return 결과 화면 패널
     */
    private JPanel buildResultCard() {
        JPanel card = new RoundedPanel(PANEL_COLOR, PANEL_BORDER);
        card.setLayout(new BorderLayout(0, 14));
        card.setBorder(BorderFactory.createEmptyBorder(22, 26, 22, 26));
        card.setPreferredSize(new Dimension(520, 360));

        resultTitleLabel.setForeground(DARK_TEXT);
        resultTitleLabel.setFont(baseFont(Font.BOLD, 24));
        card.add(resultTitleLabel, BorderLayout.NORTH);

        resultDetailArea.setEditable(false);
        resultDetailArea.setOpaque(false);
        resultDetailArea.setForeground(DARK_TEXT);
        resultDetailArea.setFont(baseFont(Font.PLAIN, 15));
        card.add(resultDetailArea, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        buttons.setOpaque(false);
        JButton selectButton = new RoundedButton("다른 미니게임");
        selectButton.addActionListener(e -> controller.backToSelect());
        buttons.add(selectButton);
        JButton exitButton = new RoundedButton("캠퍼스로");
        exitButton.addActionListener(e -> controller.exitToClicker());
        buttons.add(exitButton);
        card.add(buttons, BorderLayout.SOUTH);

        return wrapCenter(card);
    }

    /**
     * 카드를 진초록 배경 중앙에 배치한 패널로 감싼다.
     *
     * @param card 가운데에 둘 카드
     * @return 배경 패널
     */
    private JPanel wrapCenter(JPanel card) {
        JPanel outer = new JPanel(new GridBagLayout());
        outer.setBackground(BG_COLOR);
        outer.add(card, new GridBagConstraints());
        return outer;
    }

    /**
     * 게임 시작 전 상태로 되돌리고 규칙 안내 카드를 보여 준다.
     * 컨트롤러가 게임 진입 시 호출한다.
     */
    public void prepare() {
        if (countdownTimer != null && countdownTimer.isRunning()) {
            countdownTimer.stop();
        }
        score = 0;
        cards.show(this, CARD_RULE);
    }

    /**
     * 플레이 단계를 시작한다. 제한 시간은 GameConfig에서 가져온다.
     */
    private void startPlay() {
        score = 0;
        remainingMillis = GameConfig.getMinigamePlayMillis(type);
        updateHeader();
        cards.show(this, CARD_PLAY);
        onPlayStart();

        countdownTimer = new Timer(TIMER_TICK_MILLIS, e -> {
            remainingMillis -= TIMER_TICK_MILLIS;
            updateHeader();
            if (remainingMillis <= 0) {
                finishPlay();
            }
        });
        countdownTimer.start();
    }

    /**
     * 제한 시간이 끝났을 때 플레이를 마감하고 판정 결과를 표시한다.
     */
    private void finishPlay() {
        countdownTimer.stop();
        onPlayEnd();
        MinigameResult result = controller.finishGame(new MinigameInput(type, score));
        showResult(result);
        cards.show(this, CARD_RESULT);
    }

    /**
     * 남은 시간과 점수 표시를 갱신한다.
     */
    private void updateHeader() {
        timeLabel.setText(String.format("⏱ 남은 시간 %.1f초", Math.max(0, remainingMillis) / 1000.0));
        scoreLabel.setText("점수 " + score);
    }

    /**
     * 판정 결과를 결과 카드에 채운다.
     *
     * @param result 판정 결과
     */
    private void showResult(MinigameResult result) {
        resultTitleLabel.setText(result.isSuccess() ? "성공!" : "실패...");
        StringBuilder sb = new StringBuilder();
        sb.append("점수: ").append(score).append('\n');
        if (result.isSuccess()) {
            sb.append("지능 포인트 +").append(result.getIntelDelta()).append('\n');
            sb.append("체력 변화: ").append(result.getHealthDelta()).append('\n');
            sb.append("스트레스 변화: ").append(result.getStressDelta());
        } else {
            sb.append("체력 변화: ").append(result.getHealthDelta()).append('\n');
            sb.append("스트레스 변화: ").append(result.getStressDelta());
        }
        resultDetailArea.setText(sb.toString());
    }

    /**
     * 점수를 더하고 표시를 갱신한다. 하위 클래스가 호출한다.
     *
     * @param delta 더할 점수
     */
    protected final void addScore(int delta) {
        score += delta;
        updateHeader();
    }

    /**
     * 게임 제목을 돌려준다.
     *
     * @return 화면에 표시할 게임 제목
     */
    protected abstract String getGameTitle();

    /**
     * 규칙 설명 문구를 돌려준다.
     *
     * @return 규칙 안내 카드에 표시할 설명
     */
    protected abstract String getRuleText();

    /**
     * 플레이 영역 컴포넌트를 만든다. 생성자에서 한 번만 호출된다.
     *
     * @return 플레이 영역 컴포넌트
     */
    protected abstract JComponent createPlayComponent();

    /**
     * 플레이 시작 시 호출된다. 하위 클래스는 내부 타이머 시작, 상태 초기화를 수행한다.
     */
    protected abstract void onPlayStart();

    /**
     * 플레이 종료 시 호출된다. 하위 클래스는 내부 타이머를 멈춘다.
     */
    protected abstract void onPlayEnd();

    /**
     * 한글 UI용 기본 글꼴을 만든다.
     *
     * @param style 글꼴 스타일(Font.BOLD 등)
     * @param size  크기(pt)
     * @return 글꼴
     */
    static Font baseFont(int style, int size) {
        return new Font("맑은 고딕", style, size);
    }

    /**
     * 둥근 모서리 배경을 직접 그리는 패널.
     */
    static class RoundedPanel extends JPanel {

        /** 모서리 둥글기(px). */
        private static final int ARC = 26;

        /** 배경색. */
        private final Color fill;

        /** 테두리색. null이면 테두리를 그리지 않는다. */
        private final Color border;

        /**
         * 둥근 패널을 생성한다.
         *
         * @param fill   배경색
         * @param border 테두리색 (null 허용)
         */
        RoundedPanel(Color fill, Color border) {
            this.fill = fill;
            this.border = border;
            setOpaque(false);
        }

        /** {@inheritDoc} */
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(fill);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, ARC, ARC);
            if (border != null) {
                g2.setStroke(new BasicStroke(2f));
                g2.setColor(border);
                g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, ARC, ARC);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /**
     * 둥근 모서리의 진초록 버튼.
     */
    static class RoundedButton extends JButton {

        /** 모서리 둥글기(px). */
        private static final int ARC = 18;

        /**
         * 둥근 버튼을 생성한다.
         *
         * @param text 버튼 글자
         */
        RoundedButton(String text) {
            super(text);
            setForeground(LIGHT_TEXT);
            setFont(baseFont(Font.BOLD, 14));
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setPreferredSize(new Dimension(130, 38));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        /** {@inheritDoc} */
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getModel().isPressed() ? BUTTON_COLOR.darker() : BUTTON_COLOR);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), ARC, ARC);
            g2.dispose();
            super.paintComponent(g);
        }
    }
    /**
     * 규칙 안내 화면에 보여 줄 성공 조건과 성공 보상 문구를 만든다.
     * 수치는 GameConfig에서 읽어 오므로 값을 바꾸면 자동으로 반영된다.
     *
     * @return 성공 조건과 보상 안내 문구
     */
    private String getBenefitText() {
        StringBuilder sb = new StringBuilder();
        sb.append("[성공 조건] ").append(GameConfig.getMinigameSuccessScore(type)).append("점 이상\n");
        sb.append("[성공 보상]\n");
        sb.append("  지능 포인트 ").append(signed(GameConfig.getMinigameIntelReward(type))).append('\n');
        int health = GameConfig.getMinigameSuccessHealthDelta(type);
        if (health != 0) {
            sb.append("  체력 ").append(signed(health)).append('\n');
        }
        int stress = GameConfig.getMinigameSuccessStressDelta(type);
        if (stress != 0) {
            sb.append("  스트레스 ").append(signed(stress)).append('\n');
        }
        return sb.toString().trim();
    }

    /**
     * 양수에는 + 부호를 붙여 문자열로 만든다. 음수는 - 부호가 그대로 붙는다.
     *
     * @param value 변환할 값
     * @return 부호가 붙은 문자열
     */
    private static String signed(int value) {
        return value > 0 ? "+" + value : String.valueOf(value);
    }
 
}