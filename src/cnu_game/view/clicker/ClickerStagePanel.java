// ===== cnu_game/view/clicker/ClickerStagePanel.java =====
package cnu_game.view.clicker;

import cnu_game.common.ItemType;
import cnu_game.common.Location;
import cnu_game.model.ItemEffectManager;
import java.awt.AlphaComposite;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Point;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.Timer;

/**
 * 클리커 가운데 무대. 장소별 배경, 캐릭터, 왼쪽 위 아이템 효과 타이머,
 * 오른쪽 아래 지능 레벨 박스, 터치 시 떠오르는 글자를 그린다.
 * 이미지는 클래스패스 /images/ 폴더에서 읽고, 없으면 색과 자리 표시로 대신한다.
 */
public class ClickerStagePanel extends JPanel {

    /** 떠오르는 글자 애니메이션 주기(ms) */
    private static final int ANIM_MILLIS = 30;
    /** 떠오르는 글자 수명(ms) */
    private static final int FLOAT_LIFE_MILLIS = 900;
    private final SceneLayerView backdrop = new SceneLayerView(SceneLayerView.Layer.BACKDROP);
    private final SceneLayerView foreground = new SceneLayerView(SceneLayerView.Layer.FOREGROUND);
    /** 캐릭터 */
    private final CharacterView character = new CharacterView(UiTheme.loadImage("character.png"));
    /** 아이템 효과 타이머 박스 */
    private final RoundedPanel effectBox = new RoundedPanel(UiTheme.BOX_BG, UiTheme.BOX_BORDER, 18);
    /** 아이템 효과 글자 */
    private final JLabel effectLabel = new JLabel();
    /** 레벨 박스 */
    private final RoundedPanel levelBox = new RoundedPanel(UiTheme.BOX_BG, UiTheme.BOX_BORDER, 22);
    /** 현재 레벨 글자 */
    private final JLabel levelLabel = new JLabel("", SwingConstants.CENTER);
    /** 레벨업 가능 화살표 색 (노란색) */
    private static final Color ARROW_ON_COLOR = new Color(0xF5C542);
    /** 레벨업 불가 화살표 색 (회색) */
    private static final Color ARROW_OFF_COLOR = new Color(0x8A968F);
    /** 레벨업 가능 화살표 */
    private final UiIcon arrowOn = new UiIcon(UiIcon.Kind.ARROW_UP, 24, ARROW_ON_COLOR, ARROW_ON_COLOR);
    /** 레벨업 불가 화살표 */
    private final UiIcon arrowOff = new UiIcon(UiIcon.Kind.ARROW_UP, 24, ARROW_OFF_COLOR, ARROW_OFF_COLOR);
    /** 레벨업 버튼 */
    private final RoundedButton levelUpButton;
    /** 떠오르는 글자 목록 */
    private final List<FloatingText> floats = new ArrayList<>();
    /** 떠오르는 글자 애니메이션 타이머 */
    private final Timer animTimer = new Timer(ANIM_MILLIS, e -> animate());
    /** 현재 장소 */
    private Location location = Location.LIBRARY;
    /** 터치 콜백 (클릭 위치를 넘긴다) */
    private Consumer<Point> onClick;
    /** 게임 화면 요소(캐릭터, 레벨 박스, 효과 타이머)를 보여 줄지. 시작 화면에서는 false */
    private boolean hudVisible = false;
    /** 레벨업 불가일 때 화살표 색 */
    private static final Color ARROW_OFF = new Color(0x93A39B);
    /** 레벨 글자 옆 화살표. 레벨업 가능하면 노란색, 아니면 회색 */
    private final UiIcon levelArrow = new UiIcon(UiIcon.Kind.ARROW_UP, 24, ARROW_OFF, null);

