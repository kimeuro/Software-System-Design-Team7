// ===== cnu_game/model/save/SaveService.java =====
package cnu_game.model.save;

import cnu_game.common.GameConfig;
import cnu_game.model.GameState;
import cnu_game.model.ItemEffectManager;
import cnu_game.model.Player;
import java.io.IOException;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

/**
 * 게임 상태와 저장 데이터를 서로 변환하고, 저장소에 읽고 쓴다. (UC1, UC8)
 */
public class SaveService {

    /** 저장소 */
    private final SaveRepository repository;

    /**
     * 서비스를 만든다.
     *
     * @param repository 사용할 저장소
     */
    public SaveService(SaveRepository repository) {
        this.repository = repository;
    }

    /**
     * 저장 데이터가 있는지 확인한다.
     *
     * @return 있으면 true
     */
    public boolean hasSave() {
        return repository.exists();
    }

    /**
     * 현재 게임 상태를 저장한다. (UC8 4)
     *
     * @param state 게임 상태
     * @param effects 아이템 효과 관리자
     * @throws IOException 기록에 실패한 경우
     */
    public void saveGame(GameState state, ItemEffectManager effects) throws IOException {
        repository.save(capture(state, effects));
    }

    /**
     * 저장 데이터를 읽어 게임 상태에 반영한다. (UC1 3)
     *
     * @param state 게임 상태
     * @param effects 아이템 효과 관리자
     * @return 불러왔으면 true, 저장 데이터가 없으면 false
     * @throws IOException 읽기에 실패했거나 파일이 손상된 경우
     */
    public boolean loadGame(GameState state, ItemEffectManager effects) throws IOException {
        Optional<SaveData> data = repository.load();
        if (!data.isPresent()) {
            return false;
        }
        apply(data.get(), state, effects);
        return true;
    }

    /**
     * 1학년 초기 상태로 새 게임을 시작한다. 저장 파일은 건드리지 않는다.
     * 저장은 종료 시 "저장 후 종료"를 고를 때만 새 내용으로 바뀐다. (UC1 3.1)
     *
     * @param state 게임 상태
     * @param effects 아이템 효과 관리자
     */
    public void newGame(GameState state, ItemEffectManager effects) {
        state.reset();
        effects.reset();
    }

    /**
     * 저장 데이터만 지운다. 엔딩 직후에 호출한다. (UC7 5)
     *
     * @throws IOException 삭제에 실패한 경우
     */
    public void clearSave() throws IOException {
        repository.delete();
    }

    /**
     * 게임 상태에서 저장 데이터를 만든다.
     * 학점은 현재 학년 이전(완료한) 학년만 기록한다.
     *
     * @param state 게임 상태
     * @param effects 아이템 효과 관리자
     * @return 저장 데이터
     */
    public SaveData capture(GameState state, ItemEffectManager effects) {
        Player p = state.getPlayer();
        Map<Integer, Double> gpa = new TreeMap<>();
        for (int g = 1; g < state.getGrade(); g++) {
            gpa.put(g, state.getGpa(g));
        }
        return new SaveData(state.getGrade(), p.getHealth(), p.getMoney(), p.getIntelPoint(),
                p.getIntelLevel(), p.getStress(), state.getHospitalCount(), gpa, effects.snapshot());
    }

    /**
     * 저장 데이터를 게임 상태에 반영한다. 먼저 초기화한 뒤 값을 채운다.
     *
     * @param data 저장 데이터
     * @param state 게임 상태
     * @param effects 아이템 효과 관리자
     */
    public void apply(SaveData data, GameState state, ItemEffectManager effects) {
        state.reset();
        effects.reset();

        state.setGrade(data.getGrade());
        state.getPlayer().load(data.getHealth(), data.getMoney(), data.getIntelPoint(),
                data.getIntelLevel(), GameConfig.INIT_GPA, data.getStress());
        // setGpa가 평균 학점을 Player에도 반영한다.
        for (Map.Entry<Integer, Double> e : data.getGpaByGrade().entrySet()) {
            state.setGpa(e.getKey(), e.getValue());
        }
        // GameState에 setHospitalCount가 없어서 횟수만큼 올린다.
        for (int i = 0; i < data.getHospitalCount(); i++) {
            state.increaseHospitalCount();
        }
        effects.restore(data.getEffects());
    }
}
