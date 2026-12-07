package cnu_game.common;

/**
 * 게임의 모든 수치 상수를 모아 둔 클래스.
 * <p>코드 곳곳에 숫자를 직접 쓰지 말고 반드시 여기에만 적는다.
 * "확정" 표시는 유스케이스에 적힌 값, "TODO"는 팀 합의 후 수정할 임시값이다.</p>
 */
public final class GameConfig {
    private GameConfig() {}

    // ----- 초기 스탯 (확정) -----
    /** 초기 체력 */
    public static final int INIT_HEALTH = 100;
    /** 초기 용돈 */
    public static final int INIT_MONEY = 0;
    /** 초기 지능 포인트 */
    public static final int INIT_INTEL_POINT = 0;
    /** 초기 지능 레벨 */
    public static final int INIT_INTEL_LEVEL = 1;
    /** 초기 학점 */
    public static final double INIT_GPA = 0.0;
    /** 초기 스트레스 */
    public static final int INIT_STRESS = 0;

    // ----- 상·하한 (확정) -----
    /** 체력 상한 (하한은 0) */
    public static final int MAX_HEALTH = 100;
    /** 스트레스 상한 (하한은 0). 도달 시 과부하 */
    public static final int MAX_STRESS = 100;
    /** 최대 학년 */
    public static final int MAX_GRADE = 4;

    // ----- 클리커 (확정) -----
    /** 전공서적 효과: 지능 포인트 획득 배율 */
    public static final double BOOK_INTEL_MULTIPLIER = 1.5;
    /** 장학금 신청서: 터치당 추가 용돈 당첨 확률 (3%) */
    public static final double SCHOLARSHIP_CHANCE = 0.03;
    /** 과부하 상태에서 지능 포인트/용돈 획득 비율 (50%) */
    public static final double OVERLOAD_GAIN_RATE = 0.5;
    /** 커피/약매알밥 지속 시간 (밀리초, 1분) */
    public static final long TIMED_ITEM_MILLIS = 60_000L;

    // ----- 보스전 (확정) -----
    /** 보스 격파 시 부여되는 학점 */
    public static final double BOSS_CLEAR_GPA = 4.5;
    /** AI 안경 발동 성공 시 공격력 배율 */
    public static final int AI_GLASSES_ATTACK_MULT = 100;

    // ----- 엔딩 (확정) -----
    /** 창업 엔딩 조건 용돈 (10만 원) */
    public static final int STARTUP_MONEY = 100000;

    // ----- 지능 레벨 / 학년 (확정: 학년별 최대 레벨 제한) -----
    /** 학년별 최대 지능 레벨. 인덱스 0 = 1학년. 레벨업은 현재 학년의 최대 레벨까지만 가능하다. */
    public static final int[] MAX_INTEL_LEVEL_BY_GRADE = {10, 20, 30, 40};
    /** 학년별 보스 레벨 (고정). 인덱스 0 = 1학년 */
    public static final int[] BOSS_LEVEL_BY_GRADE = {10, 20, 30, 40};

    // ----- 보스 (고정값, TODO: 팀 합의 후 수정) -----
    /** 학년별 보스 최대 체력 (임시값). 인덱스 0 = 1학년 */
    public static final int[] BOSS_MAX_HP_BY_GRADE = {1000, 2000, 3000, 4000};
    /** 학년별 보스 탄막 1회 피격 피해 (고정, 임시값). 지능 레벨 감소 적용 전 원본 피해 */
    public static final int[] BOSS_HIT_DAMAGE_BY_GRADE = {10, 12, 14, 16};

    // ----- 지능 레벨 -> 플레이어 공격력 (TODO: 팀 합의 후 수정) -----
    /** 지능 레벨 1 상승당 기술 데미지 증가율 (0.05 = 5%). 레벨 1은 증가 없음 */
    public static final double ATTACK_BONUS_PER_LEVEL = 0.05;

    // ----- 지능 레벨 -> 피격 피해 감소 (1~10단계, 천천히 감소) -----
    /** 피해 감소 단계 수 (1~10단계) */
    public static final int DAMAGE_REDUCTION_STEPS = 10;
    /** 피해 감소 1단계가 오르는 데 필요한 지능 레벨 수 (4레벨마다 1단계, 40레벨에서 10단계) */
    public static final int LEVELS_PER_REDUCTION_STEP = 4;
    /** 단계당 피해 감소율(%). 1단계는 0%, 10단계는 (10-1)*5 = 45% */
    public static final double REDUCTION_PERCENT_PER_STEP = 5.0;

