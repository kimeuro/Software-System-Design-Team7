// ===== cnu_game/model/clicker/ClickResult.java =====
package cnu_game.model.clicker;

import cnu_game.common.Location;
import cnu_game.common.StatEvent;
import java.util.Collections;
import java.util.Set;

/**
 * 터치 1회의 결과. 화면 표시용이며 읽기 전용이다.
 */
public class ClickResult {

    /** 터치한 장소 */
    private final Location location;
    /** 이번 터치로 얻은 지능 포인트 */
    private final int intelGained;
    /** 이번 터치로 얻은 용돈 (장학금 보너스 포함) */
    private final int moneyGained;
    /** 장학금 당첨 보너스 (당첨 안 되면 0) */
    private final int scholarshipBonus;
    /** 스탯 변경으로 발생한 사건 (병원행, 과부하 시작) */
    private final Set<StatEvent> events;

    /**
     * 결과를 만든다.
     *
     * @param location 터치한 장소
     * @param intelGained 얻은 지능 포인트
     * @param moneyGained 얻은 용돈 (보너스 포함)
     * @param scholarshipBonus 장학금 보너스
     * @param events 발생한 사건
     */
    public ClickResult(Location location, int intelGained, int moneyGained,
                       int scholarshipBonus, Set<StatEvent> events) {
        this.location = location;
        this.intelGained = intelGained;
        this.moneyGained = moneyGained;
        this.scholarshipBonus = scholarshipBonus;
        this.events = Collections.unmodifiableSet(events);
    }

    /** @return 터치한 장소 */
    public Location getLocation() { return location; }

    /** @return 얻은 지능 포인트 */
    public int getIntelGained() { return intelGained; }

    /** @return 얻은 용돈 (보너스 포함) */
    public int getMoneyGained() { return moneyGained; }

    /** @return 장학금 보너스. 당첨 안 되면 0 */
    public int getScholarshipBonus() { return scholarshipBonus; }

    /** @return 장학금에 당첨됐으면 true */
    public boolean isScholarshipHit() { return scholarshipBonus > 0; }

    /** @return 발생한 사건 (수정 불가). ctx.handleEvents에 넘긴다 */
    public Set<StatEvent> getEvents() { return events; }
}
