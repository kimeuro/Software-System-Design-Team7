package cnu_game.view.boss;

import cnu_game.model.boss.BossBalance;
import cnu_game.model.boss.BossBattleModel;
import cnu_game.model.boss.BossSkill;

import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.function.Consumer;

/**
 * 보스전 공격 단계 화면. 교실 배경, 보스, 전대생, 체력 상자, 공격/아이템 버튼으로 이루어진다.
 * 벼락치기를 쓰면 벼락 효과 뒤에 보스 체력이 서서히 줄어든다.
 */
public class BossAttackPanel extends JPanel {

    /** 장면을 그리는 패널. */
    private final ScenePanel scene = new ScenePanel();
    /** 버튼 영역 카드 레이아웃. */
    private final CardLayout menuLayout = new CardLayout();
    /** 버튼 영역. */
    private final JPanel menu = new JPanel(menuLayout);
    /** 눌림 제어를 위한 버튼 목록. */
    private final List<JButton> buttons = new ArrayList<>();
    /** 연출용 난수 생성기. */
    private final Random rnd = new Random();
    /** 벼락 모양용 흔들림 값. */
    private final double[] zig = new double[10];

    /** 표시 중인 전투 모델. */
    private BossBattleModel model;
    /** 화면에 쓰는 안내 문구. */
    private String message = "";
    /** 화면에 표시 중인 보스 체력(서서히 줄어든다). */
    private double displayBossHp;

    /** 연출 타이머. */
    private Timer animTimer;
    /** 연출 진행 단계. -1=없음, 0=효과, 1=체력 감소, 2=잠깐 멈춤. */
    private int animStage = -1;
    /** 연출 경과 시간(ms). */
    private long animElapsed;
    /** 연출 중인 기술. */
    private BossSkill animSkill;
    /** 연출 중인 공격이 명중인지 여부. */
    private boolean animHit;
    /** 효과 길이(ms). */
    private int animEffectMs;
    /** 이번 공격으로 줄어든 보스 체력. */
    private int animDamage;

    /**
     * 공격 화면을 만든다.
     *
     * @param skills  고를 수 있는 기술 목록
     * @param onSkill 기술이 선택됐을 때 호출할 동작
     * @param onItem  아이템 버튼을 눌렀을 때 호출할 동작
     */
    public BossAttackPanel(List<BossSkill> skills, Consumer<BossSkill> onSkill, Runnable onItem) {
        setLayout(new BorderLayout());
        add(scene, BorderLayout.CENTER);

        JPanel main = newMenuRow(2);
        JButton attack = newButton("공격");
        attack.addActionListener(e -> menuLayout.show(menu, "SKILLS"));
        JButton item = newButton("아이템");
        item.addActionListener(e -> onItem.run());
        main.add(attack);
        main.add(item);

        JPanel skillRow = newMenuRow(skills.size() + 1);
        for (BossSkill skill : skills) {
            int percent = (int) Math.round(skill.getHitChance() * 100);
            JButton b = newButton(skill.getName() + " (" + percent + "%)");
            b.addActionListener(e -> onSkill.accept(skill));
            skillRow.add(b);
        }
        JButton back = newButton("뒤로");
        back.addActionListener(e -> menuLayout.show(menu, "MAIN"));
        skillRow.add(back);

        menu.setBackground(BossUi.DARK);
        menu.add(main, "MAIN");
        menu.add(skillRow, "SKILLS");
        menu.setPreferredSize(new Dimension(0, 110));
        add(menu, BorderLayout.SOUTH);
    }

    /**
     * 버튼 한 줄 패널을 만든다.
     *
     * @param cols 버튼 개수
     * @return 패널
     */
    private JPanel newMenuRow(int cols) {
        JPanel p = new JPanel(new GridLayout(1, cols, 18, 0));
        p.setBackground(BossUi.DARK);
        p.setBorder(new EmptyBorder(14, 22, 16, 22));
        return p;
    }

    /**
     * 둥근 버튼을 만들어 목록에 넣는다.
     *
     * @param text 버튼 글자
     * @return 버튼
     */
    private JButton newButton(String text) {
        JButton b = new RoundButton(text);
        buttons.add(b);
        return b;
    }

