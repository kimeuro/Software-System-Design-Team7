// ===== cnu_game/model/clicker/ClickerService.java =====
package cnu_game.model.clicker;

import cnu_game.common.GameConfig;
import cnu_game.common.ItemType;
import cnu_game.common.Location;
import cnu_game.common.StatEvent;
import cnu_game.model.ItemEffectManager;
import cnu_game.model.Player;
import java.util.EnumSet;
import java.util.Random;
import java.util.Set;

/**
 * 클리커 터치 처리. (UC2)
 * <ul>
 *   <li>도서관: 지능 PT +1, 스트레스 +1 (커피 활성 시 스트레스 무시)</li>
 *   <li>편의점: 용돈 +1, 체력 -1 (약매알밥 활성 시 체력 무시)</li>
 *   <li>전공서적: 지능 획득 1.5배 / 과부하: 지능·용돈 획득 50% / 장학금 신청서: 3% 확률 추가 용돈</li>
 * </ul>
 * 1.5나 0.5처럼 소수가 나오는 획득량은 남는 소수를 모아 두고 다음 터치에 더한다.
 */
public class ClickerService {

    // TODO(GameConfig 추가 요청): 유스케이스 확정값(1)이지만 규칙상 GameConfig로 옮겨야 한다. 커밋 전 교체.
    /** 터치당 기본 획득량 (지능 PT 또는 용돈) */
    private static final int CLICK_GAIN = 1;
    /** 터치당 기본 소모량 (스트레스 증가 또는 체력 감소) */
    private static final int CLICK_COST = 1;

    /** 플레이어 */
    private final Player player;
    /** 아이템 효과 */
    private final ItemEffectManager effects;
    /** 장학금 판정용 난수 */
    private final Random random;
    /** 지능 획득량의 소수 누적분 */
    private double intelCarry;
    /** 용돈 획득량의 소수 누적분 */
    private double moneyCarry;

    /**
     * 서비스를 만든다.
     *
     * @param player 플레이어
     * @param effects 아이템 효과 관리자
     */
    public ClickerService(Player player, ItemEffectManager effects) {
        this(player, effects, new Random());
    }

    /**
     * 난수를 직접 넣어 서비스를 만든다. (테스트용)
     *
     * @param player 플레이어
     * @param effects 아이템 효과 관리자
     * @param random 장학금 판정용 난수
     */
    public ClickerService(Player player, ItemEffectManager effects, Random random) {
        this.player = player;
        this.effects = effects;
        this.random = random;
    }

    /**
     * 터치 1회를 처리한다. 반환된 사건은 반드시 ctx.handleEvents(...)에 넘긴다.
     *
     * @param location 현재 장소
     * @return 터치 결과
     */
    public ClickResult click(Location location) {
        Set<StatEvent> events = EnumSet.noneOf(StatEvent.class);
        // 과부하 판정은 터치 전 상태를 기준으로 한다.
        boolean overloaded = player.isOverloaded();
        int intel = 0;
        int money = 0;

        switch (location) {
            case LIBRARY: {
                double gain = CLICK_GAIN;
                if (effects.isActive(ItemType.MAJOR_BOOK)) {
                    gain *= GameConfig.BOOK_INTEL_MULTIPLIER;
                }
                if (overloaded) {
                    gain *= GameConfig.OVERLOAD_GAIN_RATE;
                }
                intel = takeIntel(gain);
                if (intel > 0) {
                    player.addIntelPoint(intel);
                }
                if (!effects.isActive(ItemType.COFFEE)) {
                    events.addAll(player.changeStress(CLICK_COST));
                }
                break;
            }
            case CONVENIENCE_STORE: {
                double gain = CLICK_GAIN;
                if (overloaded) {
                    gain *= GameConfig.OVERLOAD_GAIN_RATE;
                }
                money = takeMoney(gain);
                if (money > 0) {
                    player.addMoney(money);
                }
                if (!effects.isActive(ItemType.ALBAP)) {
                    events.addAll(player.changeHealth(-CLICK_COST));
                }
                break;
            }
            default:
                break;
        }

        int bonus = 0;
        if (effects.isActive(ItemType.SCHOLARSHIP_FORM)
                && random.nextDouble() < GameConfig.SCHOLARSHIP_CHANCE) {
            bonus = GameConfig.SCHOLARSHIP_BONUS_MONEY;
            player.addMoney(bonus);
            money += bonus;
        }

        return new ClickResult(location, intel, money, bonus, events);
    }

    /**
     * 지능 획득량에서 정수 부분만 꺼내고 소수는 모아 둔다.
     *
     * @param amount 이번 획득량
     * @return 실제로 더할 정수
     */
    private int takeIntel(double amount) {
        double total = intelCarry + amount;
        int whole = (int) Math.floor(total);
        intelCarry = total - whole;
        return whole;
    }

    /**
     * 용돈 획득량에서 정수 부분만 꺼내고 소수는 모아 둔다.
     *
     * @param amount 이번 획득량
     * @return 실제로 더할 정수
     */
    private int takeMoney(double amount) {
        double total = moneyCarry + amount;
        int whole = (int) Math.floor(total);
        moneyCarry = total - whole;
        return whole;
    }
}
