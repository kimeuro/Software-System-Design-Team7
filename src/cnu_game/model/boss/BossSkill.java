package cnu_game.model.boss;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * 플레이어가 보스에게 쓰는 전투 기술.
 */
public class BossSkill {

    /** 기술 이름. */
    private final String name;
    /** 기본 위력. */
    private final int basePower;
    /** 명중 확률(0.0~1.0). */
    private final double hitChance;

    /**
     * 기술을 만든다.
     *
     * @param name      기술 이름
     * @param basePower 기본 위력
     * @param hitChance 명중 확률
     */
    public BossSkill(String name, int basePower, double hitChance) {
        this.name = name;
        this.basePower = basePower;
        this.hitChance = hitChance;
    }

    /**
     * 기본 기술 목록(벼락치기, 열공)을 만든다.
     *
     * @return 기술 목록
     */
    public static List<BossSkill> createDefaultSkills() {
        List<BossSkill> list = new ArrayList<>();
        list.add(new BossSkill(BossBalance.SKILL_CRAM, BossBalance.CRAM_POWER, BossBalance.CRAM_HIT_CHANCE));
        list.add(new BossSkill(BossBalance.SKILL_STUDY, BossBalance.STUDY_POWER, BossBalance.STUDY_HIT_CHANCE));
        return list;
    }

    /**
     * 명중 여부를 굴린다.
     *
     * @param rnd 난수 생성기
     * @return 명중하면 true
     */
    public boolean rollHit(Random rnd) {
        return rnd.nextDouble() < hitChance;
    }

    /**
     * 벼락 연출을 쓰는 기술인지 확인한다.
     *
     * @return 벼락치기이면 true
     */
    public boolean isLightning() {
        return BossBalance.SKILL_CRAM.equals(name);
    }

    /**
     * 기술 이름을 반환한다.
     *
     * @return 기술 이름
     */
    public String getName() {
        return name;
    }

    /**
     * 기본 위력을 반환한다.
     *
     * @return 기본 위력
     */
    public int getBasePower() {
        return basePower;
    }

    /**
     * 명중 확률을 반환한다.
     *
     * @return 명중 확률
     */
    public double getHitChance() {
        return hitChance;
    }
}
