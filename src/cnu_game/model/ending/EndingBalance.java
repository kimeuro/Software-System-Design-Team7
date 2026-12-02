package cnu_game.model.ending;

/**
 * 엔딩 판정 경계값. GameConfig에 없는 값이라 임시로 둔다. 팀 합의 후 GameConfig로 옮긴다.
 */
public final class EndingBalance {

    /** 인스턴스화를 막는 생성자. */
    private EndingBalance() {
    }

    /** 대기업: 평균 학점이 이 값 이상. */
    public static final double BIG_COMPANY_MIN_GPA = 4.5;
    /** 중견기업: 평균 학점이 이 값 초과. */
    public static final double MME_ABOVE_GPA = 3.5;
    /** 중소기업: 평균 학점이 이 값 초과. 이하면 쉬었음 청년. */
    public static final double SME_ABOVE_GPA = 2.5;
}
