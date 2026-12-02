// ===== cnu_game/model/shop/Shop.java =====
package cnu_game.model.shop;

import cnu_game.common.GameConfig;
import cnu_game.common.ItemCategory;
import cnu_game.common.ItemType;
import cnu_game.model.ItemEffectManager;
import cnu_game.model.Player;

/**
 * UC4 상점의 구매 로직.
 * <p>가격 조회는 {@link GameConfig#getPrice(ItemType)}, 용돈 차감은
 * {@link Player#spendMoney(int)}, 효과 발동은
 * {@link ItemEffectManager#activate(ItemType)}로만 처리한다.</p>
 */
public class Shop {

    /** 용돈을 보유한 플레이어. */
    private final Player player;

    /** 아이템 효과 관리자. */
    private final ItemEffectManager effects;

    /**
     * 상점 모델을 생성한다.
     *
     * @param player  용돈 차감 대상 플레이어
     * @param effects 아이템 효과 관리자
     */
    public Shop(Player player, ItemEffectManager effects) {
        this.player = player;
        this.effects = effects;
    }

    /**
     * 아이템 하나를 구매한다.
     * <p>PERMANENT·BOSS_BUFF 아이템은 이미 보유 중이면 구매를 막는다
     * (중복 구매 시 효과 없이 용돈만 사라지므로). TIMED 아이템은
     * 재구매 시 지속 시간이 다시 채워지므로 항상 허용한다.</p>
     *
     * @param item 구매할 아이템
     * @return 구매 결과
     */
    public PurchaseResult buy(ItemType item) {
        if (item.getCategory() != ItemCategory.TIMED && effects.isActive(item)) {
            return PurchaseResult.ALREADY_OWNED;
        }
        if (!player.spendMoney(GameConfig.getPrice(item))) {
            return PurchaseResult.NOT_ENOUGH_MONEY;
        }
        effects.activate(item);
        return PurchaseResult.SUCCESS;
    }
}