    /**
     * 전투 상태에 맞춰 화면을 갱신한다. 진행 중인 연출은 멈춘다.
     *
     * @param m   전투 모델
     * @param msg 안내 문구
     */
    public void refresh(BossBattleModel m, String msg) {
        stopAnim();
        this.model = m;
        this.message = msg;
        this.displayBossHp = m.getBossHp();
        menuLayout.show(menu, "MAIN");
        setButtonsEnabled(true);
        repaint();
    }

    /**
     * 공격 연출을 재생한다. 효과 → 보스 체력 서서히 감소 → 잠깐 멈춤 순서로 진행한다.
     * 모델에는 이미 공격 결과가 반영돼 있어야 한다.
     *
     * @param skill  사용한 기술
     * @param hit    명중 여부
     * @param oldHp  공격 전 보스 체력
     * @param msg    안내 문구
     * @param onDone 연출이 끝나면 호출할 동작
     */
    public void playAttack(BossSkill skill, boolean hit, int oldHp, String msg, Runnable onDone) {
        stopAnim();
        setButtonsEnabled(false);
        this.message = msg;
        this.animSkill = skill;
        this.animHit = hit;
        this.displayBossHp = oldHp;
        this.animDamage = oldHp - model.getBossHp();
        this.animEffectMs = skill.isLightning() ? BossBalance.LIGHTNING_MS : BossBalance.STUDY_EFFECT_MS;
        for (int i = 0; i < zig.length; i++) {
            zig[i] = rnd.nextDouble() * 2 - 1;
        }
        final int drainMs = hit ? BossBalance.DRAIN_MS : 0;
        final int newHp = model.getBossHp();
        final long start = System.nanoTime();
        animStage = 0;
        animTimer = new Timer(BossBalance.FRAME_MS, null);
        animTimer.addActionListener(e -> {
            animElapsed = (System.nanoTime() - start) / 1_000_000L;
            long t1 = animEffectMs;
            long t2 = t1 + drainMs;
            long t3 = t2 + BossBalance.AFTER_DRAIN_PAUSE_MS;
            if (animElapsed < t1) {
                animStage = 0;
            } else if (animElapsed < t2) {
                animStage = 1;
                double t = (animElapsed - t1) / (double) drainMs;
                double ease = 1 - Math.pow(1 - t, 3);
                displayBossHp = oldHp + (newHp - oldHp) * ease;
            } else if (animElapsed < t3) {
                animStage = 2;
                displayBossHp = newHp;
            } else {
                displayBossHp = newHp;
                stopAnim();
                onDone.run();
                return;
            }
            scene.repaint();
        });
        animTimer.start();
    }

    /** 진행 중인 연출을 멈춘다. */
    private void stopAnim() {
        if (animTimer != null) {
            animTimer.stop();
            animTimer = null;
        }
        animStage = -1;
        animSkill = null;
    }

    /**
     * 모든 버튼을 켜거나 끈다.
     *
     * @param enabled 켜면 true
     */
    private void setButtonsEnabled(boolean enabled) {
        for (JButton b : buttons) {
            b.setEnabled(enabled);
        }
    }

    /** 초록 둥근 버튼. 룩앤필과 상관없이 같은 모양으로 그린다. */
    private static class RoundButton extends JButton {

        /**
         * 버튼을 만든다.
         *
         * @param text 글자
         */
        RoundButton(String text) {
            super(text);
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorderPainted(false);
            setRolloverEnabled(true);
            setForeground(BossUi.CREAM);
            setFont(new Font(BossUi.FONT, Font.BOLD, 26));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            Color c;
            if (!isEnabled()) {
                c = new Color(0x5E7F70);
            } else if (getModel().isPressed()) {
                c = new Color(0x1F6342);
            } else if (getModel().isRollover()) {
                c = new Color(0x3A8F65);
            } else {
                c = BossUi.BTN;
            }
            int w = getWidth();
            int h = getHeight();
            g2.setColor(BossUi.DARK_LINE);
            g2.fillRoundRect(0, 5, w, h - 5, 24, 24);
            g2.setColor(c);
            g2.fillRoundRect(0, 0, w, h - 7, 24, 24);
            g2.setFont(getFont());
            g2.setColor(getForeground());
            FontMetrics fm = g2.getFontMetrics();
            int tx = (w - fm.stringWidth(getText())) / 2;
            int ty = (h - 7 - fm.getHeight()) / 2 + fm.getAscent();
            g2.drawString(getText(), tx, ty);
            g2.dispose();
        }
    }

