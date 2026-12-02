package cnu_game.view.ending;

import cnu_game.common.EndingType;

import cnu_game.model.ending.EndingJudge;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import cnu_game.view.boss.BossImages;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;


/**
 * 엔딩 화면. 엔딩 이름, 설명, 최종 결과, 다시 시작/종료 버튼을 보여 준다.
 */
public class EndingPanel extends JPanel {

    /** 글꼴 이름. */
    private static final String FONT = "맑은 고딕";

    /** 현재 엔딩 이미지 파일 이름. */
    private String imageName = "";

    /** 엔딩 일러스트 자리. 이미지가 있으면 이미지를, 없으면 글자를 보여 준다. */
    private final JLabel illustLabel = new JLabel("", SwingConstants.CENTER) {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (BossImages.drawFill(g2, imageName, 0, 0, getWidth(), getHeight(), 0)) {
                setText("");
            }
            g2.dispose();
        }
    };    /** 엔딩 제목. */
    private final JLabel titleLabel = new JLabel("", SwingConstants.CENTER);
    /** 엔딩 설명. */
    private final JLabel descLabel = new JLabel("", SwingConstants.CENTER);
    /** 최종 결과 요약. */
    private final JLabel statLabel = new JLabel("", SwingConstants.CENTER);

    /**
     * 엔딩 화면을 만든다.
     *
     * @param onRestart 다시 시작 버튼을 눌렀을 때 호출할 동작
     * @param onExit    종료 버튼을 눌렀을 때 호출할 동작
     */
    public EndingPanel(Runnable onRestart, Runnable onExit) {
        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(0xF3EBD6));

        illustLabel.setOpaque(true);
        illustLabel.setBackground(new Color(0x0E5A3C));
        illustLabel.setForeground(new Color(0xF3EBD6));
        illustLabel.setFont(new Font(FONT, Font.BOLD, 40));
        illustLabel.setPreferredSize(new Dimension(0, 260));
        add(illustLabel, BorderLayout.CENTER);

        titleLabel.setFont(new Font(FONT, Font.BOLD, 30));
        descLabel.setFont(new Font(FONT, Font.PLAIN, 18));
        statLabel.setFont(new Font(FONT, Font.BOLD, 16));

        JPanel texts = new JPanel(new GridLayout(3, 1, 4, 4));
        texts.setOpaque(false);
        texts.add(titleLabel);
        texts.add(descLabel);
        texts.add(statLabel);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 6));
        buttons.setOpaque(false);
        JButton restart = new JButton("처음부터 다시");
        restart.setFont(new Font(FONT, Font.BOLD, 18));
        restart.addActionListener(e -> onRestart.run());
        JButton exit = new JButton("종료");
        exit.setFont(new Font(FONT, Font.BOLD, 18));
        exit.addActionListener(e -> onExit.run());
        buttons.add(restart);
        buttons.add(exit);

        JPanel south = new JPanel(new BorderLayout(5, 5));
        south.setOpaque(false);
        south.setBorder(new EmptyBorder(10, 20, 14, 20));
        south.add(texts, BorderLayout.CENTER);
        south.add(buttons, BorderLayout.SOUTH);
        add(south, BorderLayout.SOUTH);
    }

    /**
     * 엔딩 내용을 화면에 표시한다.
     *
     * @param type       엔딩 종류
     * @param averageGpa 최종 평균 학점
     * @param intelLevel 최종 지능 레벨
     * @param money      최종 용돈
     */
    public void showEnding(EndingType type, double averageGpa, int intelLevel, int money) {
        illustLabel.setText("[ " + type.name() + " ]");
        imageName = "ending_" + type.name().toLowerCase() + ".png";
        illustLabel.repaint();
        titleLabel.setText(EndingJudge.getTitle(type));
        descLabel.setText(EndingJudge.getDescription(type));
        statLabel.setText(String.format("평균 학점 %.2f / 4.5   |   지능 Lv.%d   |   용돈 %,d원",
                averageGpa, intelLevel, money));
    }
}
