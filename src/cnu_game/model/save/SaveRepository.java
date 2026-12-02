// ===== cnu_game/model/save/SaveRepository.java =====
package cnu_game.model.save;

import java.io.IOException;
import java.util.Optional;

/**
 * 저장 데이터를 읽고 쓰는 저장소. 파일, 메모리 등 구현을 바꿔 끼울 수 있다.
 */
public interface SaveRepository {

    /**
     * 저장 데이터를 기록한다. 기존 데이터는 덮어쓴다.
     *
     * @param data 저장할 데이터
     * @throws IOException 기록에 실패한 경우
     */
    void save(SaveData data) throws IOException;

    /**
     * 저장 데이터를 읽는다.
     *
     * @return 저장 데이터. 없으면 빈 Optional
     * @throws IOException 읽기에 실패했거나 파일이 손상된 경우
     */
    Optional<SaveData> load() throws IOException;

    /**
     * 저장 데이터가 있는지 확인한다.
     *
     * @return 있으면 true
     */
    boolean exists();

    /**
     * 저장 데이터를 지운다. 없으면 아무 일도 하지 않는다.
     *
     * @throws IOException 삭제에 실패한 경우
     */
    void delete() throws IOException;
}
