// ===== cnu_game/model/save/SaveData.java =====
package cnu_game.model.save;

import cnu_game.common.ItemType;
import java.util.Collections;
import java.util.Map;

/**
 * 저장 파일에 기록되는 값 묶음. 읽기 전용이다.
 * {@link SaveService}가 게임 상태에서 만들고, 다시 게임 상태로 되돌린다.
 */
public class SaveData {

    /** 학년(1~4) */
    private final int grade;
    /** 체력 */
    private final int health;
    /** 용돈 */
    private final int money;
    /** 지능 포인트 */
    private final int intelPoint;
    /** 지능 레벨 */
    private final int intelLevel;
    /** 스트레스 */
    private final int stress;
    /** 병원행 횟수 */
    private final int hospitalCount;
    /** 기록된 학년별 학점 (키: 학년) */
    private final Map<Integer, Double> gpaByGrade;
    /** 아이템 효과 스냅샷 (TIMED는 남은 ms, 나머지는 1) */
    private final Map<ItemType, Long> effects;

    /**
     * 저장 데이터를 만든다.
     *
     * @param grade 학년
     * @param health 체력
     * @param money 용돈
     * @param intelPoint 지능 포인트
     * @param intelLevel 지능 레벨
     * @param stress 스트레스
     * @param hospitalCount 병원행 횟수
     * @param gpaByGrade 기록된 학년별 학점
     * @param effects 아이템 효과 스냅샷
     */
    public SaveData(int grade, int health, int money, int intelPoint, int intelLevel, int stress,
                    int hospitalCount, Map<Integer, Double> gpaByGrade, Map<ItemType, Long> effects) {
        this.grade = grade;
        this.health = health;
        this.money = money;
        this.intelPoint = intelPoint;
        this.intelLevel = intelLevel;
        this.stress = stress;
        this.hospitalCount = hospitalCount;
        this.gpaByGrade = Collections.unmodifiableMap(gpaByGrade);
        this.effects = Collections.unmodifiableMap(effects);
    }

    /** @return 학년 */
    public int getGrade() { return grade; }

    /** @return 체력 */
    public int getHealth() { return health; }

    /** @return 용돈 */
    public int getMoney() { return money; }

    /** @return 지능 포인트 */
    public int getIntelPoint() { return intelPoint; }

    /** @return 지능 레벨 */
    public int getIntelLevel() { return intelLevel; }

    /** @return 스트레스 */
    public int getStress() { return stress; }

    /** @return 병원행 횟수 */
    public int getHospitalCount() { return hospitalCount; }

    /** @return 기록된 학년별 학점 (수정 불가) */
    public Map<Integer, Double> getGpaByGrade() { return gpaByGrade; }

    /** @return 아이템 효과 스냅샷 (수정 불가) */
    public Map<ItemType, Long> getEffects() { return effects; }
}
