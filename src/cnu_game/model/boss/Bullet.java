package cnu_game.model.boss;

/**
 * 탄막 1발. 이동과 충돌 판정을 담당한다.
 * 직진 탄막과, 일정 시간 플레이어를 따라가는 유도 탄막을 모두 지원한다.
 */
public class Bullet {

    /** 탄막 모양. 이미지 파일 번호(0, 1, 2)로도 쓰인다. */
    public enum Type {
        /** 0번 모양. */
        PENCIL,
        /** 1번 모양. */
        ERASER,
        /** 2번 모양. */
        PAPER
    }

    /** 화면 밖 판정 여유. */
    private static final double OUTSIDE_MARGIN = 40.0;

    /** x 좌표. */
    private double x;
    /** y 좌표. */
    private double y;
    /** x 방향 속도(px/초). */
    private double vx;
    /** y 방향 속도(px/초). */
    private double vy;
    /** 속도의 크기(px/초). 유도할 때 방향만 바꾸고 크기는 유지한다. */
    private final double speed;
    /** 충돌 반지름. */
    private final int radius;
    /** 모양. */
    private final Type type;
    /** 피격 피해 배율. */
    private final double damageMult;
    /** 맞으면 스택이 쌓이는 탄막인지 여부. */
    private final boolean stackOnHit;
    /** 남은 유도 시간(초). 0 이하이면 직진한다. */
    private double homingSec;
    /** 유도할 때 1초에 돌 수 있는 최대 각도(라디안). */
    private final double turnRate;

    /**
     * 직진 탄막을 만든다.
     *
     * @param x      시작 x
     * @param y      시작 y
     * @param vx     x 방향 속도
     * @param vy     y 방향 속도
     * @param radius 충돌 반지름
     * @param type   모양
     */
    public Bullet(double x, double y, double vx, double vy, int radius, Type type) {
        this(x, y, vx, vy, radius, type, 1.0, false, 0.0, 0.0);
    }

    /**
     * 탄막을 만든다.
     *
     * @param x          시작 x
     * @param y          시작 y
     * @param vx         x 방향 속도
     * @param vy         y 방향 속도
     * @param radius     충돌 반지름
     * @param type       모양
     * @param damageMult 피격 피해 배율
     * @param stackOnHit 맞으면 스택이 쌓이는지 여부
     * @param homingSec  유도 시간(초). 0이면 직진
     * @param turnRate   유도 회전 속도(라디안/초)
     */
    public Bullet(double x, double y, double vx, double vy, int radius, Type type,
                  double damageMult, boolean stackOnHit, double homingSec, double turnRate) {
        this.x = x;
        this.y = y;
        this.vx = vx;
        this.vy = vy;
        this.speed = Math.hypot(vx, vy);
        this.radius = radius;
        this.type = type;
        this.damageMult = damageMult;
        this.stackOnHit = stackOnHit;
        this.homingSec = homingSec;
        this.turnRate = turnRate;
    }

    /**
     * 경과 시간만큼 직진한다.
     *
     * @param dtSec 경과 시간(초)
     */
    public void update(double dtSec) {
        x += vx * dtSec;
        y += vy * dtSec;
    }

    /**
     * 유도 시간이 남아 있으면 목표 쪽으로 방향을 틀고, 경과 시간만큼 이동한다.
     *
     * @param dtSec  경과 시간(초)
     * @param targetX 목표 x
     * @param targetY 목표 y
     */
    public void update(double dtSec, double targetX, double targetY) {
        if (homingSec > 0 && speed > 0) {
            double want = Math.atan2(targetY - y, targetX - x);
            double now = Math.atan2(vy, vx);
            double diff = want - now;
            while (diff > Math.PI) {
                diff -= 2 * Math.PI;
            }
            while (diff < -Math.PI) {
                diff += 2 * Math.PI;
            }
            double step = Math.max(-turnRate * dtSec, Math.min(turnRate * dtSec, diff));
            double next = now + step;
            vx = Math.cos(next) * speed;
            vy = Math.sin(next) * speed;
            homingSec -= dtSec;
        }
        update(dtSec);
    }

    /**
     * 회피 영역 밖으로 완전히 나갔는지 확인한다.
     *
     * @return 나갔으면 true
     */
    public boolean isOutside() {
        return x < -OUTSIDE_MARGIN || x > BossBalance.ARENA_W + OUTSIDE_MARGIN
                || y < -OUTSIDE_MARGIN || y > BossBalance.ARENA_H + OUTSIDE_MARGIN;
    }

    /**
     * 플레이어와 충돌했는지 확인한다(원-원 판정).
     *
     * @param px 플레이어 x
     * @param py 플레이어 y
     * @param pr 플레이어 반지름
     * @return 충돌하면 true
     */
    public boolean hits(double px, double py, double pr) {
        return Math.hypot(x - px, y - py) <= radius + pr;
    }

    /**
     * 진행 방향 각도(라디안)를 반환한다.
     *
     * @return 각도
     */
    public double getAngle() {
        return Math.atan2(vy, vx);
    }

    /**
     * 피격 피해 배율을 반환한다.
     *
     * @return 배율
     */
    public double getDamageMult() {
        return damageMult;
    }

    /**
     * 맞으면 스택이 쌓이는 탄막인지 확인한다.
     *
     * @return 쌓이면 true
     */
    public boolean isStackOnHit() {
        return stackOnHit;
    }

    /**
     * x 좌표를 반환한다.
     *
     * @return x
     */
    public double getX() {
        return x;
    }

    /**
     * y 좌표를 반환한다.
     *
     * @return y
     */
    public double getY() {
        return y;
    }

    /**
     * 충돌 반지름을 반환한다.
     *
     * @return 반지름
     */
    public int getRadius() {
        return radius;
    }

    /**
     * 탄막 모양을 반환한다.
     *
     * @return 모양
     */
    public Type getType() {
        return type;
    }
}