    // ----- 보스 남은 체력 -> 학점 (보스 격파 전에 플레이어 체력이 0이 된 경우) -----
    /**
     * 등급별 학점. GradeLetter 선언 순서(A+, A, B+, B, C+, C, D+, D, F)와 같은 순서다.
     * 4.5 만점 기준이며, 팀 합의 후 값만 고치면 된다.
     */
    public static final double[] GRADE_POINT = {4.5, 4.0, 3.5, 3.0, 2.5, 2.0, 1.5, 1.0, 0.0};
    /**
     * 등급별 "보스 남은 체력(%) 상한". A+ ~ D 순서의 8개 값이다.
     * 남은 체력이 이 값 이하이면 해당 등급이고, 모두 초과하면 F(진급 불가)다.
     * 예) {0, 10, 20, ...}: 남은 체력 0%(격파)=A+, 10% 이하=A, 20% 이하=B+ ...
     */
    public static final double[] BOSS_REMAIN_LIMIT_PERCENT = {0, 10, 20, 30, 35, 40, 45, 50};
    /** 해당 학년 시작 레벨보다 지능 레벨이 1 높을 때마다 남은 체력 상한에 더해 주는 완화 수치(%p) */
    public static final double RELAX_PERCENT_PER_LEVEL = 1.5;
    /** 완화 수치의 최대치(%p). 학년 최대 레벨에서 보스에 도전하면 이 값에 가깝게 완화된다 */
    public static final double MAX_RELAX_PERCENT = 15.0;

    /** 병원행 시 차감되는 용돈 (임시값) */
    public static final int HOSPITAL_MONEY_PENALTY = 1000;
    /** 병원행 후 회복되는 체력 (임시값, 명세에 없어 가정) */
    public static final int HOSPITAL_RECOVER_HEALTH = 50;
    /** 장학금 3% 당첨 시 추가 용돈 (임시값) */
    public static final int SCHOLARSHIP_BONUS_MONEY = 100;
    /** AI 안경 발동 성공 확률 (임시값) */
    public static final double AI_GLASSES_SUCCESS_RATE = 0.5;

    /**
     * 아이템 가격을 반환한다. (임시값, 팀 합의 후 수정)
     *
     * @param item 가격을 조회할 아이템
     * @return 아이템 가격(용돈 단위)
     */
    public static int getPrice(ItemType item) {
        switch (item) {
            case COFFEE:           return 100;
            case ALBAP:            return 200;
            case MAJOR_BOOK:       return 1000;
            case SCHOLARSHIP_FORM: return 1500;
            case ENERGY_DRINK:     return 500;
            case SENIOR_ADVICE:    return 800;
            case AI_GLASSES:       return 2000;
            default:               return 0;
        }
    }

    /**
     * 해당 학년의 최대 지능 레벨을 반환한다.
     *
     * @param grade 학년(1~4)
     * @return 최대 지능 레벨 (1학년 10, 2학년 20, 3학년 30, 4학년 40)
     */
    public static int getMaxIntelLevel(int grade) {
        return MAX_INTEL_LEVEL_BY_GRADE[grade - 1];
    }

    /**
     * 해당 학년의 시작 지능 레벨을 반환한다. 전 학년의 최대 레벨과 같다.
     *
     * @param grade 학년(1~4)
     * @return 시작 지능 레벨 (1학년 1, 2학년 10, 3학년 20, 4학년 30)
     */
    public static int getMinIntelLevel(int grade) {
        return grade <= 1 ? INIT_INTEL_LEVEL : MAX_INTEL_LEVEL_BY_GRADE[grade - 2];
    }


    /**
     * 해당 학년 보스의 레벨을 반환한다. (고정)
     *
     * @param grade 학년(1~4)
     * @return 보스 레벨 (10 / 20 / 30 / 40)
     */
    public static int getBossLevel(int grade) {
        return BOSS_LEVEL_BY_GRADE[grade - 1];
    }

