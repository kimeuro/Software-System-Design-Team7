// ===== cnu_game/view/clicker/PopupPanel.java =====
package cnu_game.view.clicker;

import java.awt.BorderLayout;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/**
 * 팝업 공통 틀. 초록 테두리 안에 제목 줄(아이콘, 제목, 오른쪽 글자, X 버튼)과
 * 크림색 본문이 들어간다. 본문 내용은 {@link #setBody(JComponent)}로 넣는다.
 */
public class PopupPanel extends RoundedPanel {

    /** 팝업 가로 크기 */
    private static final int POPUP_WIDTH = 780;

    /** 제목 라벨 */
    private final JLabel titleLabel;
    /** 제목 줄 오른쪽 글자 (예: 보유 용돈) */
    private final JLabel rightLabel;
    /** 닫기 버튼 */
    private final CloseXButton closeButton;

    /** 크림색 본문 */
    private final RoundedPanel body;

    /**
     * 팝업 틀을 만든다.
     *
     * @param title 제목
     * @param iconFile 제목 왼쪽 아이콘 파일 이름 (없으면 글자만 나옴)
     */
    public PopupPanel(String title, String iconFile) {
        super(UiTheme.BAR_BG, UiTheme.BOX_BORDER, 28);
        setLayout(new BorderLayout(0, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 14, 14, 14));
        // 팝업 안쪽 클릭이 가림막까지 내려가서 닫히는 것을 막는다.
        addMouseListener(new MouseAdapter() { });

        titleLabel = new JLabel(title);
        titleLabel.setFont(UiTheme.font(Font.BOLD, 30));
        titleLabel.setForeground(UiTheme.TEXT);
        Icon icon = UiTheme.loadIcon(iconFile, 40);
        if (icon != null) {
            titleLabel.setIcon(icon);
            titleLabel.setIconTextGap(14);
        }

        rightLabel = new JLabel("", SwingConstants.RIGHT);
        rightLabel.setFont(UiTheme.font(Font.BOLD, 18));
        rightLabel.setForeground(UiTheme.TEXT);

        closeButton = new CloseXButton();
        closeButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JPanel right = new JPanel(new BorderLayout(18, 0));
        right.setOpaque(false);
        right.add(rightLabel, BorderLayout.CENTER);
        right.add(closeButton, BorderLayout.EAST);

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(titleLabel, BorderLayout.WEST);
        header.add(right, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        body = new RoundedPanel(UiTheme.POPUP_BODY, UiTheme.POPUP_BODY, 22);
        body.setLayout(new BorderLayout());
        body.setBorder(BorderFactory.createEmptyBorder(6, 18, 6, 18));
        add(body, BorderLayout.CENTER);
    }

    /**
     * 본문 내용을 넣는다. 이전 내용은 지워진다.
     *
     * @param content 본문 컴포넌트
     */
    public void setBody(JComponent content) {
        body.removeAll();
        body.add(content, BorderLayout.CENTER);
        body.revalidate();
    }

    /**
     * 제목 줄 오른쪽 글자를 바꾼다.
     *
     * @param text 표시할 글자
     */
    public void setHeaderRight(String text) {
        rightLabel.setText(text);
    }

    /**
     * X 버튼을 눌렀을 때 실행할 동작을 정한다.
     *
     * @param action 실행할 동작 (null이면 아무 일도 안 함)
     */
    public void setOnClose(Runnable action) {
        for (ActionListener l : closeButton.getActionListeners()) {
            closeButton.removeActionListener(l);
        }
        if (action != null) {
            closeButton.addActionListener(e -> action.run());
        }
    }

    @Override
    public Dimension getPreferredSize() {
        Dimension d = super.getPreferredSize();
        return new Dimension(POPUP_WIDTH, d.height);
    }
}