    /** 교실, 보스, 전대생, 체력 상자, 효과를 그리는 패널. */
    private class ScenePanel extends JPanel {

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            double s = h / 100.0;
            drawRoom(g2, w, h, s);
            double shake = (animStage == 1 && animHit) ? Math.sin(animElapsed / 25.0) * 1.3 * s : 0;
            drawBoss(g2, 0.78 * w + shake, 0.52 * h, s);
            drawStudent(g2, 0.20 * w, 0.97 * h, s);
            if (model != null) {
                drawBox(g2, (int) (0.32 * w), (int) (0.04 * h), (int) (0.30 * w), (int) (0.17 * h),
                        BossBalance.BOSS_NAMES[model.getGrade() - 1], displayBossHp, model.getBossMaxHp());
                drawBox(g2, (int) (0.36 * w), (int) (0.70 * h), (int) (0.30 * w), (int) (0.17 * h),
                        "전대생", model.getPlayerHp(), model.getPlayerMaxHp());
            }
            drawEffect(g2, w, h, s);
            drawDamageText(g2, w, h, s);
            drawMessage(g2, w, h, s);
            g2.dispose();
        }

        /** 교실 배경(칠판, 창문, 교탁, 바닥)을 그린다. */
        private void drawRoom(Graphics2D g2, int w, int h, double s) {
            g2.setColor(new Color(0xE6DDC8));
            g2.fillRect(0, 0, w, h);
            g2.setColor(new Color(0x3E5C50));
            g2.fillRect((int) (0.22 * w), 0, w, (int) (0.27 * h));
            g2.setColor(new Color(0xC9B791));
            g2.fillRect((int) (0.22 * w), (int) (0.25 * h), w, (int) (0.03 * h));
            g2.setColor(new Color(0xD8CDB2));
            g2.fillRect(0, (int) (0.29 * h), w, h);
            g2.setColor(new Color(0x9DC3D6));
            g2.fillRect(0, (int) (0.03 * h), (int) (0.07 * w), (int) (0.20 * h));
            g2.setColor(new Color(0x4A3A28));
            g2.setStroke(new BasicStroke((float) (0.6 * s)));
            g2.drawRect(0, (int) (0.03 * h), (int) (0.07 * w), (int) (0.20 * h));
            g2.setColor(new Color(0xB88E5B));
            g2.fillRect((int) (0.09 * w), (int) (0.14 * h), (int) (0.12 * w), (int) (0.20 * h));
            g2.setColor(new Color(0x4A3A28));
            g2.drawRect((int) (0.09 * w), (int) (0.14 * h), (int) (0.12 * w), (int) (0.20 * h));
        }

        /** 보스를 그린다. 이미지가 있으면 이미지, 없으면 마네킹 도형을 그린다. */
        private void drawBoss(Graphics2D g2, double cx, double feetY, double s) {
            Color skin = new Color(0xE2C390);
            Color line = new Color(0x4A3A28);
            g2.setColor(new Color(0, 0, 0, 45));
            g2.fill(new Ellipse2D.Double(cx - 20 * s, feetY - 3 * s, 40 * s, 7 * s));

            int bossGrade = (model != null) ? model.getGrade() : 1;
            int bossH = (int) (50 * s);
            if (BossImages.drawBoss(g2, bossGrade, cx, feetY - bossH / 2.0, bossH)) {
                return;
            }

            BossUi.limb(g2, cx - 3 * s, feetY - 17 * s, cx - 6 * s, feetY - s, 5 * s, skin, line);
            BossUi.limb(g2, cx + 3 * s, feetY - 17 * s, cx + 6 * s, feetY - s, 5 * s, skin, line);
            g2.setColor(skin);
            RoundRectangle2D torso = new RoundRectangle2D.Double(cx - 6 * s, feetY - 38 * s, 12 * s, 22 * s, 6 * s, 6 * s);
            g2.fill(torso);
            g2.setColor(line);
            g2.setStroke(new BasicStroke((float) (1.2 * s)));
            g2.draw(torso);
            BossUi.limb(g2, cx - 6 * s, feetY - 35 * s, cx - 12 * s, feetY - 22 * s, 4.5 * s, skin, line);
            BossUi.limb(g2, cx + 6 * s, feetY - 35 * s, cx + 12 * s, feetY - 22 * s, 4.5 * s, skin, line);
            Ellipse2D head = new Ellipse2D.Double(cx - 8 * s, feetY - 54 * s, 16 * s, 16 * s);
            g2.setColor(skin);
            g2.fill(head);
            g2.setColor(line);
            g2.setStroke(new BasicStroke((float) (1.2 * s)));
            g2.draw(head);
        }