    /**
     * 해당 학년 보스의 최대 체력을 반환한다.
     *
     * @param grade 학년(1~4)
     * @return 보스 최대 체력
     */
    public static int getBossMaxHp(int grade) {
        return BOSS_MAX_HP_BY_GRADE[grade - 1];
    }

    /**
     * 지능 레벨이 반영된 기술 데미지를 계산한다.
     *
     * @param skillBasePower 기술의 기본 위력
     * @param intelLevel     현재 지능 레벨(1 이상)
     * @return 최종 데미지 (최소 1)
     */
    public static int getAttackDamage(int skillBasePower, int intelLevel) {
        double mult = 1.0 + Math.max(0, intelLevel - 1) * ATTACK_BONUS_PER_LEVEL;
        return Math.max(1, (int) Math.round(skillBasePower * mult));
    }

    /**
     * 지능 레벨에 따른 피해 감소 단계(1~10)를 반환한다.
     *
     * @param intelLevel 현재 지능 레벨(1 이상)
     * @return 피해 감소 단계 (1단계 = 감소 없음, 10단계 = 최대 감소)
     */
    public static int getReductionStep(int intelLevel) {
        int step = Math.max(0, intelLevel - 1) / LEVELS_PER_REDUCTION_STEP + 1;
        return Math.min(DAMAGE_REDUCTION_STEPS, step);
    }

    /**
     * 지능 레벨이 반영된 피격 피해를 계산한다. 고정 피해에서 감소율만큼 줄어든다.
     *
     * @param rawDamage  원본 피해(보스 고정 피해)
     * @param intelLevel 현재 지능 레벨(1 이상)
     * @return 실제로 받는 피해 (최소 1)
     */
    public static int getReducedDamage(int rawDamage, int intelLevel) {
        double reducePercent = (getReductionStep(intelLevel) - 1) * REDUCTION_PERCENT_PER_STEP;
        return Math.max(1, (int) Math.round(rawDamage * (1.0 - reducePercent / 100.0)));
    }

    /**
     * 학점 판정에 쓰는 완화 수치(%p)를 계산한다.
     * <p>해당 학년 시작 레벨보다 높을수록 커지며, 학년 최대 레벨에서 최대가 된다.</p>
     *
     * @param grade      현재 학년(1~4)
     * @param intelLevel 현재 지능 레벨(1 이상)
     * @return 완화 수치(%p)
     */
    public static double getRelaxPercent(int grade, int intelLevel) {
        int over = Math.max(0, intelLevel - getMinIntelLevel(grade));
        return Math.min(MAX_RELAX_PERCENT, over * RELAX_PERCENT_PER_LEVEL);
    }

    /**
     * 보스 남은 체력 비율과 학년, 지능 레벨로 학점 등급을 판정한다.
     * <p>지능 레벨이 높을수록 각 등급의 남은 체력 상한이 완화된다(Use Case 3, 6).</p>
     *
     * @param remainPercent 보스 남은 체력 비율(0~100, 격파 시 0)
     * @param grade         현재 학년(1~4)
     * @param intelLevel    현재 지능 레벨(1 이상)
     * @return 판정된 학점 등급 (F이면 진급 불가)
     */
    public static GradeLetter getGradeByBossRemain(double remainPercent, int grade, int intelLevel) {
        double relax = getRelaxPercent(grade, intelLevel);
        if (remainPercent <= 0) {
            return GradeLetter.A_PLUS; // 보스 격파
        }
        GradeLetter[] grades = GradeLetter.values();
        for (int i = 1; i < BOSS_REMAIN_LIMIT_PERCENT.length; i++) {
            if (remainPercent <= BOSS_REMAIN_LIMIT_PERCENT[i] + relax) {
                return grades[i];
            }
        }
        return GradeLetter.F;
    }

    /**
     * 보스 남은 체력 비율과 학년, 지능 레벨로 해당 학년 학점을 계산한다.
     *
     * @param remainPercent 보스 남은 체력 비율(0~100)
     * @param grade         현재 학년(1~4)
     * @param intelLevel    현재 지능 레벨(1 이상)
     * @return 학점 (0.0 ~ 4.5)
     */
    public static double getGpaByBossRemain(double remainPercent, int grade, int intelLevel) {
        return GRADE_POINT[getGradeByBossRemain(remainPercent, grade, intelLevel).ordinal()];
    }
    
