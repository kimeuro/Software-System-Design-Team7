package cnu_game.model;

import cnu_game.common.GameConfig;
import cnu_game.common.StatEvent;

import java.util.EnumSet;
import java.util.Set;
import java.util.function.IntSupplier;

/**
 * 캐릭터 스탯(체력, 용돈, 지능 포인트, 지능 레벨, 학점, 스트레스).
 * <p>다른 유스케이스는 필드를 직접 고치지 않고 이 클래스의 메서드만 사용한다.
 * 상·하한 보정, 과부하, 병원행 처리는 모두 여기서 한다. (Use Case 2)</p>
 *
 * <pre>
 * Set&lt;StatEvent&gt; ev = player.changeHealth(-1);
 * ctx.handleEvents(ev);
 * </pre>
 */
public class Player {
    private int health, money, intelPoint, intelLevel, stress;
    private double gpa;
    private Runnable changeListener = () -> {};
    /** 현재 학년 조회용. GameState가 연결하며, 연결 전에는 1학년으로 본다. */
    private IntSupplier gradeSupplier = () -> 1;

    /** 1학년 초기 스탯으로 플레이어를 생성한다. */
    public Player() { reset(); }

    // ----- 조회 -----

    /** @return 현재 체력(0~100) */
    public int getHealth()     { return health; }

    /** @return 현재 용돈 */
    public int getMoney()      { return money; }

    /** @return 현재 지능 포인트 */
    public int getIntelPoint() { return intelPoint; }

    /** @return 현재 지능 레벨 */
    public int getIntelLevel() { return intelLevel; }

    /** @return 현재 스트레스(0~100) */
    public int getStress()     { return stress; }

    /** @return 현재 표시용 학점(기록된 학년의 평균) */
    public double getGpa()     { return gpa; }

    /** @return 스트레스가 최대치(100)인 과부하 상태이면 true */
    public boolean isOverloaded() { return stress >= GameConfig.MAX_STRESS; }

    // ----- 변경 (delta는 +/- 모두 가능) -----

    /**
     * 체력을 변경한다. 0~최대 체력 범위로 보정하며, 0이 되면 병원 페널티까지 적용한다.
     *
     * @param delta 체력 변화량(+/-)
     * @return 발생한 사건 집합. 체력이 0이 되면 {@link StatEvent#HOSPITAL} 포함, 없으면 빈 Set
     */
    public Set<StatEvent> changeHealth(int delta) {
        Set<StatEvent> events = EnumSet.noneOf(StatEvent.class);
        health = clamp(health + delta, 0, GameConfig.MAX_HEALTH);
        if (health == 0) {
            applyHospitalPenalty();
            events.add(StatEvent.HOSPITAL);
        }
        notifyChanged();
        return events;
    }

    /**
     * 스트레스를 변경한다. 0~최대 스트레스 범위로 보정한다.
     *
     * @param delta 스트레스 변화량(+/-)
     * @return 이번 변경으로 과부하가 시작되면 {@link StatEvent#OVERLOAD_STARTED} 포함, 없으면 빈 Set
     */
    public Set<StatEvent> changeStress(int delta) {
        Set<StatEvent> events = EnumSet.noneOf(StatEvent.class);
        boolean wasOverloaded = isOverloaded();
        stress = clamp(stress + delta, 0, GameConfig.MAX_STRESS);
        if (isOverloaded() && !wasOverloaded) {
            events.add(StatEvent.OVERLOAD_STARTED);
        }
        notifyChanged();
        return events;
    }

    /**
     * 지능 포인트를 더하거나 뺀다. 0 미만으로는 내려가지 않는다.
     *
     * @param amount 증감량(+/-)
     */
    public void addIntelPoint(int amount) {
        intelPoint = Math.max(0, intelPoint + amount);
        notifyChanged();
    }

    /**
     * 용돈을 더하거나 뺀다. 0 미만으로는 내려가지 않는다.
     *
     * @param amount 증감량(+/-)
     */
    public void addMoney(int amount) {
        money = Math.max(0, money + amount);
        notifyChanged();
    }

