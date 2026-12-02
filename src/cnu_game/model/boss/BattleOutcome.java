package cnu_game.model.boss;

import cnu_game.common.GradeLetter;

/**
 * 보스전 결과(학점 판정). 불변 객체다.
 */
public class BattleOutcome {

    /** 보스를 격파했는지 여부. */
    private final boolean defeated;
    /** 보스 남은 체력 비율(0~100). */
    private final double remainPercent;
    /** 학점 등급. */
    private final GradeLetter letter;
    /** 학점. */
    private final double gpa;

    /**
     * 결과를 만든다.
     *
     * @param defeated      격파 여부
     * @param remainPercent 보스 남은 체력 비율
     * @param letter        학점 등급
     * @param gpa           학점
     */
    public BattleOutcome(boolean defeated, double remainPercent, GradeLetter letter, double gpa) {
        this.defeated = defeated;
        this.remainPercent = remainPercent;
        this.letter = letter;
        this.gpa = gpa;
    }

    /**
     * 격파 여부를 반환한다.
     *
     * @return 격파했으면 true
     */
    public boolean isDefeated() {
        return defeated;
    }

    /**
     * 보스 남은 체력 비율을 반환한다.
     *
     * @return 남은 체력(%)
     */
    public double getRemainPercent() {
        return remainPercent;
    }

    /**
     * 학점 등급을 반환한다.
     *
     * @return 등급
     */
    public GradeLetter getLetter() {
        return letter;
    }

    /**
     * 화면 표시용 등급 문자열을 반환한다. (예: A+, B)
     *
     * @return 등급 문자열
     */
    public String getLetterText() {
        return letter.name().replace("_PLUS", "+");
    }

    /**
     * 학점을 반환한다.
     *
     * @return 학점
     */
    public double getGpa() {
        return gpa;
    }

    /**
     * 진급 가능 여부를 반환한다. F면 진급할 수 없다.
     *
     * @return 진급 가능하면 true
     */
    public boolean isPromoted() {
        return letter != GradeLetter.F;
    }
}