    /** 미니게임 공통 플레이 제한 시간(ms) (임시값) */
    public static final int MINIGAME_PLAY_MILLIS = 15_000;
    /** 셔틀버스: 정류장 구간으로 인정하는 범위 (임시값) */
    public static final int SHUTTLE_SUCCESS_RANGE = 10;
    /** 출석: 성공으로 인정하는 반응 시간(ms) (임시값) */
    public static final int ATTENDANCE_REACTION_MILLIS = 800;
    /** 벼락치기: 문제당 답 선택 제한 시간(ms) (임시값) */
    public static final int CRAMMING_ANSWER_MILLIS = 3_000;
    /** 수강신청: 오픈 순간 클릭 허용 오차(ms) (임시값) */
    public static final int COURSE_CLICK_TOLERANCE_MILLIS = 200;

    /**
     * 미니게임 플레이 제한 시간을 반환한다.
     *
     * @param type 미니게임 종류
     * @return 제한 시간(ms)
     */
    public static int getMinigamePlayMillis(MinigameType type) {
        return MINIGAME_PLAY_MILLIS;
    }

    /**
     * 미니게임 성공 기준 점수를 반환한다. (임시값)
     *
     * @param type 미니게임 종류
     * @return 이 점수 이상이면 성공
     */
    public static int getMinigameSuccessScore(MinigameType type) {
        switch (type) {
            case SHUTTLE_BUS:         return 3;
            case ATTENDANCE:          return 3;
            case SEAT_GRAB:           return 20;
            case CRAMMING:            return 3;
            case COURSE_REGISTRATION: return 2;
            default:                  return 1;
        }
    }

    /**
     * 성공 보상 지능 포인트를 반환한다. (임시값)
     *
     * @param type 미니게임 종류
     * @return 지급할 지능 포인트
     */
    public static int getMinigameIntelReward(MinigameType type) {
        return 60;
    }

    /**
     * 성공 보상 체력 변화량을 반환한다. (임시값, UC5 6 "체력 증가")
     *
     * @param type 미니게임 종류
     * @return 체력 변화량(0 또는 양수)
     */
    public static int getMinigameSuccessHealthDelta(MinigameType type) {
       return 40;
    }

    /**
     * 성공 시 스트레스 변화량을 반환한다. (임시값, 음수 = 해소)
     *
     * @param type 미니게임 종류
     * @return 스트레스 변화량
     */
    public static int getMinigameSuccessStressDelta(MinigameType type) {
        return -10;
    }

    /**
     * 실패 패널티 체력 변화량을 반환한다. (임시값, UC5 5.1)
     *
     * @param type 미니게임 종류
     * @return 체력 변화량(0 또는 음수)
     */
    public static int getMinigameFailHealthDelta(MinigameType type) {
        switch (type) {
            case CRAMMING:    return -10;
            case ATTENDANCE:  return -5;
            case SHUTTLE_BUS: return -10;
            default:          return 0;
        }
    }

    /**
     * 실패 패널티 스트레스 변화량을 반환한다. (임시값, UC5 5.1)
     *
     * @param type 미니게임 종류
     * @return 스트레스 변화량(양수)
     */
    public static int getMinigameFailStressDelta(MinigameType type) {
        switch (type) {
            case SEAT_GRAB:           return 15;
            case COURSE_REGISTRATION: return 15;
            default:                  return 5;
        }
    }

    /**
     * 셔틀버스 정류장 구간 범위를 반환한다.
     *
     * @return 구간 범위
     */
    public static int getShuttleSuccessRange() {
        return SHUTTLE_SUCCESS_RANGE;
    }

    /**
     * 출석 성공 판정 반응 시간을 반환한다.
     *
     * @return 허용 반응 시간(ms)
     */
    public static int getAttendanceReactionMillis() {
        return ATTENDANCE_REACTION_MILLIS;
    }

    /**
     * 벼락치기 문제당 답 선택 제한 시간을 반환한다.
     *
     * @return 제한 시간(ms)
     */
    public static int getCrammingAnswerMillis() {
        return CRAMMING_ANSWER_MILLIS;
    }

    /**
     * 수강신청 오픈 순간 클릭 허용 오차를 반환한다.
     *
     * @return 허용 오차(ms)
     */
    public static int getCourseClickToleranceMillis() {
        return COURSE_CLICK_TOLERANCE_MILLIS;
    }
}
