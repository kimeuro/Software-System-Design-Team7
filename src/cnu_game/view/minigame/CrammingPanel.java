// ===== cnu_game/view/minigame/CrammingPanel.java =====
package cnu_game.view.minigame;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.SwingConstants;
import javax.swing.Timer;

import cnu_game.common.GameConfig;
import cnu_game.common.MinigameType;
import cnu_game.controller.MinigameController;

/**
 * 벼락치기 암기 미니게임.
 * <p>시험 전날 새벽, 노트에 적힌 간단한 계산식이 나타난다.
 * 제한 시간({@link GameConfig#getCrammingAnswerMillis()}) 안에 4개의 보기 중 정답을 고르면 1점.
 * 오답은 -1점, 시간이 지나면 다음 문제로 넘어간다.</p>
 */
public class CrammingPanel extends AbstractMinigamePanel {

    /** 보기 개수. */
    private static final int CHOICE_COUNT = 4;

    /** 시간 막대의 최댓값(백분율). */
    private static final int PERCENT_MAX = 100;

    /** 시간 막대 갱신 주기(ms). UI 연출용 값. */
    private static final int TICK_MILLIS = 30;

    /** 문제 유형 수(덧셈, 뺄셈, 곱셈, 덧셈+곱셈). */
    private static final int QUESTION_KINDS = 4;

    /** 덧셈 피연산자 최솟값. 문제 생성 범위. */
    private static final int ADD_MIN = 3;

    /** 덧셈 피연산자 최댓값. 문제 생성 범위. */
    private static final int ADD_MAX = 29;

    /** 뺄셈 피감수 최솟값. 문제 생성 범위. */
    private static final int SUB_MIN = 5;

    /** 뺄셈 피감수 최댓값. 문제 생성 범위. */
    private static final int SUB_MAX = 40;

    /** 뺄셈 감수 최솟값. 문제 생성 범위. */
    private static final int SUB_SUBTRAHEND_MIN = 1;

    /** 곱셈 피연산자 최솟값. 문제 생성 범위. */
    private static final int MUL_MIN = 2;

    /** 곱셈 피연산자 최댓값. 문제 생성 범위. */
    private static final int MUL_MAX = 9;

    /** 덧셈+곱셈 문제의 앞 숫자 최솟값. 문제 생성 범위. */
    private static final int MIX_BASE_MIN = 2;

    /** 덧셈+곱셈 문제의 앞 숫자 최댓값. 문제 생성 범위. */
    private static final int MIX_BASE_MAX = 20;

    /** 오답 보기를 만들 때 정답에 더하는 값들. */
    private static final int[] DISTRACTOR_OFFSETS = {-10, -2, -1, 1, 2, 10};

    /** 한 번에 오르내리는 점수. */
    private static final int POINT = 1;

    /** 책상(배경) 색. UI 연출용 값. */
    private static final Color DESK_COLOR = new Color(28, 36, 66);

    /** 시간 막대 색. UI 연출용 값. */
    private static final Color TIME_BAR_COLOR = new Color(255, 190, 60);

    /** 문제 안내 라벨. */
    private JLabel infoLabel;

    /** 직전 문제의 결과 표시 라벨. */
    private JLabel feedbackLabel;

    /** 노트 모양으로 계산식을 보여 주는 라벨. */
    private PaperLabel questionLabel;

    /** 남은 시간 막대. */
    private JProgressBar timeBar;

    /** 보기 버튼들. */
    private RoundedButton[] choiceButtons;

    /** 각 보기 버튼이 가진 숫자. */
    private int[] choiceValues;

    /** 현재 문제의 정답. */
    private int correctAnswer;

    /** 문제당 제한 시간(ms). */
    private int answerMillis;

    /** 현재 문제의 남은 시간(ms). */
    private int remainingMillis;

    /** 문제 제한 시간을 재는 타이머. */
    private Timer questionTimer;

    /** 플레이 중인지 여부. */
    private boolean playing;

    /** 이 패널이 센 현재 점수(0 아래로 내려가지 않게 감점하기 위함). */
    private int ownScore;

