// ===== cnu_game/view/clicker/PopupListPanel.java =====
package cnu_game.view.clicker;

import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/**
 * 팝업 본문용 목록. 한 행은 아이콘, 이름, 설명, 오른쪽 글자(가격 등), 버튼으로 되어 있고
 * 행 사이에 얇은 구분선이 들어간다.
 */
public class PopupListPanel extends JPanel {

    /** 열 개수 (구분선이 가로로 걸치는 범위) */
    private static final int COLUMNS = 5;
    /** 아이콘 크기 */
    private static final int ICON_SIZE = 40;

    /** 다음에 쓸 GridBag 행 번호 */
    private int nextRow = 0;

    /** 빈 목록을 만든다. */
    public PopupListPanel() {
        setOpaque(false);
        setLayout(new GridBagLayout());
    }

    /**
     * 행 하나를 추가한다.
     *
     * @param iconFile 아이콘 파일 이름 (없으면 빈 칸)
     * @param name 이름
     * @param description 설명
     * @param rightText 오른쪽 글자 (예: 가격). null이면 비움
     * @param buttonText 버튼 글자
     * @param action 버튼을 눌렀을 때 동작 (null 가능)
     * @return 만들어진 버튼 (나중에 비활성화 등에 사용)
     */
    public JButton addRow(String iconFile, String name, String description,
                          String rightText, String buttonText, Runnable action) {
        if (nextRow > 0) {
            JPanel line = new JPanel();
            line.setBackground(UiTheme.POPUP_LINE);
            line.setPreferredSize(new Dimension(0, 1));
            GridBagConstraints lc = new GridBagConstraints();
            lc.gridx = 0;
            lc.gridy = nextRow;
            lc.gridwidth = COLUMNS;
            lc.weightx = 1.0;
            lc.fill = GridBagConstraints.HORIZONTAL;
            add(line, lc);
            nextRow++;
        }
        int y = nextRow;

        JLabel iconLabel = new JLabel();
        iconLabel.setPreferredSize(new Dimension(ICON_SIZE + 4, ICON_SIZE + 4));
        Icon icon = UiTheme.loadIcon(iconFile, ICON_SIZE);
        if (icon != null) {
            iconLabel.setIcon(icon);
        }
        add(iconLabel, cell(0, y, 0, new Insets(7, 4, 7, 14)));

        JLabel nameLabel = new JLabel(name);
        nameLabel.setFont(UiTheme.font(Font.BOLD, 21));
        nameLabel.setForeground(UiTheme.POPUP_TEXT);
        add(nameLabel, cell(1, y, 0.9, new Insets(7, 0, 7, 10)));

        JLabel descLabel = new JLabel(description);
        descLabel.setFont(UiTheme.font(Font.PLAIN, 15));
        descLabel.setForeground(UiTheme.POPUP_SUBTEXT);
        add(descLabel, cell(2, y, 1.3, new Insets(7, 0, 7, 10)));

        JLabel rightLabel = new JLabel(rightText == null ? "" : rightText, SwingConstants.RIGHT);
        rightLabel.setFont(UiTheme.font(Font.BOLD, 19));
        rightLabel.setForeground(UiTheme.POPUP_TEXT);
        add(rightLabel, cell(3, y, 0.5, new Insets(7, 0, 7, 16)));

        RoundedButton button = new RoundedButton(buttonText, UiTheme.BOX_BG, UiTheme.BOX_BORDER, 20);
        button.setFont(UiTheme.font(Font.BOLD, 17));
        button.setPreferredSize(new Dimension(110, 40));
        if (action != null) {
            button.addActionListener(e -> action.run());
        }
        GridBagConstraints bc = cell(4, y, 0, new Insets(7, 0, 7, 4));
        bc.fill = GridBagConstraints.NONE;
        add(button, bc);

        nextRow++;
        return button;
    }

    /**
     * GridBag 제약 조건을 만든다.
     *
     * @param x 열
     * @param y 행
     * @param weightX 가로 비율
     * @param insets 여백
     * @return 제약 조건
     */
    private GridBagConstraints cell(int x, int y, double weightX, Insets insets) {
        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = x;
        gc.gridy = y;
        gc.weightx = weightX;
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.anchor = GridBagConstraints.WEST;
        gc.insets = insets;
        return gc;
    }
}
