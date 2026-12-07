// ===== cnu_game/model/clicker/ItemPurchaseService.java =====
package cnu_game.model.clicker;

import cnu_game.common.ItemCategory;
import cnu_game.common.GameConfig;
import cnu_game.common.ItemType;
import cnu_game.common.Location;
import cnu_game.model.ItemEffectManager;
import cnu_game.model.Player;
import java.util.EnumMap;
import java.util.Map;

/**
 * 상점 아이템 구매 처리. (UC4 접점, 클리커 화면에서 호출)
 * <ul>
 *   <li>TIMED(커피, 약매알밥): 지정 장소에서만 구매. 사용 중 재구매는 시간만 갱신</li>
 *   <li>PERMANENT(전공서적, 장학금 신청서, 그 외 영구): 1회만 구매</li>
 *   <li>BOSS_BUFF(에너지드링크, 선배의 조언, AI 안경): 최대 보유 개수까지 구매</li>
 * </ul>
 * 보스 버프 개수는 공유 ItemEffectManager가 지원하지 않아 이 클래스가 따로 센다.
 */
public class ItemPurchaseService {

    /** 구매 시도 결과 */
    public enum Result {
        /** 구매 성공 */
        PURCHASED,
        /** 사용 중인 시간제 아이템을 다시 사서 시간만 갱신 */
        REFRESHED,
        /** 용돈 부족 */
        NOT_ENOUGH_MONEY,
        /** 이 장소에서는 살 수 없음 */
        WRONG_LOCATION,
        /** 이미 보유한 영구 아이템 */
        ALREADY_OWNED,
        /** 최대 보유 개수 도달 */
        MAX_COUNT
    }

    // TODO(GameConfig 추가 요청): 보스 버프 최대 보유 개수. 임시값이며 커밋 전 GameConfig로 교체.
    /** 보스 버프 아이템 최대 보유 개수 */
    public static final int MAX_BOSS_BUFF_COUNT = 3;

    /** 플레이어 */
    private final Player player;
    /** 아이템 효과 */
    private final ItemEffectManager effects;
    /** 보스 버프 보유 개수 */
    private final Map<ItemType, Integer> bossBuffCounts = new EnumMap<>(ItemType.class);

    /**
     * 서비스를 만든다.
     *
     * @param player 플레이어
     * @param effects 아이템 효과 관리자
     */
    public ItemPurchaseService(Player player, ItemEffectManager effects) {
        this.player = player;
        this.effects = effects;
    }

    /**
     * 아이템을 구매한다. 성공하면 용돈을 차감하고 효과를 발동한다.
     *
     * @param item 구매할 아이템
     * @param location 현재 장소
     * @return 결과
     */
    /**
     * 아이템을 구매한다. 성공하면 용돈을 차감하고 효과를 발동한다.
     *
     * @param item 구매할 아이템
     * @param location 현재 장소
     * @return 결과
     */
    public Result buy(ItemType item, Location location) {
        // 1회 구매 아이템 (전공서적, 장학금 신청서, AI 안경)
        if (isSinglePurchase(item)) {
            if (effects.isActive(item)) {
                return Result.ALREADY_OWNED;
            }
            if (!player.spendMoney(GameConfig.getPrice(item))) {
                return Result.NOT_ENOUGH_MONEY;
            }
            effects.activate(item);
            return Result.PURCHASED;
        }
        switch (item.getCategory()) {
            case TIMED: {
                Location required = getRequiredLocation(item);
                if (required != null && required != location) {
                    return Result.WRONG_LOCATION;
                }
                boolean wasActive = effects.isActive(item);
                if (!player.spendMoney(GameConfig.getPrice(item))) {
                    return Result.NOT_ENOUGH_MONEY;
                }
                effects.activate(item);
                return wasActive ? Result.REFRESHED : Result.PURCHASED;
            }
            case BOSS_BUFF: {
                int count = getBossBuffCount(item);
                if (count >= MAX_BOSS_BUFF_COUNT) {
                    return Result.MAX_COUNT;
                }
                if (!player.spendMoney(GameConfig.getPrice(item))) {
                    return Result.NOT_ENOUGH_MONEY;
                }
                effects.activate(item);
                bossBuffCounts.put(item, count + 1);
                return Result.PURCHASED;
            }
            default:
                return Result.ALREADY_OWNED;
        }
    }

    /**
     * 한 번 사면 끝인 아이템인지 확인한다. 영구 아이템과 보스 버프(에너지드링크, 선배의 조언, AI 안경)가 해당한다.
     * 보스 버프는 보스전 입장 때 자동으로 소모되고, 그 뒤에는 다시 살 수 있다.
     *
     * @param item 아이템
     * @return 1회 구매 아이템이면 true
     */
    public static boolean isSinglePurchase(ItemType item) {
        return item.getCategory() == ItemCategory.PERMANENT
                || item.getCategory() == ItemCategory.BOSS_BUFF;
    }


    /**
     * 시간제 아이템을 살 수 있는 장소.
     *
     * @param item 아이템
     * @return 커피는 도서관, 약매알밥은 편의점. 장소 제한이 없으면 null
     */
    public Location getRequiredLocation(ItemType item) {
        switch (item) {
            case COFFEE:
                return Location.LIBRARY;
            case ALBAP:
                return Location.CONVENIENCE_STORE;
            default:
                return null;
        }
    }

    /**
     * 보스 버프 보유 개수. 공유 모델에서 보유가 풀렸으면(보스전 사용, 초기화) 0이다.
     *
     * @param item 보스 버프 아이템
     * @return 보유 개수
     */
    public int getBossBuffCount(ItemType item) {
        if (!effects.isActive(item)) {
            return 0;
        }
        return Math.max(1, bossBuffCounts.getOrDefault(item, 0));
    }

    /** 보유 개수 기록을 지운다. 새 게임·불러오기 직후 호출한다. */
    public void resetCounts() {
        bossBuffCounts.clear();
    }
}
