// ===== cnu_game/view/clicker/MinigamePopupPanel.java =====
package cnu_game.view.clicker;

import cnu_game.common.MinigameType;
import java.util.function.Consumer;

/**
 * 미니게임 선택 팝업. 5종 목록을 보여 주고, 플레이 버튼을 누르면
 * {@link #setOnPlay(Consumer)}로 등록한 동작만 호출한다.
 */
public class MinigamePopupPanel extends PopupPanel {

    /** 화면에 보여 주는 순서 */
    private static final MinigameType[] ORDER = {
            MinigameType.COURSE_REGISTRATION,
            MinigameType.SHUTTLE_BUS,
            MinigameType.ATTENDANCE,
            MinigameType.SEAT_GRAB,
            MinigameType.CRAMMING
    };

    /** 플레이 버튼을 눌렀을 때 동작 */
    private Consumer<MinigameType> onPlay;

    /** 미니게임 팝업을 만든다. */
    public MinigamePopupPanel() {
        super("미니게임", "minigame.png");
        PopupListPanel list = new PopupListPanel();
        for (MinigameType type : ORDER) {
            list.addRow(
                    type.name().toLowerCase() + ".png",
                    nameOf(type),
                    hintOf(type),
                    null,
                    "플레이",
                    () -> {
                        if (onPlay != null) {
                            onPlay.accept(type);
                        }
                    });
        }
        setBody(list);
    }

    /**
     * 플레이 버튼을 눌렀을 때 실행할 동작을 정한다. (C의 MinigameController가 연결)
     *
     * @param action 선택한 미니게임을 받는 동작
     */
    public void setOnPlay(Consumer<MinigameType> action) {
        this.onPlay = action;
    }

    /**
     * 미니게임의 한글 이름.
     *
     * @param type 미니게임
     * @return 이름
     */
    private static String nameOf(MinigameType type) {
        switch (type) {
            case COURSE_REGISTRATION: return "수강신청 대전";
            case SHUTTLE_BUS:         return "셔틀버스 타기";
            case ATTENDANCE:          return "출석 체크";
            case SEAT_GRAB:           return "중도 자리 잡기";
            case CRAMMING:            return "벼락치기 암기";
            default:                  return type.name();
        }
    }

    /**
     * 미니게임 한 줄 설명.
     *
     * @param type 미니게임
     * @return 설명
     */
    private static String hintOf(MinigameType type) {
        switch (type) {
            case COURSE_REGISTRATION: return "정각에 신청 버튼을 눌러!";
            case SHUTTLE_BUS:         return "타이밍을 맞춰 버스에 타!";
            case ATTENDANCE:          return "이름이 불리면 바로 응답해!";
            case SEAT_GRAB:           return "빈자리를 먼저 클릭해!";
            case CRAMMING:            return "잠깐 본 내용을 외워 정답을 골라!";
            default:                  return "";
        }
    }
}
