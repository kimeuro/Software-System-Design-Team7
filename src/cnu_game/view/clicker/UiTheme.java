// ===== cnu_game/view/clicker/UiTheme.java =====
package cnu_game.view.clicker;

import java.awt.Color;
import java.awt.Font;
import java.awt.Image;
import java.net.URL;
import javax.swing.Icon;
import javax.swing.ImageIcon;

/**
 * 클리커 화면 UI에서 공통으로 쓰는 색상, 폰트, 아이콘 도우미.
 * 게임 수치가 아니라 화면 꾸밈용 값만 둔다.
 */
public final class UiTheme {

    /** 상단/하단 바 배경색 (초록) */
    public static final Color BAR_BG = new Color(0x1E5C3E);
    /** 박스 내부 배경색 (진한 초록) */
    public static final Color BOX_BG = new Color(0x174B32);
    /** 박스 테두리색 */
    public static final Color BOX_BORDER = new Color(0x0F3A27);
    /** 강조 테두리색 (금색) */
    public static final Color GOLD = new Color(0xD9BC73);
    /** 기본 글자색 (크림색) */
    public static final Color TEXT = new Color(0xF4F1E6);
    /** 체력 게이지 채움색 */
    public static final Color HEALTH_FILL = new Color(0xE0575B);
    /** 체력 게이지 빈 부분 */
    public static final Color HEALTH_TRACK = new Color(0x6B3A3C);
    /** 스트레스 게이지 채움색 */
    public static final Color STRESS_FILL = new Color(0x9B6FD0);
    /** 스트레스 게이지 빈 부분 */
    public static final Color STRESS_TRACK = new Color(0x3B3552);
    /** 가운데 화면 임시 배경색 */
    public static final Color CENTER_BG = new Color(0xEEF1EC);
    /** 팝업 본문 배경색 (크림색) */
    public static final Color POPUP_BODY = new Color(0xF6F3E4);
    /** 팝업 본문 글자색 (진한 초록) */
    public static final Color POPUP_TEXT = new Color(0x1E5C3E);
    /** 팝업 본문 설명 글자색 */
    public static final Color POPUP_SUBTEXT = new Color(0x3F6B52);
    /** 팝업 목록 구분선색 */
    public static final Color POPUP_LINE = new Color(0xD3D6C9);
    /** 팝업 뒤 어두운 가림막색 (반투명) */
    public static final Color DIM = new Color(0, 0, 0, 110);
    /** 도서관 배경 임시색 */
    public static final Color LIBRARY_BG = new Color(0xEEF1EC);
    /** 편의점 배경 임시색 */
    public static final Color STORE_BG = new Color(0xF3EBDD);
    /** 지능 획득 글자색 */
    public static final Color FLOAT_INTEL = new Color(0x2F7D5A);
    /** 용돈 획득 글자색 */
    public static final Color FLOAT_MONEY = new Color(0xB8860B);
    /** 경고 글자색 (포인트 부족 등) */
    public static final Color FLOAT_WARN = new Color(0xC0392B);
    /** 폰트 이름 */
    private static final String FONT_FAMILY = "Malgun Gothic";

    private UiTheme() {
    }

    /**
     * 공통 폰트를 만든다.
     *
     * @param style Font.PLAIN, Font.BOLD 등
     * @param size 글자 크기
     * @return 폰트
     */
    public static Font font(int style, int size) {
        return new Font(FONT_FAMILY, style, size);
    }

    /**
     * 두 색을 섞는다.
     *
     * @param a 기준 색
     * @param b 섞을 색
     * @param ratio b의 비율 (0.0~1.0)
     * @return 섞인 색
     */
    public static Color mix(Color a, Color b, float ratio) {
        int r = Math.round(a.getRed() * (1 - ratio) + b.getRed() * ratio);
        int g = Math.round(a.getGreen() * (1 - ratio) + b.getGreen() * ratio);
        int bl = Math.round(a.getBlue() * (1 - ratio) + b.getBlue() * ratio);
        return new Color(r, g, bl);
    }

    /**
     * 클래스패스의 /icons/ 폴더에서 아이콘을 읽는다. 파일이 없으면 null.
     *
     * @param fileName 파일 이름 (예: "shop.png")
     * @param size 가로·세로 크기(px)
     * @return 아이콘 또는 null
     */
    public static Icon loadIcon(String fileName, int size) {
        URL url = UiTheme.class.getResource("/icons/" + fileName);
        if (url == null) {
            return null;
        }
        Image scaled = new ImageIcon(url).getImage()
                .getScaledInstance(size, size, Image.SCALE_SMOOTH);
        return new ImageIcon(scaled);
    }
    /** 이미지 폴더 (클래스패스 기준) */
    private static final String IMAGE_DIR = "/cnu_game/resources/";

    /**
     * 클래스패스에서 이미지를 읽는다. 없으면 null.
     *
     * @param name 파일 이름 (예: "library_bg.png")
     * @return 이미지, 없으면 null
     */
    public static Image loadImage(String name) {
        java.net.URL url = UiTheme.class.getResource(IMAGE_DIR + name);
        return url == null ? null : new javax.swing.ImageIcon(url).getImage();
    }
}