    /**
     * 용돈을 사용한다.
     *
     * @param amount 사용할 금액
     * @return 용돈이 충분해 차감했으면 true, 부족하면 false(차감하지 않음)
     */
    public boolean spendMoney(int amount) {
        if (money < amount) return false;
        money -= amount;
        notifyChanged();
        return true;
    }

    // ----- 레벨업(UC3) / 학점 표시용 -----

    /**
     * 지능 레벨을 직접 설정한다. 현재 학년의 레벨 범위(최소~최대)로 보정한다.
     *
     * @param level 설정할 지능 레벨
     */
    public void setIntelLevel(int level) {
        int grade = gradeSupplier.getAsInt();
        intelLevel = clamp(level, GameConfig.getMinIntelLevel(grade), GameConfig.getMaxIntelLevel(grade));
        notifyChanged();
    }

    /**
     * 지능 포인트를 직접 설정한다. 0 미만이면 0으로 보정한다.
     *
     * @param point 설정할 지능 포인트
     */
    public void setIntelPoint(int point) { intelPoint = Math.max(0, point); notifyChanged(); }

    /**
     * 표시용 학점을 설정한다. 보통 {@link GameState#setGpa(int, double)}를 통해 갱신된다.
     *
     * @param gpa 학점
     */
    public void setGpa(double gpa) { this.gpa = gpa; notifyChanged(); }

    // ----- 불러오기(UC1)용: 값을 통째로 설정 -----

    /**
     * 저장된 값으로 모든 스탯을 한 번에 설정한다. 각 값은 상·하한으로 보정한다.
     *
     * @param health     체력
     * @param money      용돈
     * @param intelPoint 지능 포인트
     * @param intelLevel 지능 레벨
     * @param gpa        학점
     * @param stress     스트레스
     */
    public void load(int health, int money, int intelPoint, int intelLevel, double gpa, int stress) {
        this.health = clamp(health, 0, GameConfig.MAX_HEALTH);
        this.money = Math.max(0, money);
        this.intelPoint = Math.max(0, intelPoint);
        this.intelLevel = Math.max(1, intelLevel);
        this.gpa = gpa;
        this.stress = clamp(stress, 0, GameConfig.MAX_STRESS);
        notifyChanged();
    }

    /** 1학년 초기 스탯으로 되돌린다. (UC1 3.1, UC7 5) */
    public void reset() {
        load(GameConfig.INIT_HEALTH, GameConfig.INIT_MONEY, GameConfig.INIT_INTEL_POINT,
             GameConfig.INIT_INTEL_LEVEL, GameConfig.INIT_GPA, GameConfig.INIT_STRESS);
    }

    // ----- 내부 -----

    /**
     * 병원행 페널티를 적용한다. (UC2 5.2.1)
     * <p>지능 레벨은 절반으로 줄되 현재 학년의 시작 레벨 아래로는 내려가지 않는다.
     * 스트레스는 100, 용돈은 차감, 체력은 회복 체력으로 설정한다.</p>
     */
    private void applyHospitalPenalty() {
        intelLevel = GameConfig.getLevelAfterHospital(gradeSupplier.getAsInt(), intelLevel);
        stress = GameConfig.MAX_STRESS;
        money = Math.max(0, money - GameConfig.HOSPITAL_MONEY_PENALTY);
        health = GameConfig.HOSPITAL_RECOVER_HEALTH;  // TODO: 병원 후 체력, 팀 합의
    }

    /**
     * 스탯 변경 시 호출할 동작을 등록한다. GameState가 화면 알림용으로 연결한다.
     *
     * @param r 변경 시 실행할 동작
     */
    void setChangeListener(Runnable r) { this.changeListener = r; }

    /**
     * 현재 학년을 알려 주는 공급자를 등록한다. GameState가 연결한다.
     *
     * @param supplier 현재 학년을 반환하는 공급자
     */
    void setGradeSupplier(IntSupplier supplier) { this.gradeSupplier = supplier; }

    /** 등록된 변경 리스너를 실행한다. */
    private void notifyChanged() { changeListener.run(); }

    /** 값을 min~max 범위로 보정한다. */
    private static int clamp(int v, int min, int max) { return Math.max(min, Math.min(max, v)); }
}