package cnu_game.model.boss;

import cnu_game.common.GameConfig;
import cnu_game.common.GradeLetter;

import java.util.Random;

/**
 * 한 번의 보스전 상태와 규칙. Swing에 의존하지 않는다.
 * 보스전 체력은 Player.health와 별개이며, 보스전 중에는 Player를 건드리지 않는다.
 */
public class BossBattleModel {

    /** 난수 생성기. */
    private final Random rnd = new Random();
    /** 학년(1~4). */
    private final int grade;
    /** 입장 시 지능 레벨. */
    private final int level;
    /** 보스 최대 체력. */
    private final int bossMaxHp;
    /** 에너지드링크 보유 여부. */
    private final boolean energyOwned;
    /** 선배의 조언 보유 여부. */
    private final boolean seniorOwned;
    /** AI 안경 발동 여부. */
    private final boolean glassesActive;

    /** 보스 현재 체력. */
    private int bossHp;
    /** 플레이어 현재 체력. */
    private int playerHp;
    /** 남은 추가 목숨. */
    private int extraLives;
    /** 에너지드링크 무효 남은 시간(ms). */
    private long energyRemainMs;
    /** 피격 후 무적 남은 시간(ms). */
    private long hitCooldownMs;
    /** 현재 단계. */
    private BattlePhase phase = BattlePhase.PLAYER_ATTACK;

    /**
     * 전투를 준비한다.
     *
     * @param grade         학년(1~4)
     * @param level         지능 레벨
     * @param energyDrink   에너지드링크 사용 여부
     * @param seniorAdvice  선배의 조언 사용 여부
     * @param glassesActive AI 안경 발동 여부
     */
    public BossBattleModel(int grade, int level, boolean energyDrink, boolean seniorAdvice,
                           boolean glassesActive) {
        this.grade = grade;
        this.level = level;
        this.bossMaxHp = GameConfig.getBossMaxHp(grade);
        this.bossHp = bossMaxHp;
        this.playerHp = BossBalance.PLAYER_MAX_HP;
        this.energyOwned = energyDrink;
        this.seniorOwned = seniorAdvice;
        this.glassesActive = glassesActive;
        this.extraLives = seniorAdvice ? BossBalance.EXTRA_LIFE_COUNT : 0;
        this.energyRemainMs = energyDrink ? BossBalance.ENERGY_DRINK_IMMUNE_MS : 0L;
    }

    /**
     * 플레이어가 기술로 공격한다. 공격 후 보스가 쓰러지면 END, 아니면 BOSS_ATTACK 단계가 된다.
     *
     * @param skill 사용한 기술
     * @return 보스에게 준 피해. 빗나가면 0
     */
    public int playerAttack(BossSkill skill) {
        if (phase != BattlePhase.PLAYER_ATTACK) {
            return 0;
        }
        if (!skill.rollHit(rnd)) {
            phase = BattlePhase.BOSS_ATTACK;
            return 0;
        }
        int dmg = GameConfig.getAttackDamage(skill.getBasePower(), level);
        if (glassesActive) {
            dmg *= GameConfig.AI_GLASSES_ATTACK_MULT;
        }
        bossHp = Math.max(0, bossHp - dmg);
        phase = bossHp <= 0 ? BattlePhase.END : BattlePhase.BOSS_ATTACK;
        return dmg;
    }

    /** 회피 단계를 시작한다. 무적 시간을 초기화한다. */
    public void startDodge() {
        hitCooldownMs = 0L;
    }

    /**
     * 회피 중 시간을 진행시킨다.
     *
     * @param dtMs 경과 시간(ms)
     */
    public void advance(long dtMs) {
        hitCooldownMs = Math.max(0L, hitCooldownMs - dtMs);
        energyRemainMs = Math.max(0L, energyRemainMs - dtMs);
    }