    /** 무대를 만든다. */
    public ClickerStagePanel() {
        setLayout(null);
        setBackground(UiTheme.LIBRARY_BG);

        effectLabel.setFont(UiTheme.font(Font.BOLD, 18));
        effectLabel.setForeground(UiTheme.TEXT);
        effectBox.setLayout(new FlowLayout(FlowLayout.LEFT, 12, 6));
        effectBox.add(effectLabel);
        effectBox.setVisible(false);
        effectBox.addMouseListener(new MouseAdapter() { }); // 클릭이 무대로 내려가지 않게
        add(effectBox);

        levelLabel.setFont(UiTheme.font(Font.BOLD, 24));
        levelLabel.setForeground(UiTheme.TEXT);
        levelLabel.setIcon(arrowOff);
        levelLabel.setHorizontalTextPosition(SwingConstants.LEFT);
        levelLabel.setIconTextGap(8);
        levelLabel.setIcon(levelArrow);
        levelLabel.setHorizontalTextPosition(SwingConstants.LEFT); // 글자 오른쪽에 화살표
        levelLabel.setIconTextGap(8);
        levelUpButton = new RoundedButton("지능 레벨업", UiTheme.POPUP_BODY, UiTheme.POPUP_BODY, 18);
        levelUpButton.setForeground(UiTheme.POPUP_TEXT);
        levelUpButton.setFont(UiTheme.font(Font.BOLD, 18));
        levelUpButton.setPreferredSize(new Dimension(220, 44));
        levelBox.setLayout(new BorderLayout(0, 10));
        levelBox.setBorder(BorderFactory.createEmptyBorder(14, 18, 16, 18));
        levelBox.add(levelLabel, BorderLayout.NORTH);
        levelBox.add(levelUpButton, BorderLayout.CENTER);
        levelBox.addMouseListener(new MouseAdapter() { });
        add(levelBox);

        add(character);

        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (onClick != null) {
                    onClick.accept(e.getPoint());
                }
            }
        });
        setGameUiVisible(false);
        add(foreground);
        setComponentZOrder(foreground, getComponentZOrder(character)); // 캐릭터 바로 앞
        add(backdrop);                                                  // 맨 뒤
    }
    @Override
    public boolean isOptimizedDrawingEnabled() {
        return false; // 자식들이 겹쳐 있으니 겹친 순서대로 다시 그리게 한다
    }

    @Override
    public void doLayout() {
        int w = getWidth();
        int h = getHeight();
        Dimension e = effectBox.getPreferredSize();
        effectBox.setBounds(20, 18, e.width, e.height);
        Dimension l = levelBox.getPreferredSize();
        levelBox.setBounds(w - l.width - 24, h - l.height - 24, l.width, l.height);
        int ch = (int) (h * 0.90);
        int cw = (int) (ch * 0.8);
        character.setBounds((w - cw) / 2, h - ch - (int) (h * 0.03), cw, ch);
        backdrop.setBounds(0, 0, w, h);
        foreground.setBounds(0, 0, w, h);
    }

    // ----- 외부에서 쓰는 메서드 -----
    /**
     * 캐릭터, 레벨 박스, 효과 타이머를 보이거나 숨긴다. 시작 화면에서는 숨긴다.
     *
     * @param visible 보이면 true
     */
    public void setGameUiVisible(boolean visible) {
        this.hudVisible = visible;
        character.setVisible(visible);
        levelBox.setVisible(visible);
        if (!visible) {
            effectBox.setVisible(false);
        }
        repaint();
    }

    /**
     * 무대를 터치했을 때 실행할 동작을 정한다.
     *
     * @param action 클릭 위치를 받는 동작
     */
    public void setOnClick(Consumer<Point> action) {
        this.onClick = action;
    }

    /**
     * 레벨업 버튼 동작을 정한다.
     *
     * @param action 실행할 동작
     */
    public void setOnLevelUp(Runnable action) {
        for (java.awt.event.ActionListener l : levelUpButton.getActionListeners()) {
            levelUpButton.removeActionListener(l);
        }
        if (action != null) {
            levelUpButton.addActionListener(e -> action.run());
        }
    }

    /**
     * 장소를 바꾸고 배경을 다시 그린다.
     *
     * @param location 현재 장소
     */
    public void showLocation(Location location) {
        this.location = location;
        setBackground(location == Location.LIBRARY ? UiTheme.LIBRARY_BG : UiTheme.STORE_BG);
        backdrop.setPlace(location);
        foreground.setPlace(location);
        repaint();
    }

    /**
     * 레벨 박스를 갱신한다.
     *
     * @param level 현재 지능 레벨
     * @param requiredPoints 다음 레벨 요구 포인트
     * @param maxed 이번 학년 최대 레벨이면 true (버튼 비활성화)
     * @param canLevelUp 지금 레벨업할 수 있으면 true (노란 화살표), 아니면 회색 화살표
     */
    public void showLevel(int level, int requiredPoints, boolean maxed, boolean canLevelUp) {
        levelLabel.setText("지능 Lv." + level);
        levelLabel.setIcon(canLevelUp ? arrowOn : arrowOff);
        levelUpButton.setText(maxed ? "최대 레벨" : "지능 레벨업 (" + requiredPoints + " PT)");
        levelUpButton.setEnabled(!maxed);
        levelBox.revalidate();
        doLayout();
        repaint();
    }


    /**
     * 활성 중인 시간제 아이템(커피, 약매알밥)의 남은 시간을 왼쪽 위에 보여 준다.
     * 표시 내용이 바뀌지 않았으면 다시 그리지 않는다.
     *
     * @param effects 아이템 효과 관리자
     */
    public void showEffects(ItemEffectManager effects) {
        StringBuilder sb = new StringBuilder();
        appendTimed(sb, effects, ItemType.COFFEE, "\u2615 커피");
        appendTimed(sb, effects, ItemType.ALBAP, "\uD83C\uDF71 약매알밥");
        String text = sb.toString();
        boolean visible = hudVisible && sb.length() > 0;
        if (text.equals(effectLabel.getText()) && visible == effectBox.isVisible()) {
            return;
        }
        effectLabel.setText(text);
        effectBox.setVisible(visible);
        doLayout();
        repaint();
    }

    /**
     * 떠오르면서 사라지는 글자를 띄운다.
     *
     * @param text 글자
     * @param color 색
     * @param at 글자 가운데 위치
     */
    public void spawnFloatingText(String text, Color color, Point at) {
        floats.add(new FloatingText(text, color, at.x, at.y));
        if (!animTimer.isRunning()) {
            animTimer.start();
        }
    }

    /** 캐릭터를 통통 튀게 한다. */
    public void bounceCharacter() {
        character.bounce();
    }

    /**
     * 캐릭터 머리 위 좌표. 스페이스바 터치 시 글자 위치로 쓴다.
     *
     * @return 좌표
     */
    public Point getCharacterTop() {
        return new Point(character.getX() + character.getWidth() / 2, character.getImageTop() - 10);
    }

    /**
     * 레벨 박스 위 좌표. 레벨업 결과 글자 위치로 쓴다.
     *
     * @return 좌표
     */
    public Point getLevelBoxTop() {
        return new Point(levelBox.getX() + levelBox.getWidth() / 2, levelBox.getY() - 16);
    }

    // ----- 그리기 -----

    @Override
    protected void paintChildren(Graphics g) {
        super.paintChildren(g);
        if (floats.isEmpty()) {
            return;
        }
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setFont(UiTheme.font(Font.BOLD, 26));
        for (FloatingText f : floats) {
            f.draw(g2);
        }
        g2.dispose();
    }

    /** 떠오르는 글자를 한 단계 움직이고, 수명이 끝난 글자를 지운다. */
    private void animate() {
        Iterator<FloatingText> it = floats.iterator();
        while (it.hasNext()) {
            if (!it.next().step(ANIM_MILLIS)) {
                it.remove();
            }
        }
        if (floats.isEmpty()) {
            animTimer.stop();
        }
        repaint();
    }

    /**
     * 시간제 아이템이 활성 중이면 "이름 mm:ss"를 붙인다.
     *
     * @param sb 붙일 대상
     * @param effects 아이템 효과 관리자
     * @param item 아이템
     * @param name 표시 이름
     */
    private static void appendTimed(StringBuilder sb, ItemEffectManager effects, ItemType item, String name) {
        if (!effects.isActive(item)) {
            return;
        }
        long ms = effects.getRemainingMillis(item);
        long totalSec = TimeUnit.MILLISECONDS.toSeconds(ms) + (ms % 1000 > 0 ? 1 : 0);
        if (sb.length() > 0) {
            sb.append("    ");
        }
        sb.append(name).append(String.format(" %02d:%02d", totalSec / 60, totalSec % 60));
    }

    /** 위로 떠오르며 사라지는 글자 하나. */
    private static final class FloatingText {
        /** 글자 */
        private final String text;
        /** 색 */
        private final Color color;
        /** 가운데 x */
        private final int x;
        /** 시작 y */
        private final int startY;
        /** 흐른 시간(ms) */
        private int age;

        FloatingText(String text, Color color, int x, int y) {
            this.text = text;
            this.color = color;
            this.x = x;
            this.startY = y;
        }

        /**
         * 시간을 흘린다.
         *
         * @param millis 흐른 시간
         * @return 아직 살아 있으면 true
         */
        boolean step(int millis) {
            age += millis;
            return age < FLOAT_LIFE_MILLIS;
        }

        /**
         * 글자를 그린다. 올라가면서 투명해진다.
         *
         * @param g2 그래픽
         */
        void draw(Graphics2D g2) {
            float t = Math.min(1f, (float) age / FLOAT_LIFE_MILLIS);
            int y = startY - (int) (60 * t);
            float alpha = 1f - t * t;
            FontMetrics fm = g2.getFontMetrics();
            int tx = x - fm.stringWidth(text) / 2;
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
            g2.setColor(new Color(0, 0, 0, 90));
            g2.drawString(text, tx + 2, y + 2);
            g2.setColor(color);
            g2.drawString(text, tx, y);
        }
    }
}
