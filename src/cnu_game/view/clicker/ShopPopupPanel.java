// ===== cnu_game/view/clicker/ShopPopupPanel.java =====
package cnu_game.view.clicker;

import cnu_game.common.GameConfig;
import cnu_game.common.ItemType;
import cnu_game.model.GameStateListener;
import cnu_game.model.ItemEffectManager;
import cnu_game.model.Player;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.util.EnumMap;
import java.util.Map;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * 상점 팝업. 아이템 7종을 줄로 보여 주고, 보유 용돈·구매 완료·보유 개수를 표시한다.
 * 구매 로직은 없고 {@link #setOnBuy(Consumer)}로 받은 동작만 호출한다.
 * {@link GameStateListener}로 등록되면 용돈과 보유 상태가 자동 갱신된다.
 */
public class ShopPopupPanel extends RoundedPanel implements GameStateListener {

    /** 팝업 폭 */
    public static final int POPUP_WIDTH = 780;

    /** 보유 용돈 글자 */
    private final JLabel moneyLabel = new JLabel();
    /** 아이템별 줄 */
    private final Map<ItemType, ShopItemRow> rows = new EnumMap<>(ItemType.class);
    /** 보스 버프 보유 개수 (컨트롤러가 알려 준다) */
    private final Map<ItemType, Integer> bossBuffCounts = new EnumMap<>(ItemType.class);
    /** 보스 버프 최대 보유 개수 (컨트롤러가 알려 준다) */
    private int maxBossBuffCount = 1;
    /** 구매 버튼 동작 */
    private Consumer<ItemType> onBuy;
    /** 닫기 동작 */
    private Runnable onClose;

    /** 상점 팝업을 만든다. */
    public ShopPopupPanel() {
        super(UiTheme.BAR_BG, UiTheme.GOLD, 28);
        setLayout(new BorderLayout(0, 10));
        setBorder(BorderFactory.createEmptyBorder(14, 18, 18, 18));
        addMouseListener(new MouseAdapter() { }); // 팝업 안 클릭이 가림막으로 내려가지 않게

        // 머리: 아이콘 + 제목 | 보유 용돈 + X
        JPanel header = new JPanel(new BorderLayout(12, 0));
        header.setOpaque(false);

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        left.setOpaque(false);
        ItemIconView cart = new ItemIconView(null, UiTheme.TEXT);
        cart.setPreferredSize(new Dimension(44, 44));
        JLabel title = new JLabel("상점");
        title.setFont(UiTheme.font(Font.BOLD, 30));
        title.setForeground(UiTheme.TEXT);
        left.add(cart);
        left.add(title);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 16, 2));
        right.setOpaque(false);
        moneyLabel.setFont(UiTheme.font(Font.BOLD, 20));
        moneyLabel.setForeground(UiTheme.TEXT);
        CloseXButton close = new CloseXButton();
        close.addActionListener(e -> {
            if (onClose != null) {
                onClose.run();
            }
        });
        right.add(moneyLabel);
        right.add(close);

        header.add(left, BorderLayout.WEST);
        header.add(right, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        // 본문: 아이템 줄 목록
        RoundedPanel body = new RoundedPanel(UiTheme.POPUP_BODY, UiTheme.POPUP_BODY, 22);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBorder(BorderFactory.createEmptyBorder(6, 14, 6, 14));
        ItemType[] items = ItemType.values();
        for (int i = 0; i < items.length; i++) {
            ShopItemRow row = new ShopItemRow(items[i], i < items.length - 1);
            row.setOnBuy(() -> {
                if (onBuy != null) {
                    onBuy.accept(row.getItem());
                }
            });
            rows.put(items[i], row);
            body.add(row);
        }
        add(body, BorderLayout.CENTER);
    }

    @Override
    public Dimension getPreferredSize() {
        Dimension d = super.getPreferredSize();
        return new Dimension(POPUP_WIDTH, d.height);
    }

    // ----- 외부에서 쓰는 메서드 -----

    /**
     * 구매 버튼 동작을 정한다.
     *
     * @param action 아이템을 받는 동작
     */
    public void setOnBuy(Consumer<ItemType> action) {
        this.onBuy = action;
    }

    /**
     * 닫기(X) 동작을 정한다.
     *
     * @param action 동작
     */
    public void setOnClose(Runnable action) {
        this.onClose = action;
    }

    /**
     * 보유 용돈 표시를 갱신한다.
     *
     * @param player 플레이어
     */
    public void refresh(Player player) {
        moneyLabel.setText(String.format("보유 용돈 %,d원", player.getMoney()));
    }

    /**
     * 보스 버프 최대 보유 개수를 정한다.
     *
     * @param max 최대 개수
     */
    public void setMaxBossBuffCount(int max) {
        this.maxBossBuffCount = max;
    }

    /**
     * 보스 버프 보유 개수를 기록한다. 화면 반영은 {@link #updateItems(ItemEffectManager)}가 한다.
     *
     * @param item 보스 버프 아이템
     * @param count 보유 개수
     */
    public void setBossBuffCount(ItemType item, int count) {
        bossBuffCounts.put(item, count);
    }

    /**
     * 모든 줄의 보유 상태(구매 완료, 보유 개수, 버튼)를 갱신한다.
     *
     * @param effects 아이템 효과 관리자
     */
    public void updateItems(ItemEffectManager effects) {
        for (Map.Entry<ItemType, ShopItemRow> e : rows.entrySet()) {
            ItemType item = e.getKey();
            int count = effects.isActive(item) ? bossBuffCounts.getOrDefault(item, 0) : 0;
            e.getValue().showState(effects.isActive(item), count, maxBossBuffCount);
        }
    }

    // ----- GameStateListener -----

    @Override
    public void onStatsChanged(Player player) {
        refresh(player);
    }

    @Override
    public void onGradeChanged(int grade) {
        // 상점은 학년과 무관
    }

    @Override
    public void onEffectsChanged(ItemEffectManager effects) {
        updateItems(effects);
    }

    // ----- 표시 글자 -----

    /**
     * 아이템 표시 이름.
     *
     * @param item 아이템
     * @return 한국어 이름
     */
    public static String nameOf(ItemType item) {
        switch (item) {
            case COFFEE: return "커피";
            case ALBAP: return "약매알밥";
            case MAJOR_BOOK: return "전공서적";
            case SCHOLARSHIP_FORM: return "장학금 신청서";
            case ENERGY_DRINK: return "에너지드링크";
            case SENIOR_ADVICE: return "선배의 조언";
            case AI_GLASSES: return "AI 안경";
            default: return item.name();
        }
    }

    /**
     * 아이템 짧은 설명. 숫자는 GameConfig에서 가져온다.
     *
     * @param item 아이템
     * @return 설명
     */
    public static String descriptionOf(ItemType item) {
        long minutes = GameConfig.TIMED_ITEM_MILLIS / 60_000L;
        switch (item) {
            case COFFEE: return "도서관 스트레스 무시 " + minutes + "분";
            case ALBAP: return "편의점 체력 감소 무시 " + minutes + "분";
            case MAJOR_BOOK: return "지능 획득 " + GameConfig.BOOK_INTEL_MULTIPLIER + "배";
            case SCHOLARSHIP_FORM: return Math.round(GameConfig.SCHOLARSHIP_CHANCE * 100) + "% 확률 용돈 +"
                    + GameConfig.SCHOLARSHIP_BONUS_MONEY + "원";
            case ENERGY_DRINK: return "보스전 피해 잠시 무효";
            case SENIOR_ADVICE: return "보스전 추가 목숨 1개";
            case AI_GLASSES: return "공격 " + GameConfig.AI_GLASSES_ATTACK_MULT + "배, 실패 시 퇴학";
            default: return "";
        }
    }
}