    /** 무작위 생성기. */
    private final Random random = new Random();

    /**
     * 벼락치기 패널을 생성한다.
     *
     * @param controller 미니게임 컨트롤러
     */
    public CrammingPanel(MinigameController controller) {
        super(controller, MinigameType.CRAMMING);
    }

    /** {@inheritDoc} */
    @Override
    protected String getGameTitle() {
        return "벼락치기 암기";
    }

    /** {@inheritDoc} */
    @Override
    protected String getRuleText() {
        return "시험 전날 새벽, 노트에 간단한 계산식이 나타납니다.\n"
                + "제한 시간 안에 4개의 보기 중 정답을 고르면 1점!\n"
                + "오답은 -1점, 시간이 지나면 다음 문제로 넘어갑니다.\n"
                + "(문제당 " + GameConfig.getCrammingAnswerMillis() + "ms)";
    }

    /** {@inheritDoc} */
    @Override
    protected JComponent createPlayComponent() {
        JPanel root = new JPanel(new BorderLayout(0, 10));
        root.setBackground(DESK_COLOR);
        root.setBorder(BorderFactory.createEmptyBorder(10, 12, 12, 12));

        JPanel top = new JPanel(new GridLayout(3, 1, 0, 4));
        top.setOpaque(false);
        infoLabel = new JLabel("시험 전날 새벽, 전대 도서관 열람실", SwingConstants.CENTER);
        infoLabel.setForeground(LIGHT_TEXT);
        infoLabel.setFont(baseFont(Font.BOLD, 14));
        feedbackLabel = new JLabel(" ", SwingConstants.CENTER);
        feedbackLabel.setFont(baseFont(Font.BOLD, 15));
        timeBar = new JProgressBar(0, PERCENT_MAX);
        timeBar.setValue(PERCENT_MAX);
        timeBar.setBorderPainted(false);
        timeBar.setForeground(TIME_BAR_COLOR);
        timeBar.setBackground(new Color(60, 70, 100));
        top.add(infoLabel);
        top.add(feedbackLabel);
        top.add(timeBar);
        root.add(top, BorderLayout.NORTH);

        questionLabel = new PaperLabel();
        root.add(questionLabel, BorderLayout.CENTER);

        JPanel grid = new JPanel(new GridLayout(2, 2, 10, 10));
        grid.setOpaque(false);
        grid.setPreferredSize(new Dimension(0, 140));
        choiceButtons = new RoundedButton[CHOICE_COUNT];
        choiceValues = new int[CHOICE_COUNT];
        for (int i = 0; i < CHOICE_COUNT; i++) {
            final int index = i;
            RoundedButton button = new RoundedButton("?");
            button.setFont(baseFont(Font.BOLD, 26));
            button.addActionListener(e -> onAnswer(index));
            choiceButtons[i] = button;
            grid.add(button);
        }
        root.add(grid, BorderLayout.SOUTH);
        return root;
    }

    /**
     * 범위 안의 무작위 정수를 돌려준다.
     *
     * @param min 최솟값(포함)
     * @param max 최댓값(포함)
     * @return min 이상 max 이하의 정수
     */
    private int randomBetween(int min, int max) {
        return min + random.nextInt(max - min + 1);
    }