        /** 뒷모습의 전대생을 그린다. */
        private void drawStudent(Graphics2D g2, double cx, double feetY, double s) {
            Color navy = new Color(0x233A7A);
            Color cream = new Color(0xF1EAD8);
            Color line = new Color(0x1A1A1A);
            g2.setColor(new Color(0, 0, 0, 45));
            g2.fill(new Ellipse2D.Double(cx - 24 * s, feetY - 3 * s, 48 * s, 7 * s));
            int stuH = (int) (80 * s);
            if (BossImages.drawCommon(g2, "student_back.png", cx, feetY - stuH / 2.0, stuH)) {
                return;
            }
            BossUi.limb(g2, cx - 5 * s, feetY - 18 * s, cx - 9 * s, feetY - 4 * s, 8 * s, new Color(0x1B2547), line);
            BossUi.limb(g2, cx + 5 * s, feetY - 18 * s, cx + 10 * s, feetY - 4 * s, 8 * s, new Color(0x1B2547), line);
            g2.setColor(Color.WHITE);
            g2.fill(new Ellipse2D.Double(cx - 15 * s, feetY - 6 * s, 11 * s, 6 * s));
            g2.fill(new Ellipse2D.Double(cx + 4 * s, feetY - 6 * s, 11 * s, 6 * s));
            BossUi.limb(g2, cx - 13 * s, feetY - 38 * s, cx - 18 * s, feetY - 22 * s, 8 * s, cream, line);
            BossUi.limb(g2, cx + 13 * s, feetY - 38 * s, cx + 18 * s, feetY - 22 * s, 8 * s, cream, line);
            RoundRectangle2D body = new RoundRectangle2D.Double(cx - 13 * s, feetY - 44 * s, 26 * s, 28 * s, 9 * s, 9 * s);
            g2.setColor(navy);
            g2.fill(body);
            g2.setColor(line);
            g2.setStroke(new BasicStroke((float) (1.2 * s)));
            g2.draw(body);
            Ellipse2D hair = new Ellipse2D.Double(cx - 16 * s, feetY - 70 * s, 32 * s, 32 * s);
            g2.setColor(new Color(0x1A1A1A));
            g2.fill(hair);
            g2.setColor(new Color(0xF2D0B0));
            g2.fill(new Ellipse2D.Double(cx + 11 * s, feetY - 56 * s, 6 * s, 8 * s));
            g2.setColor(new Color(0x444444));
            g2.setStroke(new BasicStroke((float) (1.0 * s)));
            g2.draw(new Ellipse2D.Double(cx + 12 * s, feetY - 55 * s, 7 * s, 7 * s));
        }

        /** 이름과 체력바가 있는 크림색 상자를 그린다. */
        private void drawBox(Graphics2D g2, int x, int y, int w, int h, String name, double cur, double max) {
            RoundRectangle2D box = new RoundRectangle2D.Double(x, y, w, h, 16, 16);
            g2.setColor(BossUi.CREAM);
            g2.fill(box);
            g2.setColor(BossUi.DARK_LINE);
            g2.setStroke(new BasicStroke(3f));
            g2.draw(box);
            g2.setFont(new Font(BossUi.FONT, Font.BOLD, Math.max(12, (int) (h * 0.26))));
            g2.setColor(BossUi.DARK_LINE);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(name, x + (int) (w * 0.06), y + (int) (h * 0.12) + fm.getAscent());
            int barX = x + (int) (w * 0.06);
            int barY = y + (int) (h * 0.42);
            int barW = (int) (w * 0.88);
            int barH = Math.max(8, (int) (h * 0.2));
            BossUi.drawBar(g2, barX, barY, barW, barH, max <= 0 ? 0 : cur / max,
                    BossUi.BAR_GREEN, Color.WHITE, null);
            g2.setFont(new Font(BossUi.FONT, Font.BOLD, Math.max(11, (int) (h * 0.22))));
            g2.setColor(BossUi.DARK_LINE);
            g2.drawString(Math.round(cur) + " / " + Math.round(max), barX, barY + barH + (int) (h * 0.24));
        }

