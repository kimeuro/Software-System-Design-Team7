// ===== cnu_game/view/minigame/MinigameSelectPanel.java =====
package cnu_game.view.minigame;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.RenderingHints;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSeparator;

import cnu_game.common.MinigameType;
import cnu_game.controller.MinigameController;

/**
 * UC5 미니게임 선택 화면.
 * <p>진초록 카드 위에 게임 5종을 아이콘·이름·설명·[플레이] 버튼의
 * 행 목록으로 보여 준다. 우상단 ✕로 클리커 화면에 복귀한다.</p>
 */
public class MinigameSelectPanel extends JPanel {

    /** 카드 바깥 배경색. */
    private static final Color BG_COLOR = new Color(24, 61, 44);

    /** 카드(대화 상자) 배경색. */
    private static final Color CARD_COLOR = new Color(16, 77, 50);

    /** 카드 테두리색. */
    private static final Color CARD_BORDER = new Color(240, 234, 214);

    /** 목록(흰 영역) 배경색. */
    private static final Color LIST_COLOR = new Color(250, 247, 238);

    /** 제목·버튼 글자색(밝은 크림색). */
    private static final Color LIGHT_TEXT = new Color(245, 240, 225);

    /** 본문 글자색(진초록). */
    private static final Color DARK_TEXT = new Color(20, 50, 35);

    /** 플레이 버튼 배경색. */
    private static final Color PLAY_COLOR = new Color(16, 77, 50);

    /** 행 구분선 색. */
    private static final Color LINE_COLOR = new Color(210, 205, 190);

    /** 게임 행 목록(종류, 이모지 아이콘, 이름, 설명). */
    private static final String[][] ROWS = {
            {MinigameType.COURSE_REGISTRATION.name(), "📝", "수강신청 대전", "정각에 신청 버튼을 눌러!"},
            {MinigameType.SHUTTLE_BUS.name(),         "🚌", "셔틀버스 타기", "타이밍을 맞춰 버스에 타!"},
            {MinigameType.ATTENDANCE.name(),          "📅", "출석 체크",     "이름이 불리면 바로 응답해!"},
            {MinigameType.SEAT_GRAB.name(),           "🪑", "중도 자리 잡기", "빈자리를 먼저 클릭해!"},
            {MinigameType.CRAMMING.name(),            "🧠", "벼락치기 암기", "잠깐 본 내용을 외워 정답을 골라!"},
    };

    /**
     * 선택 패널을 생성한다.
     *
     * @param controller 미니게임 컨트롤러
     */
    public MinigameSelectPanel(MinigameController controller) {
        setBackground(BG_COLOR);
        setLayout(new GridBagLayout()); // 카드를 화면 중앙에 배치
        add(buildCard(controller), new GridBagConstraints());
    }

    /**
     * 둥근 모서리의 미니게임 카드(대화 상자)를 만든다.
     *
     * @param controller 미니게임 컨트롤러
     * @return 카드 패널
     */
    private JPanel buildCard(MinigameController controller) {
        JPanel card = new RoundedPanel(CARD_COLOR, CARD_BORDER);
        card.setLayout(new BorderLayout(0, 12));
        card.setBorder(BorderFactory.createEmptyBorder(18, 22, 22, 22));
        card.setPreferredSize(new Dimension(560, 480));

        // --- 헤더: 🎮 미니게임             ✕ ---
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JLabel title = new JLabel("🎮  미니게임");
        title.setForeground(LIGHT_TEXT);
        title.setFont(baseFont(Font.BOLD, 24));
        header.add(title, BorderLayout.WEST);

        JButton closeButton = new JButton("✕");
        closeButton.setForeground(LIGHT_TEXT);
        closeButton.setFont(baseFont(Font.BOLD, 20));
        closeButton.setContentAreaFilled(false);
        closeButton.setBorderPainted(false);
        closeButton.setFocusPainted(false);
        closeButton.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        closeButton.addActionListener(e -> controller.exitToClicker());
        header.add(closeButton, BorderLayout.EAST);

        card.add(header, BorderLayout.NORTH);

        // --- 목록: 흰 둥근 영역 안에 게임 행 5개 ---
        JPanel list = new RoundedPanel(LIST_COLOR, null);
        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
        list.setBorder(BorderFactory.createEmptyBorder(6, 18, 6, 18));

        for (int i = 0; i < ROWS.length; i++) {
            list.add(buildRow(controller, ROWS[i]));
            if (i < ROWS.length - 1) {
                JSeparator line = new JSeparator();
                line.setForeground(LINE_COLOR);
                line.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
                list.add(line);
            }
        }
        card.add(list, BorderLayout.CENTER);
        return card;
    }

    /**
     * 게임 하나의 행(아이콘, 이름, 설명, 플레이 버튼)을 만든다.
     *
     * @param controller 미니게임 컨트롤러
     * @param row        {종류 이름, 아이콘, 표시 이름, 설명}
     * @return 행 패널
     */
    private JPanel buildRow(MinigameController controller, String[] row) {
        MinigameType type = MinigameType.valueOf(row[0]);

        JPanel panel = new JPanel(new BorderLayout(14, 0));
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));

        JLabel icon = new JLabel(row[1]);
        icon.setFont(emojiFont(26));
        panel.add(icon, BorderLayout.WEST);

        JPanel textPanel = new JPanel();
        textPanel.setOpaque(false);
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.X_AXIS));

        JLabel name = new JLabel(row[2]);
        name.setForeground(DARK_TEXT);
        name.setFont(baseFont(Font.BOLD, 17));
        name.setPreferredSize(new Dimension(140, 24));
        name.setMinimumSize(new Dimension(140, 24));
        textPanel.add(name);
        textPanel.add(Box.createHorizontalStrut(8));

        JLabel desc = new JLabel(row[3]);
        desc.setForeground(new Color(90, 100, 90));
        desc.setFont(baseFont(Font.PLAIN, 13));
        textPanel.add(desc);
        textPanel.add(Box.createHorizontalGlue());
        panel.add(textPanel, BorderLayout.CENTER);

        JButton playButton = new RoundedButton("플레이");
        playButton.addActionListener(e -> controller.startGame(type));
        panel.add(playButton, BorderLayout.EAST);

        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        return panel;
    }

    /**
     * 한글 UI용 기본 글꼴을 만든다.
     *
     * @param style 글꼴 스타일(Font.BOLD 등)
     * @param size  크기(pt)
     * @return 글꼴
     */
    private static Font baseFont(int style, int size) {
        return new Font("맑은 고딕", style, size);
    }

    /**
     * 이모지 표시용 글꼴을 만든다. (윈도우 기준)
     *
     * @param size 크기(pt)
     * @return 글꼴
     */
    private static Font emojiFont(int size) {
        return new Font("Segoe UI Emoji", Font.PLAIN, size);
    }

    /**
     * 둥근 모서리 배경을 직접 그리는 패널.
     */
    private static class RoundedPanel extends JPanel {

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
     * 둥근 모서리의 진초록 플레이 버튼.
     */
    private static class RoundedButton extends JButton {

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
            setPreferredSize(new Dimension(92, 36));
            setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        }

        /** {@inheritDoc} */
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getModel().isPressed() ? PLAY_COLOR.darker() : PLAY_COLOR);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), ARC, ARC);
            g2.dispose();
            super.paintComponent(g);
        }
    }
}