// ===== cnu_game/view/shop/ShopPanel.java =====
package cnu_game.view.shop;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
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
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSeparator;

import cnu_game.common.ItemType;
import cnu_game.controller.ShopController;
import cnu_game.model.GameStateListener;
import cnu_game.model.ItemEffectManager;
import cnu_game.model.Player;
import cnu_game.model.shop.PurchaseResult;

/**
 * UC4 상점 화면.
 * <p>진초록 카드 위에 아이템 7종을 아이콘·이름·설명·가격·[구매] 버튼의
 * 행 목록으로 보여 준다. 헤더에 보유 용돈을 표시하고, 용돈이 바뀌면
 * {@link GameStateListener}로 자동 갱신된다.</p>
 */
public class ShopPanel extends JPanel implements GameStateListener {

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

    /** 구매 버튼 배경색. */
    private static final Color BUY_COLOR = new Color(16, 77, 50);

    /** 행 구분선 색. */
    private static final Color LINE_COLOR = new Color(210, 205, 190);

    /** 아이템 행 목록(종류, 이모지 아이콘, 표시 이름, 설명). */
    private static final String[][] ROWS = {
            {ItemType.COFFEE.name(),           "☕", "커피",         "1분간 스트레스 증가 무시"},
            {ItemType.ALBAP.name(),            "🍱", "약매알밥",     "1분간 체력 감소 무시"},
            {ItemType.MAJOR_BOOK.name(),       "📗", "전공서적",     "지능 획득량 1.5배 (영구)"},
            {ItemType.SCHOLARSHIP_FORM.name(), "📄", "장학금 신청서", "터치 시 3% 추가 용돈 (영구)"},
            {ItemType.ENERGY_DRINK.name(),     "⚡", "에너지드링크", "보스전 일정 시간 피해 무효"},
            {ItemType.SENIOR_ADVICE.name(),    "💬", "선배의 조언",  "보스전 추가 목숨 1개"},
            {ItemType.AI_GLASSES.name(),       "👓", "AI 안경",      "보스전 공격력 100배 (실패 시 퇴학)"},
    };

    /** 구매 요청을 위임할 컨트롤러. */
    private final ShopController controller;

    /** 헤더의 보유 용돈 표시 라벨. */
    private final JLabel moneyLabel;

    /** 아이템별 구매 버튼. 보유 상태 갱신용. ROWS와 같은 순서. */
    private final JButton[] buyButtons = new JButton[ROWS.length];

    /**
     * 상점 패널을 생성한다.
     *
     * @param controller 상점 컨트롤러
     */
    public ShopPanel(ShopController controller) {
        this.controller = controller;
        this.moneyLabel = new JLabel();
        setBackground(BG_COLOR);
        setLayout(new GridBagLayout()); // 카드를 화면 중앙에 배치
        add(buildCard(), new GridBagConstraints());
        refresh();
    }

    /**
     * 둥근 모서리의 상점 카드(대화 상자)를 만든다.
     *
     * @return 카드 패널
     */
    private JPanel buildCard() {
        JPanel card = new RoundedPanel(CARD_COLOR, CARD_BORDER);
        card.setLayout(new BorderLayout(0, 12));
        card.setBorder(BorderFactory.createEmptyBorder(18, 22, 22, 22));
        card.setPreferredSize(new Dimension(620, 540));

        // --- 헤더: 🛒 상점     보유 용돈 N원  ✕ ---
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JLabel title = new JLabel("🛒  상점");
        title.setForeground(LIGHT_TEXT);
        title.setFont(baseFont(Font.BOLD, 24));
        header.add(title, BorderLayout.WEST);

        JPanel right = new JPanel();
        right.setOpaque(false);
        right.setLayout(new BoxLayout(right, BoxLayout.X_AXIS));
        moneyLabel.setForeground(LIGHT_TEXT);
        moneyLabel.setFont(baseFont(Font.BOLD, 16));
        right.add(moneyLabel);
        right.add(Box.createHorizontalStrut(16));

        JButton closeButton = new JButton("✕");
        closeButton.setForeground(LIGHT_TEXT);
        closeButton.setFont(baseFont(Font.BOLD, 20));
        closeButton.setContentAreaFilled(false);
        closeButton.setBorderPainted(false);
        closeButton.setFocusPainted(false);
        closeButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        closeButton.addActionListener(e -> controller.goBack());
        right.add(closeButton);
        header.add(right, BorderLayout.EAST);

        card.add(header, BorderLayout.NORTH);

        // --- 목록: 흰 둥근 영역 안에 아이템 행 7개 ---
        JPanel list = new RoundedPanel(LIST_COLOR, null);
        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
        list.setBorder(BorderFactory.createEmptyBorder(6, 18, 6, 18));

        for (int i = 0; i < ROWS.length; i++) {
            list.add(buildRow(i));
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
     * 아이템 하나의 행(아이콘, 이름, 설명, 가격, 구매 버튼)을 만든다.
     *
     * @param index ROWS 기준 행 번호
     * @return 행 패널
     */
    private JPanel buildRow(int index) {
        String[] row = ROWS[index];
        ItemType item = ItemType.valueOf(row[0]);

        JPanel panel = new JPanel(new BorderLayout(12, 0));
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(8, 0, 8, 0));
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 56));

