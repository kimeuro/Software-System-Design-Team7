package cnu_game.common;

/**
 * 학점 등급. (Use Case 6)
 * <p>등급별 학점과 보스 남은 체력 기준은 {@link GameConfig}의 GRADE_POINT, BOSS_REMAIN_LIMIT_PERCENT에서 정한다.
 * 선언 순서(A_PLUS ~ F)가 GameConfig 배열의 인덱스와 같으므로 순서를 바꾸지 않는다.</p>
 */

public enum GradeLetter { A_PLUS, A, B_PLUS, B, C_PLUS, C, D_PLUS, D, F }
