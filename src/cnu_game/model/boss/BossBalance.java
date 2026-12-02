package cnu_game.model.boss;

/**
 * 보스전 전용 수치 모음.
 * GameConfig에 없는 값만 임시로 여기에 둔다. 팀 합의 후 GameConfig로 옮기는 PR을 올린다.
 * (보스 체력, 피격 피해, 격파 학점, AI 안경 배율/확률은 GameConfig 값을 쓴다.)
 */
public final class BossBalance {

    /** 인스턴스화를 막는 생성자. */
    private BossBalance() {
    }

    /** 학년별 보스 이름. 인덱스 0 = 1학년. */
    public static final String[] BOSS_NAMES = {
        "교양 필수 폭탄", "팀플 무임승차자", "전공의 벽", "졸업논문"
    };

    /** 보스전 전용 플레이어 최대 체력. (클리커 체력과 별개) */
    public static final int PLAYER_MAX_HP = 150;

    /** 벼락치기 기술 이름. */
    public static final String SKILL_CRAM = "벼락치기";
    /** 열공 기술 이름. */
    public static final String SKILL_STUDY = "열공";
    /** 벼락치기 기본 위력. */
    public static final int CRAM_POWER = 370;
    /** 벼락치기 명중 확률. */
    public static final double CRAM_HIT_CHANCE = 0.4;
    /** 열공 기본 위력. */
    public static final int STUDY_POWER = 150;
    /** 열공 명중 확률. */
    public static final double STUDY_HIT_CHANCE = 1.0;

    /** 선배의 조언으로 추가되는 목숨 수. */
    public static final int EXTRA_LIFE_COUNT = 1;
    /** 에너지드링크로 탄막 피해를 무효화하는 시간(회피 진행 시간 기준, ms). */
    public static final long ENERGY_DRINK_IMMUNE_MS = 5000L;

    /** 게임 루프 간격(ms). */
    public static final int FRAME_MS = 16;
    /** 한 프레임에서 허용하는 최대 경과 시간(ms). */
    public static final long MAX_FRAME_DELTA_MS = 50L;
    /** 탄막 회피 영역 너비(논리 좌표). */
    public static final int ARENA_W = 720;
    /** 탄막 회피 영역 높이(논리 좌표). */
    public static final int ARENA_H = 400;
    /** 플레이어 충돌 반지름. */
    public static final int PLAYER_RADIUS = 9;
    /** 플레이어 이동 속도(px/초). */
    public static final double PLAYER_SPEED = 240.0;
    /** 탄막 충돌 반지름. */
    public static final int BULLET_RADIUS = 9;
    /** 피격 후 무적 시간(ms). */
    public static final long HIT_COOLDOWN_MS = 500L;

    /** 학년별 회피 시간(ms). 인덱스 0 = 1학년. */
    public static final long[] DODGE_DURATION_MS = {6400L, 6400L, 6400L, 6400L};
    /** 학년별 탄막 생성 간격(ms). */
    public static final long[] SPAWN_INTERVAL_MS = {450L, 380L, 320L, 260L};
    /** 학년별 탄막 속도(px/초). */
    public static final double[] BULLET_SPEED = {210.0, 220.0, 235.0, 245.0};
    /** 학년별 1회 생성되는 탄막 수. */
    public static final int[] BULLETS_PER_SPAWN = {3, 1, 1, 2};

    /** 벼락 효과 길이(ms). */
    public static final int LIGHTNING_MS = 750;
    /** 열공 효과 길이(ms). */
    public static final int STUDY_EFFECT_MS = 450;
    /** 보스 체력이 서서히 깎이는 시간(ms). */
    public static final int DRAIN_MS = 1000;
    /** 체력 감소 후 잠깐 멈추는 시간(ms). */
    public static final int AFTER_DRAIN_PAUSE_MS = 400;
    /** 화면 전환 시 어두워지는/밝아지는 시간(각각, ms). */
    public static final int FADE_MS = 450;
    /** 보스전 첫 진입 시 밝아지는 시간(ms). */
    public static final int ENTER_FADE_MS = 900;
}
