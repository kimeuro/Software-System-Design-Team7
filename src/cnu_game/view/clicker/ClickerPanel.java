// ===== cnu_game/view/clicker/ClickerPanel.java =====
package cnu_game.view.clicker;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import javax.swing.AbstractAction;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.Timer;

/**
 * 클리커 메인 화면의 가운데 영역.
 * 아래에는 무대({@link ClickerStagePanel}), 위에는 팝업용 가림막 레이어가 겹쳐 있다.
 * 스페이스바 입력과, 모든 레이어 위에 잠깐 뜨는 안내 글자(토스트)도 여기서 처리한다.
 */
public class ClickerPanel extends JPanel {

    /** 토스트 애니메이션 주기(ms) */
    private static final int TOAST_STEP_MILLIS = 30;
    /** 토스트가 떠 있는 시간(ms) */
    private static final int TOAST_LIFE_MILLIS = 1600;
    /** 토스트가 사라지는 데 걸리는 시간(ms) */
    private static final int TOAST_FADE_MILLIS = 400;

    /** 무대 (배경, 캐릭터, 레벨 박스) */
    private final ClickerStagePanel stage = new ClickerStagePanel();
    /** 팝업 레이어 */
    private final PopupOverlay overlay = new PopupOverlay();
    /** 스페이스바 동작 */
    private Runnable onSpace;
    /** 스페이스바가 눌린 채로 있는지. 꾹 눌러도 한 번만 처리하려고 쓴다 */
    private boolean spaceHeld = false;
    /** 현재 토스트 글자 (없으면 null) */
    private String toastText;
    /** 토스트가 뜬 뒤 흐른 시간(ms) */
    private int toastAge;
    /** 토스트 타이머 */
    private final Timer toastTimer = new Timer(TOAST_STEP_MILLIS, e -> stepToast());

    /** 가운데 영역을 만든다. */
    public ClickerPanel() {
        setLayout(null); // doLayout에서 두 레이어를 같은 크기로 겹친다
        // 먼저 add한 컴포넌트가 위에 그려진다.
        add(overlay);
        add(stage);

        // 누를 때: 이미 눌린 상태면 무시 (키 반복 차단)
        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("pressed SPACE"), "spacePressed");
        getActionMap().put("spacePressed", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (spaceHeld) {
                    return;
                }
                spaceHeld = true;
                if (onSpace != null && !overlay.isPopupOpen()) {
                    onSpace.run();
                }
            }
        });

        // 뗄 때: 다시 누를 수 있게 풀어 준다
        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("released SPACE"), "spaceReleased");
        getActionMap().put("spaceReleased", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                spaceHeld = false;
            }
        });
    }

    @Override
    public void doLayout() {
        int w = getWidth();
        int h = getHeight();
        stage.setBounds(0, 0, w, h);
        overlay.setBounds(0, 0, w, h);
    }
    /**
     * 무대와 가림막이 겹쳐 있으므로 최적화 그리기를 끈다.
     * 켜져 있으면 아래 무대만 다시 그릴 때 위의 팝업이 지워진다.
     */
    @Override
    public boolean isOptimizedDrawingEnabled() {
        return false;
    }

    /**
     * 스페이스바를 눌렀을 때 실행할 동작을 정한다. 팝업이 열려 있으면 실행되지 않는다.
     *
     * @param action 실행할 동작
     */
    public void setOnSpace(Runnable action) {
        this.onSpace = action;
    }

    /**
     * 팝업을 띄운다. (바깥 클릭·ESC로 닫기 가능)
     *
     * @param popup 띄울 팝업
     */
    public void openPopup(JComponent popup) {
        overlay.open(popup);
    }

    /**
     * 팝업을 띄운다.
     *
     * @param popup 띄울 팝업
     * @param dismissable false면 바깥 클릭·ESC로 닫히지 않는다
     */
    public void openPopup(JComponent popup, boolean dismissable) {
        overlay.open(popup, dismissable);
    }

    /** 떠 있는 팝업을 닫는다. */
    public void closePopup() {
        overlay.close();
    }

    /**
     * 팝업이 떠 있는지 확인한다.
     *
     * @return 떠 있으면 true
     */
    public boolean isPopupOpen() {
        return overlay.isPopupOpen();
    }

    /**
     * 무대를 돌려준다.
     *
     * @return 무대 패널
     */
    public ClickerStagePanel getStage() {
        return stage;
    }

    /**
     * 화면 가운데에 안내 글자를 잠깐 띄운다. 팝업 위에도 보인다. 이미 떠 있으면 글자를 바꾸고 시간을 되돌린다.
     *
     * @param text 보여 줄 글자
     */
    public void showToast(String text) {
        toastText = text;
        toastAge = 0;
        if (!toastTimer.isRunning()) {
            toastTimer.start();
        }
        repaint();
    }

    /** 토스트 시간을 흘리고, 수명이 끝나면 지운다. */
    private void stepToast() {
        toastAge += TOAST_STEP_MILLIS;
        if (toastAge >= TOAST_LIFE_MILLIS) {
            toastText = null;
            toastTimer.stop();
        }
        repaint();
    }

    @Override
    protected void paintChildren(Graphics g) {
        super.paintChildren(g);
        if (toastText == null) {
            return;
        }
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        float remain = (TOAST_LIFE_MILLIS - toastAge) / (float) TOAST_FADE_MILLIS;
        float alpha = Math.max(0f, Math.min(1f, remain));
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));

        g2.setFont(UiTheme.font(Font.BOLD, 22));
        FontMetrics fm = g2.getFontMetrics();
        int padX = 28;
        int padY = 14;
        int w = fm.stringWidth(toastText) + padX * 2;
        int h = fm.getHeight() + padY * 2;
        int x = (getWidth() - w) / 2;
        int y = (getHeight() - h) / 2;

        g2.setColor(UiTheme.BAR_BG);
        g2.fillRoundRect(x, y, w, h, h, h);
        g2.setColor(UiTheme.GOLD);
        g2.setStroke(new BasicStroke(2f));
        g2.drawRoundRect(x, y, w, h, h, h);
        g2.setColor(UiTheme.TEXT);
        g2.drawString(toastText, x + padX, y + padY + fm.getAscent());
        g2.dispose();
    }
}