    /**
     * 새 계산 문제와 보기를 만들고 제한 시간을 다시 잰다.
     */
    private void nextQuestion() {
        int a;
        int b;
        int c;
        String text;
        int answer;
        switch (random.nextInt(QUESTION_KINDS)) {
            case 0:
                a = randomBetween(ADD_MIN, ADD_MAX);
                b = randomBetween(ADD_MIN, ADD_MAX);
                text = a + " + " + b;
                answer = a + b;
                break;
            case 1:
                a = randomBetween(SUB_MIN, SUB_MAX);
                b = randomBetween(SUB_SUBTRAHEND_MIN, a);
                text = a + " - " + b;
                answer = a - b;
                break;
            case 2:
                a = randomBetween(MUL_MIN, MUL_MAX);
                b = randomBetween(MUL_MIN, MUL_MAX);
                text = a + " × " + b;
                answer = a * b;
                break;
            default:
                a = randomBetween(MIX_BASE_MIN, MIX_BASE_MAX);
                b = randomBetween(MUL_MIN, MUL_MAX);
                c = randomBetween(MUL_MIN, MUL_MAX);
                text = a + " + " + b + " × " + c;
                answer = a + b * c;
                break;
        }
        correctAnswer = answer;
        questionLabel.setText(text + " = ?");

        List<Integer> choices = new ArrayList<>();
        choices.add(answer);
        List<Integer> offsets = new ArrayList<>();
        for (int offset : DISTRACTOR_OFFSETS) {
            offsets.add(offset);
        }
        Collections.shuffle(offsets, random);
        for (int offset : offsets) {
            int candidate = answer + offset;
            if (choices.size() < CHOICE_COUNT && candidate >= 0 && !choices.contains(candidate)) {
                choices.add(candidate);
            }
        }
        Collections.shuffle(choices, random);
        for (int i = 0; i < CHOICE_COUNT; i++) {
            choiceValues[i] = choices.get(i);
            choiceButtons[i].setText(String.valueOf(choiceValues[i]));
        }

        answerMillis = GameConfig.getCrammingAnswerMillis();
        remainingMillis = answerMillis;
        updateBar();
        if (questionTimer == null) {
            questionTimer = new Timer(TICK_MILLIS, e -> onTick());
        }
        questionTimer.restart();
    }

    /**
     * 남은 시간 막대를 갱신한다.
     */
    private void updateBar() {
        timeBar.setValue(Math.max(0, remainingMillis) * PERCENT_MAX / Math.max(1, answerMillis));
    }

    /**
     * 타이머 한 틱마다 남은 시간을 줄이고, 시간이 다 되면 다음 문제로 넘어간다.
     */
    private void onTick() {
        if (!playing) {
            return;
        }
        remainingMillis -= TICK_MILLIS;
        if (remainingMillis <= 0) {
            setFeedback("시간 초과!", false);
            nextQuestion();
        } else {
            updateBar();
        }
    }

    /**
     * 보기 클릭을 판정한다.
     *
     * @param index 클릭한 보기 번호
     */
    private void onAnswer(int index) {
        if (!playing) {
            return;
        }
        if (choiceValues[index] == correctAnswer) {
            ownScore += POINT;
            addScore(POINT);
            setFeedback("정답!", true);
        } else {
            if (ownScore > 0) {
                ownScore -= POINT;
                addScore(-POINT);
            }
            setFeedback("오답! 정답은 " + correctAnswer, false);
        }
        nextQuestion();
    }

    /**
     * 직전 문제 결과 문구를 표시한다.
     *
     * @param text 표시할 문구
     * @param good 좋은 결과인지 여부
     */
    private void setFeedback(String text, boolean good) {
        feedbackLabel.setText(text);
        feedbackLabel.setForeground(good ? new Color(140, 230, 160) : new Color(255, 140, 140));
    }

    /** {@inheritDoc} */
    @Override
    protected void onPlayStart() {
        playing = true;
        ownScore = 0;
        setFeedback(" ", true);
        nextQuestion();
    }

    /** {@inheritDoc} */
    @Override
    protected void onPlayEnd() {
        playing = false;
        if (questionTimer != null) {
            questionTimer.stop();
        }
    }

    /**
     * 줄 쳐진 노트 종이 모양으로 글자를 보여 주는 라벨.
     */
    private static class PaperLabel extends JLabel {

        /** 노트 라벨을 만든다. */
        PaperLabel() {
            super(" ", SwingConstants.CENTER);
            setFont(AbstractMinigamePanel.baseFont(Font.BOLD, 46));
            setForeground(AbstractMinigamePanel.DARK_TEXT);
        }

        /** {@inheritDoc} */
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(new Color(252, 249, 238));
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
            g2.setColor(new Color(190, 205, 225));
            for (int y = 30; y < getHeight(); y += 28) {
                g2.drawLine(14, y, getWidth() - 14, y);
            }
            g2.setColor(new Color(225, 120, 120));
            g2.drawLine(48, 0, 48, getHeight());
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
