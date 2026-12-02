package cnu_game.view.boss;

import cnu_game.model.boss.BattlePhase;
import cnu_game.model.boss.BossBalance;
import cnu_game.model.boss.BossBattleModel;
import cnu_game.model.boss.BossPattern;
import cnu_game.model.boss.Bullet;

import javax.swing.AbstractAction;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.Timer;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.geom.AffineTransform;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

/**
 * 보스전 탄막 회피 단계 화면. 방향키(또는 WASD)로 움직여 연필, 지우개, 시험지를 피한다.
 * 위쪽에 보스 체력, 아래쪽에 플레이어 체력과 조작 안내가 있다.
 */
public class BossDodgePanel extends JPanel {

    /** 난수 생성기. */
    private final Random rnd = new Random();
    /** 화면에 있는 탄막들. */
    private final List<Bullet> bullets = new ArrayList<>();
    /** 눌린 방향키. 0=위, 1=아래, 2=왼쪽, 3=오른쪽. */
    private final boolean[] keys = new boolean[4];

    /** 진행 중인 전투. */
    private BossBattleModel model;
    /** 이번 회피 단계의 탄막 패턴. */
    private BossPattern pattern;
    /** 게임 루프 타이머. */
    private Timer timer;
    /** 회피가 끝나면 호출할 동작. */
    private Runnable onFinished;
    /** 플레이어 x(논리 좌표). */
    private double px;
    /** 플레이어 y(논리 좌표). */
    private double py;
    /** 남은 회피 시간(ms). */
    private long remainingMs;
    /** 탄막 생성 누적 시간(ms). */
    private long spawnAcc;
    /** 이전 프레임 시각(ns). */
    private long lastNanos;
    /** 4학년 피곤 스택. 맞을 때마다 쌓이고 피해가 늘어난다. */
    private int tiredStacks;
    /** 스택 1개당 피해 증가율. */
    private static final double TIRED_BONUS = 0.1;
    /** 최대 스택. */
    private static final int TIRED_MAX = 10;
    /** 스택을 마지막으로 센 전투 모델. 모델이 바뀌면 새 전투로 보고 스택을 비운다. */
    private BossBattleModel stackOwner;


    /** 화면을 만들고 방향키를 연결한다. */
    public BossDodgePanel() {
        setFocusable(true);
        bind("UP", 0);
        bind("W", 0);
        bind("DOWN", 1);
        bind("S", 1);
        bind("LEFT", 2);
        bind("A", 2);
        bind("RIGHT", 3);
        bind("D", 3);
    }

