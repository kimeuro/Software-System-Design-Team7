package cnu_game.model.boss;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * 학년별 보스 탄막 패턴.
 * <ul>
 *   <li>1학년: 교양필수 책이 상하좌우에서 날아온다.</li>
 *   <li>2학년: 숟가락이 일정 시간 플레이어를 따라온다.</li>
 *   <li>3학년: 1KB, 1MB, 1GB가 상하좌우와 조준으로 날아온다. 단위가 클수록 피해가 크다.</li>
 *   <li>4학년: 불덩이가 상하좌우, 조준, 유도로 날아온다. 맞으면 스택이 쌓인다.</li>
 * </ul>
 */
public class BossPattern {

    /** 종류: 위에서 아래로. */
    private static final int FROM_TOP = 0;
    /** 종류: 아래에서 위로. */
    private static final int FROM_BOTTOM = 1;
    /** 종류: 왼쪽에서 오른쪽으로. */
    private static final int FROM_LEFT = 2;
    /** 종류: 오른쪽에서 왼쪽으로. */
    private static final int FROM_RIGHT = 3;
    /** 종류: 생성 순간의 플레이어 위치를 조준해 직진. */
    private static final int KIND_AIMED = 4;
    /** 종류: 일정 시간 플레이어를 따라감. */
    private static final int KIND_HOMING = 5;

    /** 화면 밖에서 생성할 때의 거리. */
    private static final double SPAWN_MARGIN = 20.0;
    /** 유도 탄막 속도 비율. */
    private static final double HOMING_SPEED_RATE = 0.8;
    /** 유도 시간(초). */
    private static final double HOMING_SEC = 3.0;
    /** 유도 회전 속도(라디안/초). */
    private static final double HOMING_TURN_RATE = 1.8;

    /** 1학년 책 반지름. */
    private static final int BOOK_RADIUS = 10;
    /** 2학년 숟가락 반지름. */
    private static final int SPOON_RADIUS = 8;
    /** 3학년 단위별 반지름(KB, MB, GB). */
    private static final int[] DATA_RADIUS = {8, 10, 12};
    /** 3학년 단위별 피해 배율(KB, MB, GB). */
    private static final double[] DATA_DAMAGE_MULT = {1.0, 3.0, 5.0};
    /** 3학년 KB가 나올 확률. */
    private static final double DATA_KB_CHANCE = 0.33;
    /** 3학년 MB가 나올 확률(누적비율 0.9까지). GB는 나머지. */
    private static final double DATA_MB_UNTIL = 0.66;
    /** 4학년 불덩이 반지름. */
    private static final int FIRE_RADIUS = 8;

    /** 이 패턴의 학년(1~4). */
    private final int grade;

    /**
     * 학년에 맞는 패턴을 만든다.
     *
     * @param grade 학년(1~4)
     */
    public BossPattern(int grade) {
        this.grade = Math.max(1, Math.min(4, grade));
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
     * 회피 시간을 반환한다.
     *
     * @return 회피 시간(ms)
     */
    public long getDurationMs() {
        return BossBalance.DODGE_DURATION_MS[grade - 1];
    }

    /**
     * 탄막 생성 간격을 반환한다.
     *
     * @return 생성 간격(ms)
     */
    public long getSpawnIntervalMs() {
        return BossBalance.SPAWN_INTERVAL_MS[grade - 1];
    }

    /**
     * 한 번에 생성할 탄막들을 만든다.
     *
     * @param px  플레이어 x
     * @param py  플레이어 y
     * @param rnd 난수 생성기
     * @return 새 탄막 목록
     */
    public List<Bullet> spawn(double px, double py, Random rnd) {
        List<Bullet> list = new ArrayList<>();
        int count = BossBalance.BULLETS_PER_SPAWN[grade - 1];
        for (int i = 0; i < count; i++) {
            list.add(spawnOne(px, py, rnd));
        }
        return list;
    }

    /** 학년 규칙에 맞는 탄막 1발을 만든다. */
    private Bullet spawnOne(double px, double py, Random rnd) {
        double speed = BossBalance.BULLET_SPEED[grade - 1];
        switch (grade) {
            case 1:
                return make(rnd.nextInt(4), px, py, rnd, speed, BOOK_RADIUS,
                        Bullet.Type.values()[rnd.nextInt(3)], 1.0, false);
            case 2:
                return make(KIND_HOMING, px, py, rnd, speed, SPOON_RADIUS,
                        Bullet.Type.PENCIL, 1.0, false);
            case 3:
                int tier = rollDataTier(rnd);
                return make(rnd.nextInt(6), px, py, rnd, speed, DATA_RADIUS[tier],
                        Bullet.Type.values()[tier], DATA_DAMAGE_MULT[tier], false);
            default:
                return make(rnd.nextInt(6), px, py, rnd, speed, FIRE_RADIUS,
                        Bullet.Type.PENCIL, 1.0, true);
        }
    }

    /** 3학년 단위(0=KB, 1=MB, 2=GB)를 확률로 고른다. */
    private int rollDataTier(Random rnd) {
        double r = rnd.nextDouble();
        if (r < DATA_KB_CHANCE) {
            return 0;
        }
        return r < DATA_MB_UNTIL ? 1 : 2;
    }

    /** 종류에 맞는 위치와 속도로 탄막을 만든다. */
    private Bullet make(int kind, double px, double py, Random rnd, double speed, int radius,
                        Bullet.Type type, double mult, boolean stack) {
        boolean homing = kind == KIND_HOMING;
        double spd = homing ? speed * HOMING_SPEED_RATE : speed;
        int edge = kind < 4 ? kind : rnd.nextInt(4);
        double x;
        double y;
        switch (edge) {
            case FROM_TOP:
                x = rnd.nextDouble() * BossBalance.ARENA_W;
                y = -SPAWN_MARGIN;
                break;
            case FROM_BOTTOM:
                x = rnd.nextDouble() * BossBalance.ARENA_W;
                y = BossBalance.ARENA_H + SPAWN_MARGIN;
                break;
            case FROM_LEFT:
                x = -SPAWN_MARGIN;
                y = rnd.nextDouble() * BossBalance.ARENA_H;
                break;
            default:
                x = BossBalance.ARENA_W + SPAWN_MARGIN;
                y = rnd.nextDouble() * BossBalance.ARENA_H;
                break;
        }
        double vx;
        double vy;
        if (kind < 4) {
            vx = edge == FROM_LEFT ? spd : edge == FROM_RIGHT ? -spd : 0;
            vy = edge == FROM_TOP ? spd : edge == FROM_BOTTOM ? -spd : 0;
        } else {
            double angle = Math.atan2(py - y, px - x);
            vx = Math.cos(angle) * spd;
            vy = Math.sin(angle) * spd;
        }
        return new Bullet(x, y, vx, vy, radius, type, mult, stack,
                homing ? HOMING_SEC : 0.0, HOMING_TURN_RATE);
    }
}
