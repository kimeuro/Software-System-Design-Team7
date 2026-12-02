package cnu_game.model.ending;

import cnu_game.common.EndingType;
import cnu_game.common.GameConfig;

/**
 * 엔딩 판정과 엔딩 문구. Swing에 의존하지 않는다.
 * 우선순위: 창업 &gt; 평균 학점 구간. (중도 엔딩은 start(type)으로 바로 들어온다.)
 */
public final class EndingJudge {

    /** 인스턴스화를 막는 생성자. */
    private EndingJudge() {
    }

    /**
     * 4학년 클리어 후 엔딩을 판정한다.
     *
     * @param averageGpa 평균 학점
     * @param money      현재 용돈
     * @return 엔딩 종류
     */
    public static EndingType judgeClear(double averageGpa, int money) {
        if (money >= GameConfig.STARTUP_MONEY) {
            return EndingType.STARTUP;
        }
        if (averageGpa >= EndingBalance.BIG_COMPANY_MIN_GPA) {
            return EndingType.BIG_COMPANY;
        }
        if (averageGpa > EndingBalance.MME_ABOVE_GPA) {
            return EndingType.MME;
        }
        if (averageGpa > EndingBalance.SME_ABOVE_GPA) {
            return EndingType.SME;
        }
        return EndingType.RESTING_YOUTH;
    }

    /**
     * 엔딩 제목을 반환한다.
     *
     * @param type 엔딩 종류
     * @return 제목
     */
    public static String getTitle(EndingType type) {
        switch (type) {
            case BIG_COMPANY: return "대기업 합격!";
            case MME: return "중견기업 취업";
            case SME: return "중소기업 취업";
            case RESTING_YOUTH: return "쉬었음 청년";
            case STARTUP: return "전대 후문 창업";
            case EXPELLED: return "퇴학";
            case HOSPITAL_OVERWORK: return "과로로 병원행";
            case HAIR_LOSS: return "탈모";
            default: return "엔딩";
        }
    }

    /**
     * 엔딩 설명을 반환한다.
     *
     * @param type 엔딩 종류
     * @return 설명
     */
    public static String getDescription(EndingType type) {
        switch (type) {
            case BIG_COMPANY: return "완벽한 학점으로 졸업해 모두가 부러워하는 대기업에 들어갔다.";
            case MME: return "무난하게 졸업하고 탄탄한 중견기업에 자리를 잡았다.";
            case SME: return "아쉬운 학점이지만 중소기업에서 첫 사회생활을 시작한다.";
            case RESTING_YOUTH: return "졸업은 했지만 갈 곳이 없다. 일단 좀 쉬기로 했다.";
            case STARTUP: return "모은 용돈으로 전대 후문에 가게를 열었다. 오늘도 손님이 줄을 선다.";
            case EXPELLED: return "AI 안경이 발동하지 않았다. 부정행위가 들통나 퇴학당했다.";
            case HOSPITAL_OVERWORK: return "너무 무리했다. 눈을 떠 보니 병원 천장이다.";
            case HAIR_LOSS: return "스트레스가 한계를 넘었다. 머리카락이 한 움큼씩 빠진다.";
            default: return "";
        }
    }
}
