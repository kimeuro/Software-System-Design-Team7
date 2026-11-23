package cnu_game.model;

/**
 * 게임 상태가 바뀔 때 알림을 받는 리스너.
 * <p>화면(View)이 이 인터페이스를 구현해 {@link GameState#addListener(GameStateListener)}로
 * 등록하면, 스탯·학년·아이템 효과가 바뀔 때마다 자동으로 호출된다.</p>
 */
public interface GameStateListener {
    /**
     * 캐릭터 스탯이 바뀌었을 때 호출된다.
     *
     * @param player 변경된 플레이어
     */
    void onStatsChanged(Player player);

    /**
     * 학년이 바뀌었을 때 호출된다.
     *
     * @param grade 현재 학년(1~4)
     */
    void onGradeChanged(int grade);

    /**
     * 아이템 효과 상태가 바뀌었을 때 호출된다.
     *
     * @param effects 아이템 효과 관리자
     */
    void onEffectsChanged(ItemEffectManager effects);
}