// ===== cnu_game/view/StatusBarPanel.java =====
package cnu_game.view;

import cnu_game.common.GameConfig;
import cnu_game.common.Location;
import cnu_game.model.GameState;
import cnu_game.model.GameStateListener;
import cnu_game.model.ItemEffectManager;
import cnu_game.model.Player;
import cnu_game.view.clicker.RoundedButton;
import cnu_game.view.clicker.RoundedPanel;
import cnu_game.view.clicker.UiIcon;
import cnu_game.view.clicker.UiTheme;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/**
 * 화면 위쪽에 항상 보이는 상태 바.
 * 학년, 현재 장소(아이콘 포함), 체력, 스트레스, 지능 PT, 용돈, 학점, 저장 버튼을 보여 준다.
 * {@link GameState#addListener(GameStateListener)}로 등록하면 값이 바뀔 때 자동으로 갱신된다.
 */
public class StatusBarPanel extends JPanel implements GameStateListener {

    /** 상자 높이 */
    private static final int BOX_HEIGHT = 64;
    /** 체력 색 */
    private static final Color HEALTH_COLOR = new Color(0xEE6A64);
    /** 스트레스 색 */
    private static final Color STRESS_COLOR = new Color(0xA884E8);

    /** 학년 표시 */
    private final JLabel gradeLabel = new JLabel("1학년", SwingConstants.CENTER);
    /** 도서관 아이콘 */
    private final UiIcon libraryIcon =
            new UiIcon(UiIcon.Kind.LIBRARY, 34, UiTheme.POPUP_BODY, UiTheme.POPUP_TEXT);
    /** 편의점 아이콘 */
    private final UiIcon storeIcon =
            new UiIcon(UiIcon.Kind.STORE, 34, UiTheme.POPUP_BODY, UiTheme.POPUP_TEXT);
    /** 장소 표시 */
    private final JLabel locationLabel = new JLabel("도서관", SwingConstants.CENTER);
    /** 체력 글자 */
    private final JLabel healthLabel = new JLabel("", SwingConstants.CENTER);
    /** 체력 게이지 */
    private final Gauge healthBar = new Gauge(HEALTH_COLOR);
    /** 스트레스 글자 */
    private final JLabel stressLabel = new JLabel("", SwingConstants.CENTER);
    /** 스트레스 게이지 */
    private final Gauge stressBar = new Gauge(STRESS_COLOR);
    /** 지능 포인트 값 */
    private final JLabel intelLabel = new JLabel("", SwingConstants.CENTER);
    /** 용돈 값 */
    private final JLabel moneyLabel = new JLabel("", SwingConstants.CENTER);
    /** 학점 값 */
    private final JLabel gpaLabel = new JLabel("", SwingConstants.CENTER);
    /** 저장 버튼 동작 */
    private Runnable saveAction;

    /** 상태 바를 만든다. */
    public StatusBarPanel() {
        setBackground(UiTheme.BAR_BG);
        setLayout(new GridBagLayout());
        setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

        GridBagConstraints gc = new GridBagConstraints();
        gc.gridy = 0;
        gc.fill = GridBagConstraints.BOTH;
        gc.weighty = 1.0;
        gc.insets = new Insets(0, 0, 0, 10);

        gc.gridx = 0;
        add(createGradeBox(), gc);
        gc.gridx = 1;
        add(createLocationBox(), gc);
        gc.gridx = 2;
        gc.weightx = 1.0;
        add(createStatsBox(), gc);
        gc.gridx = 3;
        gc.weightx = 0;
        gc.insets = new Insets(0, 0, 0, 0);
        add(createSaveButton(), gc);

        updateStats(GameConfig.INIT_HEALTH, GameConfig.INIT_STRESS, GameConfig.INIT_INTEL_POINT,
                GameConfig.INIT_MONEY, GameConfig.INIT_GPA);
    }

    // ----- 외부에서 쓰는 메서드 -----

    /**
     * 학년과 스탯을 현재 상태로 모두 다시 표시한다.
     *
     * @param state 게임 상태
     */
    public void showAll(GameState state) {
        onGradeChanged(state.getGrade());
        onStatsChanged(state.getPlayer());
    }

    /**
     * 현재 장소의 이름과 아이콘을 표시한다.
     *
     * @param location 현재 장소
     */
    public void showLocation(Location location) {
        boolean library = (location == Location.LIBRARY);
        locationLabel.setText(library ? "도서관" : "편의점");
        locationLabel.setIcon(library ? libraryIcon : storeIcon);
    }

