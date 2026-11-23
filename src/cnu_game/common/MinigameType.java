package cnu_game.common;

/**
 * 캠퍼스 미니게임 종류. (Use Case 5)
 */

public enum MinigameType {
    /** 셔틀버스 타기: 이동하는 버스 타이밍에 맞춰 터치 */
    SHUTTLE_BUS,
    /** 출석 체크: 교수의 호명 타이밍에 반응 터치 */
    ATTENDANCE,
    /** 중도 자리 잡기: 열람실 빈자리를 먼저 터치 */
    SEAT_GRAB,
    /** 벼락치기 암기: 용어/숫자를 외운 뒤 정답 선택 */
    CRAMMING,
    /** 수강신청 대전: 정해진 시작 순간에 화면 터치 */
    COURSE_REGISTRATION
}