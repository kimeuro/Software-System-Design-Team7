package cnu_game.common;

/**
 * 클리커 활동 장소.
 * <p>장소에 따라 터치 시 얻는 재화와 소모되는 스탯이 달라진다. (Use Case 2)</p>
 */

public enum Location {
    /** 도서관: 지능 포인트 +1, 스트레스 +1 */
    LIBRARY,
    /** 편의점: 용돈 +1, 체력 -1 */
    CONVENIENCE_STORE
}