    /**
     * 탄막에 맞았을 때 처리한다. 무적 중이면 피해가 없다.
     *
     * @return 실제로 피해를 입었으면 true
     */
    public boolean onHit(double damageMult) {
        if (isInvulnerable() || phase == BattlePhase.END) {
            return false;
        }
        int raw = GameConfig.BOSS_HIT_DAMAGE_BY_GRADE[grade - 1];
        playerHp -= Math.max(1, (int) Math.round(GameConfig.getReducedDamage(raw, level) * damageMult));
        hitCooldownMs = BossBalance.HIT_COOLDOWN_MS;
        if (playerHp <= 0) {
            if (extraLives > 0) {
                extraLives--;
                playerHp = BossBalance.PLAYER_MAX_HP;
            } else {
                playerHp = 0;
                phase = BattlePhase.END;
            }
        }
        return true;
    }
    
    public boolean onHit() {
        return onHit(1.0);
    }


    /** 회피 단계를 마친다. 살아 있으면 다시 공격 단계가 된다. */
    public void finishDodge() {
        if (phase == BattlePhase.BOSS_ATTACK) {
            phase = BattlePhase.PLAYER_ATTACK;
        }
    }

    /**
     * 피해를 받지 않는 상태인지 확인한다. (피격 무적 또는 에너지드링크)
     *
     * @return 무적이면 true
     */
    public boolean isInvulnerable() {
        return hitCooldownMs > 0 || energyRemainMs > 0;
    }

    /**
     * 에너지드링크 효과가 남아 있는지 확인한다.
     *
     * @return 남아 있으면 true
     */
    public boolean isEnergyActive() {
        return energyRemainMs > 0;
    }

    /**
     * 이번 전투에 적용된 아이템 설명을 만든다.
     *
     * @return 아이템 설명 문자열
     */
    public String getBuffSummary() {
        StringBuilder sb = new StringBuilder();
        if (energyOwned) {
            sb.append("에너지드링크: 회피 중 피해 무효 ")
              .append(BossBalance.ENERGY_DRINK_IMMUNE_MS / 1000).append("초\n");
        }
        if (seniorOwned) {
            sb.append("선배의 조언: 목숨 +").append(BossBalance.EXTRA_LIFE_COUNT)
              .append(" (남은 ").append(extraLives).append(")\n");
        }
        if (glassesActive) {
            sb.append("AI 안경: 공격력 ").append(GameConfig.AI_GLASSES_ATTACK_MULT).append("배\n");
        }
        return sb.length() == 0 ? "사용 중인 아이템이 없습니다." : sb.toString();
    }

    /**
     * 전투 결과를 계산한다. 전투가 끝난 뒤에 호출한다.
     *
     * @return 결과
     */
    public BattleOutcome getOutcome() {
        double remain = bossHp * 100.0 / bossMaxHp;
        GradeLetter letter = GameConfig.getGradeByBossRemain(remain, grade, level);
        boolean defeated = bossHp <= 0;
        double gpa = defeated ? GameConfig.BOSS_CLEAR_GPA
                : GameConfig.getGpaByBossRemain(remain, grade, level);
        return new BattleOutcome(defeated, remain, letter, gpa);
    }

    /**
     * 학년을 반환한다.
     *
     * @return 학년
     */
    public int getGrade() {
        return grade;
    }

    /**
     * 보스 현재 체력을 반환한다.
     *
     * @return 보스 체력
     */
    public int getBossHp() {
        return bossHp;
    }

    /**
     * 보스 최대 체력을 반환한다.
     *
     * @return 최대 체력
     */
    public int getBossMaxHp() {
        return bossMaxHp;
    }

    /**
     * 플레이어 현재 체력을 반환한다.
     *
     * @return 플레이어 체력
     */
    public int getPlayerHp() {
        return playerHp;
    }

    /**
     * 플레이어 최대 체력을 반환한다.
     *
     * @return 최대 체력
     */
    public int getPlayerMaxHp() {
        return BossBalance.PLAYER_MAX_HP;
    }

    /**
     * 현재 단계를 반환한다.
     *
     * @return 단계
     */
    public BattlePhase getPhase() {
        return phase;
    }
}
