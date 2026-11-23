package cnu_game.model;

import cnu_game.common.GameConfig;
import cnu_game.common.ItemCategory;
import cnu_game.common.ItemType;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

/**
 * 아이템 효과 상태 관리. (Use Case 4)
 * <ul>
 *   <li>TIMED(커피, 약매알밥): 남은 시간 동안만 활성</li>
 *   <li>PERMANENT(전공서적, 장학금 신청서): 구매하면 계속 활성</li>
 *   <li>BOSS_BUFF(에너지드링크 등): 보스전에서 쓰일 때까지 보유</li>
 * </ul>
 *
 * <pre>사용 예: effects.isActive(ItemType.COFFEE)</pre>
 */
public class ItemEffectManager {
    /** TIMED 아이템의 남은 시간(ms) */
    private final Map<ItemType, Long> timed = new EnumMap<>(ItemType.class);
    /** 보유 중인 PERMANENT + BOSS_BUFF 아이템 */
    private final Set<ItemType> owned = EnumSet.noneOf(ItemType.class);
    private Runnable changeListener = () -> {};

    /**
     * 아이템 효과를 발동한다. 구매 즉시 상점 컨트롤러(C)가 호출한다.
     * TIMED는 지속 시간을 처음부터 다시 채우고, 나머지는 보유 목록에 추가한다.
     *
     * @param item 구매한 아이템
     */
    public void activate(ItemType item) {
        if (item.getCategory() == ItemCategory.TIMED) {
            timed.put(item, GameConfig.TIMED_ITEM_MILLIS);
        } else {
            owned.add(item);
        }
        changeListener.run();
    }

    /**
     * 아이템 효과가 현재 활성 상태인지 확인한다.
     *
     * @param item 확인할 아이템
     * @return TIMED는 남은 시간이 있으면, 그 외는 보유 중이면 true
     */
    public boolean isActive(ItemType item) {
        if (item.getCategory() == ItemCategory.TIMED) {
            return timed.getOrDefault(item, 0L) > 0;
        }
        return owned.contains(item);
    }

    /**
     * 아이템의 남은 지속 시간을 반환한다. TIMED만 의미가 있다.
     *
     * @param item 확인할 아이템
     * @return 남은 시간(ms). TIMED가 아니거나 비활성이면 0
     */
    public long getRemainingMillis(ItemType item) {
        return timed.getOrDefault(item, 0L);
    }

    /**
     * 화면 표시용으로 활성 아이템과 남은 시간을 반환한다.
     *
     * @return 아이템별 남은 시간(ms). 영구/보스버프는 0
     */
    public Map<ItemType, Long> getActiveEffects() {
        Map<ItemType, Long> result = new EnumMap<>(ItemType.class);
        for (Map.Entry<ItemType, Long> e : timed.entrySet()) {
            if (e.getValue() > 0) result.put(e.getKey(), e.getValue());
        }
        for (ItemType t : owned) result.put(t, 0L);
        return result;
    }

    /**
     * 시간 경과를 처리한다. 클리커 화면 타이머가 주기적으로 호출한다. (A)
     *
     * @param deltaMillis 경과한 시간(ms)
     */
    public void tick(long deltaMillis) {
        if (timed.isEmpty()) return;
        timed.replaceAll((k, v) -> Math.max(0, v - deltaMillis));
        timed.values().removeIf(v -> v <= 0);
        changeListener.run();
    }

    // ----- 보스전 (B가 사용) -----

    /**
     * 해당 보스전 버프가 있으면 소모하고 true를 반환한다.
     *
     * @param item 확인할 보스전 버프 아이템
     * @return 버프를 보유해 소모했으면 true, 보스 버프가 아니거나 없으면 false
     */
    public boolean consumeBossBuff(ItemType item) {
        if (item.getCategory() != ItemCategory.BOSS_BUFF) return false;
        boolean had = owned.remove(item);
        if (had) changeListener.run();
        return had;
    }

    /** 보유 중인 모든 보스전 버프를 제거한다. */
    public void clearBossBuffs() {
        owned.removeIf(t -> t.getCategory() == ItemCategory.BOSS_BUFF);
        changeListener.run();
    }

    // ----- 저장/불러오기 (A의 UC1, UC8이 사용) -----

    /**
     * 저장용 스냅샷을 만든다.
     *
     * @return TIMED는 남은 시간(ms), 나머지는 1
     */
    public Map<ItemType, Long> snapshot() {
        Map<ItemType, Long> data = new EnumMap<>(ItemType.class);
        data.putAll(timed);
        for (ItemType t : owned) data.put(t, 1L);
        return data;
    }

    /**
     * 저장된 스냅샷으로 효과 상태를 복원한다.
     *
     * @param data {@link #snapshot()}이 만든 데이터
     */
    public void restore(Map<ItemType, Long> data) {
        timed.clear();
        owned.clear();
        for (Map.Entry<ItemType, Long> e : data.entrySet()) {
            if (e.getKey().getCategory() == ItemCategory.TIMED) {
                if (e.getValue() > 0) timed.put(e.getKey(), e.getValue());
            } else {
                owned.add(e.getKey());
            }
        }
        changeListener.run();
    }

    /** 모든 효과를 초기화한다. (UC1 3.1, UC7 5) */
    public void reset() {
        timed.clear();
        owned.clear();
        changeListener.run();
    }

    /**
     * 효과 변경 시 호출할 동작을 등록한다. GameContext가 화면 알림용으로 연결한다.
     *
     * @param r 변경 시 실행할 동작
     */
    public void setChangeListener(Runnable r) { this.changeListener = r; }
}