        JLabel icon = new JLabel(row[1]);
        icon.setFont(emojiFont(24));
        panel.add(icon, BorderLayout.WEST);

        JPanel textPanel = new JPanel();
        textPanel.setOpaque(false);
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.X_AXIS));

        JLabel name = new JLabel(row[2]);
        name.setForeground(DARK_TEXT);
        name.setFont(baseFont(Font.BOLD, 16));
        name.setPreferredSize(new Dimension(130, 22));
        name.setMinimumSize(new Dimension(130, 22));
        textPanel.add(name);
        textPanel.add(Box.createHorizontalStrut(8));

        JLabel desc = new JLabel(row[3]);
        desc.setForeground(new Color(90, 100, 90));
        desc.setFont(baseFont(Font.PLAIN, 12));
        textPanel.add(desc);
        textPanel.add(Box.createHorizontalGlue());

        JLabel price = new JLabel(controller.getPrice(item) + "원  ");
        price.setForeground(DARK_TEXT);
        price.setFont(baseFont(Font.BOLD, 15));
        textPanel.add(price);
        panel.add(textPanel, BorderLayout.CENTER);

        JButton buyButton = new RoundedButton("구매");
        buyButton.addActionListener(e -> onBuy(item, index));
        buyButtons[index] = buyButton;
        panel.add(buyButton, BorderLayout.EAST);

        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        return panel;
    }

    /**
     * 구매 버튼 클릭을 처리한다. 결과를 알림창으로 보여 주고 화면을 갱신한다.
     *
     * @param item  구매할 아이템
     * @param index ROWS 기준 행 번호
     */
    private void onBuy(ItemType item, int index) {
        PurchaseResult result = controller.purchase(item);
        if (result == PurchaseResult.SUCCESS) {
            JOptionPane.showMessageDialog(this, ROWS[index][2] + " 구매 완료!");
        } else if (result == PurchaseResult.NOT_ENOUGH_MONEY) {
            JOptionPane.showMessageDialog(this, "용돈이 부족합니다.");
        } else {
            JOptionPane.showMessageDialog(this, "이미 보유 중인 아이템입니다.");
        }
        refresh();
    }

    /**
     * 보유 용돈 표시와 구매 버튼 상태(보유 중이면 비활성)를 갱신한다.
     */
    public void refresh() {
        moneyLabel.setText("보유 용돈 " + controller.getMoney() + "원");
        for (int i = 0; i < ROWS.length; i++) {
            if (buyButtons[i] == null) {
                continue;
            }
            boolean owned = controller.isOwned(ItemType.valueOf(ROWS[i][0]));
            buyButtons[i].setEnabled(!owned);
            buyButtons[i].setText(owned ? "보유중" : "구매");
        }
    }

    /** {@inheritDoc} 용돈 등 스탯이 바뀌면 화면을 갱신한다. */
    @Override
    public void onStatsChanged(Player player) {
        refresh();
    }

    /** {@inheritDoc} 학년 변경은 상점 표시와 무관하므로 아무것도 하지 않는다. */
    @Override
    public void onGradeChanged(int grade) {
        // 상점 화면은 학년 표시가 없다.
    }

    /** {@inheritDoc} 효과가 바뀌면 보유 상태 표시를 갱신한다. */
    @Override
    public void onEffectsChanged(ItemEffectManager effects) {
        refresh();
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
     * 둥근 모서리의 진초록 구매 버튼.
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
            setPreferredSize(new Dimension(88, 34));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        /** {@inheritDoc} */
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color base = isEnabled() ? BUY_COLOR : new Color(150, 150, 140);
            g2.setColor(getModel().isPressed() ? base.darker() : base);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), ARC, ARC);
            g2.dispose();
            super.paintComponent(g);
        }
    }
}