    /**
     * 저장 버튼을 눌렀을 때 실행할 동작을 정한다.
     *
     * @param action 실행할 동작
     */
    public void setSaveAction(Runnable action) {
        this.saveAction = action;
    }

    // ----- GameStateListener -----

    @Override
    public void onStatsChanged(Player player) {
        updateStats(player.getHealth(), player.getStress(), player.getIntelPoint(),
                player.getMoney(), player.getGpa());
    }

    @Override
    public void onGradeChanged(int grade) {
        gradeLabel.setText(grade + "학년");
    }

    @Override
    public void onEffectsChanged(ItemEffectManager effects) {
        // 아이템 효과는 가운데 화면에서 표시한다.
    }

    // ----- 화면 만들기 -----

    /**
     * 스탯 글자와 게이지를 갱신한다.
     *
     * @param health 체력
     * @param stress 스트레스
     * @param intel 지능 포인트
     * @param money 용돈
     * @param gpa 학점
     */
    private void updateStats(int health, int stress, int intel, int money, double gpa) {
        healthLabel.setText("체력 " + health + "/" + GameConfig.MAX_HEALTH + " \u2665");
        healthBar.setRatio(health, GameConfig.MAX_HEALTH);
        stressLabel.setText("스트레스 " + stress + "/" + GameConfig.MAX_STRESS);
        stressBar.setRatio(stress, GameConfig.MAX_STRESS);
        intelLabel.setText(String.format("%,d", intel));
        moneyLabel.setText(String.format("%,d원", money));
        gpaLabel.setText(String.format("%.1f/%.1f", gpa, GameConfig.BOSS_CLEAR_GPA));
    }

    /**
     * 학년 상자를 만든다.
     *
     * @return 상자
     */
    private JComponent createGradeBox() {
        gradeLabel.setFont(UiTheme.font(Font.BOLD, 24));
        gradeLabel.setForeground(UiTheme.TEXT);
        RoundedPanel box = new RoundedPanel(UiTheme.BOX_BG, UiTheme.BOX_BORDER, 18);
        box.setLayout(new BorderLayout());
        box.add(gradeLabel, BorderLayout.CENTER);
        box.setPreferredSize(new Dimension(120, BOX_HEIGHT));
        return box;
    }

    /**
     * 장소 상자(아이콘 + 이름)를 만든다.
     *
     * @return 상자
     */
    private JComponent createLocationBox() {
        locationLabel.setFont(UiTheme.font(Font.BOLD, 24));
        locationLabel.setForeground(UiTheme.TEXT);
        locationLabel.setIcon(libraryIcon);
        locationLabel.setIconTextGap(10);
        RoundedPanel box = new RoundedPanel(UiTheme.BOX_BG, UiTheme.BOX_BORDER, 18);
        box.setLayout(new BorderLayout());
        box.add(locationLabel, BorderLayout.CENTER);
        box.setPreferredSize(new Dimension(180, BOX_HEIGHT));
        return box;
    }

    /**
     * 스탯 상자(체력, 스트레스, 지능 PT, 용돈, 학점)를 만든다.
     *
     * @return 상자
     */
    private JComponent createStatsBox() {
        RoundedPanel box = new RoundedPanel(UiTheme.BOX_BG, UiTheme.BOX_BORDER, 18);
        box.setLayout(new GridBagLayout());
        box.setBorder(BorderFactory.createEmptyBorder(6, 14, 6, 14));

        JComponent[] cells = {
                createGaugeCell(healthLabel, healthBar, HEALTH_COLOR, 150),
                createGaugeCell(stressLabel, stressBar, STRESS_COLOR, 150),
                createValueCell("지능 PT", intelLabel, 90),
                createValueCell("용돈", moneyLabel, 120),
                createValueCell("학점", gpaLabel, 100)
        };
        double[] weights = {1.5, 1.5, 1.0, 1.2, 1.0};

        GridBagConstraints gc = new GridBagConstraints();
        gc.gridy = 0;
        gc.weighty = 1.0;
        gc.fill = GridBagConstraints.BOTH;
        int x = 0;
        for (int i = 0; i < cells.length; i++) {
            if (i > 0) {
                gc.gridx = x++;
                gc.weightx = 0;
                gc.insets = new Insets(6, 8, 6, 8);
                box.add(createSeparator(), gc);
            }
            gc.gridx = x++;
            gc.weightx = weights[i];
            gc.insets = new Insets(0, 0, 0, 0);
            box.add(cells[i], gc);
        }
        return box;
    }

