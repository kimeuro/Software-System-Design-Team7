package cnu_game.common;

/**
 * 게임 엔딩 종류. (Use Case 7)
 */

public enum EndingType {
    // ----- 졸업 계열 -----
    /** 대기업 취업 엔딩 (평균 학점 4.5) */
    BIG_COMPANY,
    /** 중견기업 취업 엔딩 (평균 학점 4.4 이하) */
    MME,
    /** 중소기업 취업 엔딩 (평균 학점 3.5 이하) */
    SME,
    /** 쉬었음 청년 엔딩 (평균 학점 2.5 이하) */
    RESTING_YOUTH,
    /** 전대 후문 창업 엔딩 (클리어 시 용돈 100만 원 이상) */
    STARTUP,

    // ----- 중도 특수 엔딩 -----
    /** 퇴학 엔딩 (AI 안경 발동 실패) */
    EXPELLED,
    /** 과로/병원 엔딩 (체력 0) */
    HOSPITAL_OVERWORK,
    /** 탈모 엔딩 (스트레스 100) */
    HAIR_LOSS
}