        /** 벼락 또는 열공 효과를 그린다. */
        private void drawEffect(Graphics2D g2, int w, int h, double s) {
            if (animSkill == null || animElapsed >= animEffectMs || animStage != 0) {
                return;
            }
            long el = animElapsed;
            double bossX = 0.78 * w;
            double bossHeadY = 0.52 * h - 46 * s;
            if (animSkill.isLightning()) {
                double dim;
                if (el < 200) {
                    dim = 0.5 * el / 200.0;
                } else if (el > 550) {
                    dim = 0.5 * (animEffectMs - el) / 200.0;
                } else {
                    dim = 0.5;
                }
                g2.setColor(new Color(0, 0, 0, clamp255(dim * 255)));
                g2.fillRect(0, 0, w, h);
                boolean on = el >= 200 && el <= 550 && ((el - 200) / 50) % 2 == 0;
                if (on) {
                    double tx = animHit ? bossX : bossX - 0.17 * w;
                    double ty = animHit ? bossHeadY + 6 * s : 0.52 * h;
                    double sx = tx + 6 * s;
                    int n = zig.length - 1;
                    Path2D path = new Path2D.Double();
                    for (int i = 0; i <= n; i++) {
                        double t = i / (double) n;
                        double x = sx + (tx - sx) * t + ((i == 0 || i == n) ? 0 : zig[i] * 5 * s);
                        double y = ty * t;
                        if (i == 0) {
                            path.moveTo(x, y);
                        } else {
                            path.lineTo(x, y);
                        }
                    }
                    g2.setStroke(new BasicStroke((float) (6 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g2.setColor(new Color(255, 230, 80, 120));
                    g2.draw(path);
                    g2.setStroke(new BasicStroke((float) (2.6 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g2.setColor(new Color(255, 255, 200, 235));
                    g2.draw(path);
                    g2.setStroke(new BasicStroke((float) (1.0 * s)));
                    g2.setColor(Color.WHITE);
                    g2.draw(path);
                }
                if (el >= 200 && el < 300) {
                    g2.setColor(new Color(255, 255, 255, clamp255(200 * (1 - (el - 200) / 100.0))));
                    g2.fillRect(0, 0, w, h);
                }
            } else {
                double t = el / (double) animEffectMs;
                double r = (10 + 40 * t) * s;
                g2.setStroke(new BasicStroke((float) (3 * s)));
                g2.setColor(new Color(255, 210, 60, clamp255(220 * (1 - t))));
                g2.draw(new Ellipse2D.Double(bossX - r, 0.52 * h - 24 * s - r, r * 2, r * 2));
            }
        }

        /** 보스 위에 떠오르는 피해 숫자를 그린다. */
        private void drawDamageText(Graphics2D g2, int w, int h, double s) {
            if (animSkill == null || !animHit || animStage < 1) {
                return;
            }
            double rise = Math.min(1.0, (animElapsed - animEffectMs) / 600.0);
            g2.setFont(new Font(BossUi.FONT, Font.BOLD, (int) (7 * s)));
            g2.setColor(new Color(0xD93025));
            g2.drawString("-" + animDamage, (int) (0.78 * w + 10 * s), (int) (0.52 * h - 58 * s - rise * 8 * s));
        }

        /** 왼쪽 위에 안내 문구를 그린다. */
        private void drawMessage(Graphics2D g2, int w, int h, double s) {
            if (message == null || message.isEmpty()) {
                return;
            }
            g2.setFont(new Font(BossUi.FONT, Font.BOLD, Math.max(13, (int) (5 * s))));
            FontMetrics fm = g2.getFontMetrics();
            int tw = fm.stringWidth(message) + 28;
            int th = fm.getHeight() + 14;
            int x = (int) (0.02 * w);
            int y = (int) (0.34 * h);
            g2.setColor(new Color(0, 0, 0, 150));
            g2.fillRoundRect(x, y, tw, th, 16, 16);
            g2.setColor(BossUi.CREAM);
            g2.drawString(message, x + 14, y + 7 + fm.getAscent());
        }

        /** 값을 0~255 범위로 보정한다. */
        private int clamp255(double v) {
            return (int) Math.max(0, Math.min(255, v));
        }
    }
}
