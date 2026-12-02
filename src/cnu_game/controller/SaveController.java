// ===== cnu_game/controller/SaveController.java =====
package cnu_game.controller;

import cnu_game.model.save.FileSaveRepository;
import cnu_game.model.save.SaveService;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import javax.swing.JOptionPane;

/**
 * 저장/불러오기/종료 컨트롤러. (UC1, UC8)
 * 저장 확인창을 띄우고, 창 닫기 요청을 가로채며, 프로그램을 종료한다.
 */
public class SaveController {

    /** 공유 객체 보관함 */
    private final GameContext ctx;
    /** 저장 서비스 */
    private final SaveService service;
    /** 게임이 시작되었는지 (시작 화면에서는 저장 여부를 묻지 않는다) */
    private boolean gameStarted = false;

    /**
     * 컨트롤러를 만든다.
     *
     * @param ctx 공유 객체 보관함
     */
    public SaveController(GameContext ctx) {
        this.ctx = ctx;
        this.service = new SaveService(new FileSaveRepository());
    }

    /**
     * 창 닫기 버튼을 누르면 {@link #requestExit()}가 실행되도록 연결한다.
     * MainFrame은 DO_NOTHING_ON_CLOSE라서 이 연결이 없으면 창이 닫히지 않는다.
     */
    public void installWindowClosing() {
        ctx.getFrame().addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                requestExit();
            }
        });
    }

    /**
     * 게임이 시작되었음을 표시한다. 이후 종료 요청 시 저장 여부를 묻는다.
     *
     * @param started 시작되었으면 true
     */
    public void setGameStarted(boolean started) {
        this.gameStarted = started;
    }

    /**
     * 저장 데이터가 있는지 확인한다.
     *
     * @return 있으면 true
     */
    public boolean hasSave() {
        return service.hasSave();
    }

    /**
     * 새 게임을 시작한다. 기존 저장 데이터는 그대로 둔다.
     *
     * @return 항상 true
     */
    public boolean newGame() {
        service.newGame(ctx.getState(), ctx.getEffects());
        return true;
    }


    /**
     * 저장 데이터를 불러온다. 실패하면 안내창을 띄운다.
     *
     * @return 불러왔으면 true
     */
    public boolean loadGame() {
        try {
            if (service.loadGame(ctx.getState(), ctx.getEffects())) {
                return true;
            }
            showError("저장된 데이터가 없어요.");
            return false;
        } catch (IOException e) {
            showError("저장 데이터를 불러오지 못했어요.\n" + e.getMessage());
            return false;
        }
    }

    /**
     * 종료를 요청한다. (UC8)
     * 게임 중이면 "저장 후 종료 / 저장 안 함 / 취소"를 묻고, 시작 화면이면 바로 종료한다.
     */
    public void requestExit() {
        if (!gameStarted) {
            exit();
            return;
        }
        Object[] options = {"저장 후 종료", "저장 안 함", "취소"};
        int choice = JOptionPane.showOptionDialog(ctx.getFrame(),
                "현재 진행 상태를 저장할까요?", "게임 종료",
                JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE,
                null, options, options[0]);
        if (choice == 0) {
            if (save()) {
                exit();
            }
        } else if (choice == 1) {
            exit();
        }
        // 취소 또는 창 닫기: 아무 일도 하지 않는다.
    }

    /** 프로그램을 종료한다. */
    public void exit() {
        System.exit(0);
    }

    /**
     * 저장 데이터를 지운다. 엔딩 후 새 게임을 시작할 때 쓴다. 실패해도 게임은 계속된다.
     */
    public void clearSave() {
        try {
            service.clearSave();
        } catch (IOException e) {
            showError("저장 데이터를 지우지 못했어요.\n" + e.getMessage());
        }
    }

    /**
     * 현재 상태를 저장한다. 실패하면 안내창을 띄운다.
     *
     * @return 성공하면 true
     */
    private boolean save() {
        try {
            service.saveGame(ctx.getState(), ctx.getEffects());
            return true;
        } catch (IOException e) {
            showError("저장에 실패했어요.\n" + e.getMessage());
            return false;
        }
    }

    /**
     * 오류 안내창을 띄운다.
     *
     * @param message 보여 줄 내용
     */
    private void showError(String message) {
        JOptionPane.showMessageDialog(ctx.getFrame(), message, "알림", JOptionPane.WARNING_MESSAGE);
    }
}