    /**
     * "글자 + 게이지" 칸을 만든다.
     *
     * @param label 위쪽 글자
     * @param bar 아래쪽 게이지
     * @param color 글자색
     * @param width 칸 기본 폭
     * @return 칸
     */
    private static JComponent createGaugeCell(JLabel label, Gauge bar, Color color, int width) {
        label.setFont(UiTheme.font(Font.BOLD, 15));
        label.setForeground(color);
        JPanel cell = new JPanel(new GridLayout(2, 1, 0, 0));
        cell.setOpaque(false);
        cell.add(label);
        cell.add(bar);
        cell.setPreferredSize(new Dimension(width, BOX_HEIGHT - 12));
        return cell;
    }

    /**
     * "제목 + 값" 칸을 만든다.
     *
     * @param title 제목
     * @param value 값 라벨
     * @param width 칸 기본 폭
     * @return 칸
     */
    private static JComponent createValueCell(String title, JLabel value, int width) {
        JLabel titleLabel = new JLabel(title, SwingConstants.CENTER);
        titleLabel.setFont(UiTheme.font(Font.BOLD, 15));
        titleLabel.setForeground(UiTheme.GOLD);
        value.setFont(UiTheme.font(Font.BOLD, 19));
        value.setForeground(UiTheme.TEXT);
        JPanel cell = new JPanel(new GridLayout(2, 1, 0, 0));
        cell.setOpaque(false);
        cell.add(titleLabel);
        cell.add(value);
        cell.setPreferredSize(new Dimension(width, BOX_HEIGHT - 12));
        return cell;
    }

    /**
     * 칸 사이 세로 구분선을 만든다.
     *
     * @return 구분선
     */
    private static JComponent createSeparator() {
        JPanel line = new JPanel();
        line.setBackground(UiTheme.BOX_BORDER);
        line.setPreferredSize(new Dimension(1, 10));
        return line;
    }

    /**
     * 저장 버튼(플로피 디스크 아이콘 + "저장")을 만든다.
     *
     * @return 버튼
     */
    private JComponent createSaveButton() {
        RoundedButton button = new RoundedButton("", UiTheme.BOX_BG, UiTheme.BOX_BORDER, 18);
        UiIcon.attachFace(button, "저장",
                new UiIcon(UiIcon.Kind.SAVE, 28, UiTheme.TEXT, UiTheme.BOX_BG),
                UiTheme.font(Font.BOLD, 14), UiTheme.TEXT, true);
        button.setPreferredSize(new Dimension(76, BOX_HEIGHT));
        button.setFocusable(false);
        button.addActionListener(e -> {
            if (saveAction != null) {
                saveAction.run();
            }
        });
        return button;
    }

    /** 가로 게이지. 칸 높이와 상관없이 일정한 두께로 가운데에 그린다. */
    private static final class Gauge extends JComponent {
        /** 막대 두께 */
        private static final int BAR_HEIGHT = 12;
        /** 빈 부분 색 */
        private static final Color TRACK = new Color(0, 0, 0, 70);
        /** 채워진 부분 색 */
        private final Color fill;
        /** 채워진 비율 (0~1) */
        private double ratio;

        /**
         * 게이지를 만든다.
         *
         * @param fill 채워진 부분 색
         */
        Gauge(Color fill) {
            this.fill = fill;
            setOpaque(false);
            setPreferredSize(new Dimension(110, BAR_HEIGHT));
        }

        /**
         * 값을 정한다.
         *
         * @param value 현재 값
         * @param max 최댓값
         */
        void setRatio(int value, int max) {
            ratio = (max <= 0) ? 0 : Math.max(0.0, Math.min(1.0, (double) value / max));
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int y = (getHeight() - BAR_HEIGHT) / 2;
            g2.setColor(TRACK);
            g2.fillRoundRect(0, y, w, BAR_HEIGHT, BAR_HEIGHT, BAR_HEIGHT);
            int fw = (int) Math.round(w * ratio);
            if (fw > 0) {
                g2.setColor(fill);
                g2.fillRoundRect(0, y, Math.max(fw, BAR_HEIGHT), BAR_HEIGHT, BAR_HEIGHT, BAR_HEIGHT);
            }
            g2.dispose();
        }
    }
}