    /**
     * 키 하나의 누름/뗌을 연결한다.
     *
     * @param key 키 이름
     * @param dir 방향 번호
     */
    private void bind(String key, int dir) {
        for (boolean pressed : new boolean[] {true, false}) {
            String id = (pressed ? "press-" : "release-") + key;
            getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                    .put(KeyStroke.getKeyStroke((pressed ? "pressed " : "released ") + key), id);
            getActionMap().put(id, new AbstractAction() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    keys[dir] = pressed;
                }
            });
        }
    }

    /**
     * 전환 중에 첫 장면을 그릴 수 있도록 전투 모델만 먼저 연결한다.
     *
     * @param m 전투 모델
     */
    public void prepare(BossBattleModel m) {
        stopTimer();
        this.model = m;
        this.pattern = new BossPattern(m.getGrade());
        bullets.clear();
        if (stackOwner != m) {
            stackOwner = m;
            tiredStacks = 0;
        }
        px = BossBalance.ARENA_W / 2.0;
        py = BossBalance.ARENA_H / 2.0;
        remainingMs = pattern.getDurationMs();
        for (int i = 0; i < keys.length; i++) {
            keys[i] = false;
        }
        repaint();
    }

    /**
     * 회피 단계를 시작한다.
     *
     * @param m          전투 모델
     * @param onFinished 회피가 끝나면 호출할 동작
     */
    public void start(BossBattleModel m, Runnable onFinished) {
        prepare(m);
        this.onFinished = onFinished;
        model.startDodge();
        spawnAcc = pattern.getSpawnIntervalMs();
        lastNanos = System.nanoTime();
        requestFocusInWindow();
        timer = new Timer(BossBalance.FRAME_MS, e -> tick());
        timer.start();
    }

    /** 게임 루프 타이머를 멈춘다. */
    private void stopTimer() {
        if (timer != null) {
            timer.stop();
            timer = null;
        }
    }

    /** 한 프레임을 진행한다. 이동, 탄막 생성, 충돌, 종료 판정을 처리한다. */
    private void tick() {
        long now = System.nanoTime();
        long dt = Math.min((now - lastNanos) / 1_000_000L, BossBalance.MAX_FRAME_DELTA_MS);
        lastNanos = now;
        if (dt <= 0) {
            return;
        }
        double sec = dt / 1000.0;
        model.advance(dt);

        double dx = (keys[3] ? 1 : 0) - (keys[2] ? 1 : 0);
        double dy = (keys[1] ? 1 : 0) - (keys[0] ? 1 : 0);
        if (dx != 0 && dy != 0) {
            dx *= 0.7071;
            dy *= 0.7071;
        }
        int r = BossBalance.PLAYER_RADIUS;
        px = Math.max(r, Math.min(BossBalance.ARENA_W - r, px + dx * BossBalance.PLAYER_SPEED * sec));
        py = Math.max(r, Math.min(BossBalance.ARENA_H - r, py + dy * BossBalance.PLAYER_SPEED * sec));

        spawnAcc += dt;
        while (spawnAcc >= pattern.getSpawnIntervalMs()) {
            spawnAcc -= pattern.getSpawnIntervalMs();
            bullets.addAll(pattern.spawn(px, py, rnd));
        }

        Iterator<Bullet> it = bullets.iterator();
        while (it.hasNext()) {
            Bullet b = it.next();
            b.update(sec, px, py);
            if (b.hits(px, py, r)) {
                double mult = b.getDamageMult() * (1.0 + TIRED_BONUS * tiredStacks);
                boolean energy = model.isEnergyActive();
                if (model.onHit(mult)) {
                    if (b.isStackOnHit() && !energy) {
                        tiredStacks = Math.min(TIRED_MAX, tiredStacks + 1);
                    }
                    it.remove();
                }
            } else if (b.isOutside()) {
                it.remove();
            }
        }


        remainingMs = Math.max(0L, remainingMs - dt);
        if (model.getPhase() == BattlePhase.END || remainingMs <= 0) {
            stopTimer();
            model.finishDodge();
            Runnable cb = onFinished;
            onFinished = null;
            repaint();
            if (cb != null) {
                cb.run();
            }
            return;
        }
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        int w = getWidth();
        int h = getHeight();
        g2.setColor(BossUi.DARK);
        g2.fillRect(0, 0, w, h);
        int topH = Math.max(64, (int) (h * 0.12));
        int botH = Math.max(70, (int) (h * 0.13));
        drawTop(g2, w, topH);
        drawBottom(g2, w, h, botH);

        int availX = 12;
        int availY = topH + 10;
        int availW = w - 24;
        int availH = h - topH - botH - 20;
        double s = Math.min(availW / (double) BossBalance.ARENA_W, availH / (double) BossBalance.ARENA_H);
        if (s <= 0) {
            g2.dispose();
            return;
        }
        int aw = (int) (BossBalance.ARENA_W * s);
        int ah = (int) (BossBalance.ARENA_H * s);
        int ax = availX + (availW - aw) / 2;
        int ay = availY + (availH - ah) / 2;
        drawArena(g2, ax, ay, aw, ah, s);

        String t = String.format("회피 시간 %04.1f초", remainingMs / 1000.0);
        g2.setFont(new Font(BossUi.FONT, Font.BOLD, 20));
        int bw = g2.getFontMetrics().stringWidth(t) + 40;
        RoundRectangle2D badge = new RoundRectangle2D.Double(ax + aw / 2.0 - bw / 2.0, ay - 18, bw, 36, 24, 24);
        g2.setColor(BossUi.CREAM);
        g2.fill(badge);
        g2.setColor(BossUi.DARK_LINE);
        g2.setStroke(new BasicStroke(3f));
        g2.draw(badge);
        BossUi.drawCentered(g2, t, ax + aw / 2, ay);
        g2.dispose();
    }

    /** 위쪽 보스 정보 영역을 그린다. */
    private void drawTop(Graphics2D g2, int w, int topH) {
        g2.setColor(new Color(0xE2C390));
        if (!BossImages.drawBossSmall(g2, model.getGrade(), 62, topH / 2.0, 44)) {
            g2.fill(new Ellipse2D.Double(40, topH / 2.0 - 22, 44, 44));
        }
        g2.setColor(new Color(0x4A3A28));
        g2.setStroke(new BasicStroke(2f));
        g2.draw(new Ellipse2D.Double(40, topH / 2.0 - 22, 44, 44));
        if (model == null) {
            return;
        }
        g2.setColor(Color.WHITE);
        g2.setFont(new Font(BossUi.FONT, Font.BOLD, 20));
        g2.drawString(BossBalance.BOSS_NAMES[model.getGrade() - 1], 100, topH / 2 - 8);
        BossUi.drawBar(g2, 100, topH / 2 - 2, (int) (w * 0.55), 26,
                model.getBossHp() / (double) model.getBossMaxHp(), BossUi.BAR_RED, BossUi.DARK_LINE,
                model.getBossHp() + " / " + model.getBossMaxHp());
        
    }

    /** 아래쪽 플레이어 정보와 조작 안내를 그린다. */
    private void drawBottom(Graphics2D g2, int w, int h, int botH) {
        int y0 = h - botH;
        int cy = y0 + botH / 2;
        g2.setColor(new Color(0x1A1A1A));
        g2.fill(new Ellipse2D.Double(24, cy - 24, 48, 48));
        g2.setColor(new Color(0xF2D0B0));
        g2.fill(new Ellipse2D.Double(34, cy - 12, 28, 28));
        g2.setColor(Color.WHITE);
        g2.setFont(new Font(BossUi.FONT, Font.BOLD, 22));
        g2.drawString("전대생", 90, cy + 8);
        if (model != null) {
            BossUi.drawBar(g2, 180, cy - 14, (int) (w * 0.38), 28,
                    model.getPlayerHp() / (double) model.getPlayerMaxHp(), BossUi.BAR_GREEN, BossUi.DARK_LINE,
                    model.getPlayerHp() + " / " + model.getPlayerMaxHp());
        }
        if (tiredStacks > 0) {
            g2.setColor(new Color(0x8E7CC3));
            g2.setFont(new Font(BossUi.FONT, Font.BOLD, 16));
            int bonus = (int) Math.round(tiredStacks * TIRED_BONUS * 100);
            String label = tiredStacks >= TIRED_MAX
                    ? "번아웃! (피해 +" + bonus + "%)"
                    : "피곤 x" + tiredStacks + " (피해 +" + bonus + "%)";
            g2.drawString(label, 180, cy - 20);
        }


        int kx = w - 270;
        String[] arrows = {"↑", "←", "↓", "→"};
        int[][] pos = {{40, -34}, {0, 2}, {40, 2}, {80, 2}};
        for (int i = 0; i < 4; i++) {
            int x = kx + pos[i][0];
            int y = cy + pos[i][1];
            g2.setColor(BossUi.CREAM);
            g2.fillRoundRect(x, y, 34, 32, 8, 8);
            g2.setColor(BossUi.DARK_LINE);
            g2.setFont(new Font(BossUi.FONT, Font.BOLD, 20));
            BossUi.drawCentered(g2, arrows[i], x + 17, y + 16);
        }
        g2.setColor(Color.WHITE);
        g2.setFont(new Font(BossUi.FONT, Font.BOLD, 18));
        g2.drawString("방향키로 이동", kx + 128, cy + 10);
    }

    /** 격자무늬 회피 영역과 그 안의 탄막, 플레이어를 그린다. */
    private void drawArena(Graphics2D g2, int ax, int ay, int aw, int ah, double s) {
        Graphics2D ag = (Graphics2D) g2.create();
        ag.translate(ax, ay);
        ag.setClip(new RoundRectangle2D.Double(0, 0, aw, ah, 18, 18));
        ag.setColor(new Color(0xA9CFA9));
        ag.fillRect(0, 0, aw, ah);
        ag.setColor(new Color(0x97BE97));
        ag.setStroke(new BasicStroke(1f));
        for (double gx = 0; gx <= aw; gx += 20 * s) {
            ag.drawLine((int) gx, 0, (int) gx, ah);
        }
        for (double gy = 0; gy <= ah; gy += 20 * s) {
            ag.drawLine(0, (int) gy, aw, (int) gy);
        }
        ag.scale(s, s);
        for (Bullet b : bullets) {
            drawBullet(ag, b);
        }
        if (model != null) {
            drawPlayer(ag);
        }
        ag.dispose();
        g2.setColor(BossUi.DARK_LINE);
        g2.setStroke(new BasicStroke(6f));
        g2.drawRoundRect(ax, ay, aw, ah, 18, 18);
        g2.setColor(BossUi.CREAM);
        g2.setStroke(new BasicStroke(2f));
        g2.drawRoundRect(ax - 4, ay - 4, aw + 8, ah + 8, 22, 22);
    }

    /** 탄막 하나를 모양에 맞게 그린다. (연필, 지우개, 시험지) */
    private void drawBullet(Graphics2D g, Bullet b) {
    	if (BossImages.drawBullet(g, model.getGrade(), b, 36)) {
            return;
        }
        AffineTransform old = g.getTransform();
        g.translate(b.getX(), b.getY());
        switch (b.getType()) {
            case PENCIL:
                g.rotate(b.getAngle());
                g.setColor(new Color(0xF2B531));
                g.fillRect(-20, -4, 34, 8);
                g.setColor(new Color(0xE8C9A0));
                g.fillPolygon(new int[] {14, 14, 25}, new int[] {-4, 4, 0}, 3);
                g.setColor(new Color(0x333333));
                g.fillPolygon(new int[] {21, 21, 25}, new int[] {-1, 1, 0}, 3);
                g.setColor(new Color(0xE58C8C));
                g.fillRect(-25, -4, 5, 8);
                break;
            case ERASER:
                g.rotate(b.getAngle());
                g.setColor(new Color(0xD9534F));
                g.fillRoundRect(-15, -8, 30, 16, 6, 6);
                g.setColor(Color.WHITE);
                g.fillRect(-15, -8, 9, 16);
                break;
            default:
                g.rotate(0.25);
                g.setColor(Color.WHITE);
                g.fillRect(-13, -16, 26, 32);
                g.setColor(new Color(0x888888));
                g.setStroke(new BasicStroke(1.2f));
                g.drawRect(-13, -16, 26, 32);
                g.drawLine(-9, 2, 9, 2);
                g.drawLine(-9, 7, 9, 7);
                g.drawLine(-9, 12, 4, 12);
                g.setColor(new Color(0xD93025));
                g.setFont(new Font(BossUi.FONT, Font.BOLD, 11));
                g.drawString("A+", -9, -3);
                break;
        }

        g.setTransform(old);
    }

    /** 플레이어를 그린다. 무적일 때는 깜빡이고, 에너지드링크 중에는 하늘색 링이 생긴다. */
    private void drawPlayer(Graphics2D g) {
        boolean blink = model.isInvulnerable() && !model.isEnergyActive()
                && (System.currentTimeMillis() / 80) % 2 == 0;
        if (blink) {
            return;
        }
        g.setColor(model.isEnergyActive() ? new Color(0x35C6F0) : new Color(0x1FAA62));
        g.setStroke(new BasicStroke(2.5f));
        g.draw(new Ellipse2D.Double(px - 14, py - 14, 28, 28));
        g.setColor(new Color(0x233A7A));
        g.fillRoundRect((int) px - 6, (int) py - 2, 12, 12, 4, 4);
        g.setColor(new Color(0x1A1A1A));
        g.fill(new Ellipse2D.Double(px - 8, py - 15, 16, 16));
        g.setColor(new Color(0xF2D0B0));
        g.fill(new Ellipse2D.Double(px - 5, py - 8, 10, 8));
    }
}
