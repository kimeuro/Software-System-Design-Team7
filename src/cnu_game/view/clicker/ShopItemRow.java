// ===== cnu_game/view/clicker/ShopItemRow.java =====
package cnu_game.view.clicker;

import cnu_game.common.GameConfig;
import cnu_game.common.ItemType;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import cnu_game.common.ItemCategory;
import cnu_game.model.clicker.ItemPurchaseService;


/**
 * 상점 팝업의 한 줄. 아이콘, 상태 배지(구매 완료 / 보유 개수), 이름, 설명, 가격, 구매 버튼.
 */
public class ShopItemRow extends JPanel {

    /** 줄 높이 */
    private static final int ROW_HEIGHT = 64;

    /** 이 줄의 아이템 */
    private final ItemType item;
    /** 이름 왼쪽 상태 배지 */
    private final BadgeLabel badge = new BadgeLabel();
    /** 구매 버튼 */
    private final RoundedButton buyButton;
    /** 구매 버튼 동작 */
    private Runnable onBuy;
    /** 마지막으로 표시한 보유 여부 (불필요한 다시 그리기 방지) */
    private boolean lastOwned;
    /** 마지막으로 표시한 보유 개수. -1이면 아직 표시 전 */
    private int lastCount = -1;
    /** 마지막으로 표시한 최대 개수 */
    private int lastMax = -1;

    /**
     * 줄을 만든다.
     *
     * @param item 아이템
     * @param separator 아래쪽 구분선을 그리면 true (마지막 줄은 false)
     */
    public ShopItemRow(ItemType item, boolean separator) {
        this.item = item;
        setOpaque(false);
        setLayout(new GridBagLayout());
        if (separator) {
            setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, UiTheme.POPUP_LINE));
        }

        ItemIconView icon = new ItemIconView(item, UiTheme.POPUP_TEXT);
        icon.setPreferredSize(new Dimension(44, 44));

        JLabel name = new JLabel(ShopPopupPanel.nameOf(item));
        name.setFont(UiTheme.font(Font.BOLD, 19));
        name.setForeground(UiTheme.POPUP_TEXT);
        name.setPreferredSize(new Dimension(136, 30));

        JLabel desc = new JLabel(ShopPopupPanel.descriptionOf(item));
        desc.setFont(UiTheme.font(Font.PLAIN, 14));
        desc.setForeground(UiTheme.POPUP_SUBTEXT);

        JLabel price = new JLabel(String.format("%,d원", GameConfig.getPrice(item)), SwingConstants.RIGHT);
        price.setFont(UiTheme.font(Font.BOLD, 18));
        price.setForeground(UiTheme.POPUP_TEXT);
        price.setPreferredSize(new Dimension(96, 30));

        buyButton = new RoundedButton("구매", UiTheme.BAR_BG, UiTheme.BAR_BG, 16);
        buyButton.setForeground(UiTheme.TEXT);
        buyButton.setFont(UiTheme.font(Font.BOLD, 17));
        buyButton.setPreferredSize(new Dimension(100, 40));
        buyButton.setFocusable(false);
        buyButton.addActionListener(e -> {
            if (onBuy != null) {
                onBuy.run();
            }
        });

        GridBagConstraints gc = new GridBagConstraints();
        gc.gridy = 0;
        gc.anchor = GridBagConstraints.WEST;
        gc.insets = new Insets(8, 5, 8, 5);
        gc.gridx = 0;
        add(icon, gc);
        gc.gridx = 1;
        add(badge, gc);
        gc.gridx = 2;
        add(name, gc);
        gc.gridx = 3;
        gc.weightx = 1.0;
        gc.fill = GridBagConstraints.HORIZONTAL;
        add(desc, gc);
        gc.gridx = 4;
        gc.weightx = 0;
        gc.fill = GridBagConstraints.NONE;
        gc.anchor = GridBagConstraints.EAST;
        add(price, gc);
        gc.gridx = 5;
        add(buyButton, gc);
    }

    @Override
    public Dimension getPreferredSize() {
        Dimension d = super.getPreferredSize();
        return new Dimension(d.width, ROW_HEIGHT);
    }

    @Override
    public Dimension getMaximumSize() {
        return new Dimension(Integer.MAX_VALUE, ROW_HEIGHT);
    }

    /** @return 이 줄의 아이템 */
    public ItemType getItem() {
        return item;
    }

    /**
     * 구매 버튼 동작을 정한다.
     *
     * @param action 동작
     */
    public void setOnBuy(Runnable action) {
        this.onBuy = action;
    }

    /**
     * 보유 상태를 표시한다.
     *
     * @param owned 영구 아이템을 보유 중이면 true
     * @param count 보스 버프 보유 개수
     * @param maxCount 보스 버프 최대 보유 개수
     */
    /**
     * 보유 상태를 표시한다. 이전과 같으면 아무것도 하지 않는다.
     *
     * @param owned 아이템을 보유 중이면 true
     * @param count 보스 버프 보유 개수
     * @param maxCount 보스 버프 최대 보유 개수
     */
    public void showState(boolean owned, int count, int maxCount) {
        if (lastCount >= 0 && owned == lastOwned && count == lastCount && maxCount == lastMax) {
            return;
        }
        lastOwned = owned;
        lastCount = count;
        lastMax = maxCount;

        boolean enabled = true;
        String buttonText = "구매";
        if (ItemPurchaseService.isSinglePurchase(item)) {
            badge.setBadge(owned ? "\u2714 구매 완료" : null, UiTheme.FLOAT_INTEL);
            enabled = !owned;
            buttonText = owned ? "구매 완료" : "구매";
        } else if (item.getCategory() == ItemCategory.BOSS_BUFF) {
            badge.setBadge(count > 0 ? count + " / " + maxCount : null, UiTheme.FLOAT_MONEY);
            enabled = count < maxCount;
            buttonText = enabled ? "구매" : "최대 보유";
        } else {
            badge.setBadge(null, UiTheme.FLOAT_INTEL);
        }
        buyButton.setText(buttonText);
        buyButton.setEnabled(enabled);
        buyButton.setForeground(enabled ? UiTheme.TEXT : UiTheme.mix(UiTheme.TEXT, Color.GRAY, 0.6f));
        revalidate();
        repaint();
    }


    /** 둥근 알약 모양 배지. 글자가 없으면 아무것도 그리지 않지만 자리는 차지한다. */
    private static final class BadgeLabel extends JLabel {
        /** 배지 배경색 */
        private Color bg = UiTheme.FLOAT_INTEL;

        BadgeLabel() {
            setOpaque(false);
            setHorizontalAlignment(SwingConstants.CENTER);
            setFont(UiTheme.font(Font.BOLD, 13));
            setForeground(Color.WHITE);
            setPreferredSize(new Dimension(96, 26));
        }

        /**
         * 배지 글자와 색을 정한다.
         *
         * @param text 글자. null이면 숨김
         * @param color 배경색
         */
        void setBadge(String text, Color color) {
            this.bg = color;
            setText(text == null ? "" : text);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            if (getText() != null && !getText().isEmpty()) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
                g2.dispose();
            }
            super.paintComponent(g);
        }
    }
}
