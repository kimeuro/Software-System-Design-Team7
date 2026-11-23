package cnu_game.model;

import cnu_game.common.GameConfig;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
* 게임 전체 상태. 현재 학년, 학년별 학점, 병원행 횟수를 관리하고 화면 갱신을 알린다.
*/
public class GameState {
 private final Player player = new Player();
 /** 학년별 학점. 인덱스 1~4 사용, -1이면 미기록 */
 private final double[] gpaByGrade = new double[GameConfig.MAX_GRADE + 1];
 private final List<GameStateListener> listeners = new ArrayList<>();
 private int grade = 1;
 private int hospitalCount = 0;

 /** 1학년 상태로 게임 상태를 생성하고, 플레이어 변경 시 화면에 알리도록 연결한다. */
 public GameState() {
     Arrays.fill(gpaByGrade, -1);
     // Player가 바뀔 때마다 화면에 자동 알림
     player.setChangeListener(this::fireStatsChanged);
     // Player가 병원행/레벨 보정 시 현재 학년을 알 수 있게 연결
     player.setGradeSupplier(this::getGrade);
 }

 /** @return 플레이어 */
 public Player getPlayer() { return player; }

 // ----- 학년 -----

 /** @return 현재 학년(1~4) */
 public int getGrade() { return grade; }

 /**
  * 다음 학년으로 진급한다. 보스전 통과 시 보스전 담당(B)이 호출한다.
  * 4학년이면 아무 일도 하지 않는다.
  */
 public void promote() {
     if (grade < GameConfig.MAX_GRADE) {
         grade++;
         for (GameStateListener l : listeners) l.onGradeChanged(grade);
     }
 }

 /**
  * 학년을 직접 설정한다. (불러오기 UC1용) 1~4 범위로 보정한다.
  *
  * @param grade 설정할 학년
  */
 public void setGrade(int grade) {
     this.grade = Math.max(1, Math.min(GameConfig.MAX_GRADE, grade));
     for (GameStateListener l : listeners) l.onGradeChanged(this.grade);
 }

 // ----- 학점 -----

 /**
  * 해당 학년의 학점을 기록하고, 평균 학점을 Player에도 반영한다.
  * 보스전 종료 후 보스전 담당(B)이 호출한다.
  *
  * @param grade 학년(1~4)
  * @param gpa   학점
  */
 public void setGpa(int grade, double gpa) {
     gpaByGrade[grade] = gpa;
     player.setGpa(getAverageGpa());
 }

 /**
  * 해당 학년의 학점을 반환한다.
  *
  * @param grade 학년(1~4)
  * @return 학점. 미기록이면 0.0
  */
 public double getGpa(int grade) { return gpaByGrade[grade] < 0 ? 0.0 : gpaByGrade[grade]; }

 /**
  * 기록된 학년들의 평균 학점을 계산한다. (엔딩 판정용)
  *
  * @return 평균 학점. 기록이 없으면 0.0
  */
 public double getAverageGpa() {
     double sum = 0; int count = 0;
     for (int g = 1; g <= GameConfig.MAX_GRADE; g++) {
         if (gpaByGrade[g] >= 0) { sum += gpaByGrade[g]; count++; }
     }
     return count == 0 ? 0.0 : sum / count;
 }

 // ----- 병원행 횟수 (유급/병원 엔딩 조건용) -----

 /** @return 지금까지의 병원행 횟수 */
 public int getHospitalCount() { return hospitalCount; }

 /** 병원행 횟수를 1 증가시킨다. */
 public void increaseHospitalCount() { hospitalCount++; }

 // ----- 초기화 (UC1 3.1, UC7 5) -----

 /** 학년, 학점, 병원행 횟수, 플레이어 스탯을 모두 1학년 초기 상태로 되돌린다. */
 public void reset() {
     grade = 1;
     hospitalCount = 0;
     Arrays.fill(gpaByGrade, -1);
     player.reset();
     for (GameStateListener l : listeners) l.onGradeChanged(grade);
 }

 // ----- 리스너 -----

 /**
  * 화면 갱신 리스너를 등록한다.
  *
  * @param l 등록할 리스너
  */
 public void addListener(GameStateListener l) { listeners.add(l); }

 /** 등록된 모든 리스너에게 스탯 변경을 알린다. */
 public void fireStatsChanged() {
     for (GameStateListener l : listeners) l.onStatsChanged(player);
 }

 /**
  * 등록된 모든 리스너에게 아이템 효과 변경을 알린다.
  *
  * @param effects 아이템 효과 관리자
  */
 public void fireEffectsChanged(ItemEffectManager effects) {
     for (GameStateListener l : listeners) l.onEffectsChanged(effects);
 }
}