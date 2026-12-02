// ===== cnu_game/model/save/FileSaveRepository.java =====
package cnu_game.model.save;

import cnu_game.common.ItemType;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;
import java.util.Properties;
import java.util.TreeMap;

/**
 * 저장 데이터를 Properties 텍스트 파일로 읽고 쓴다.
 * <pre>
 * grade=2
 * health=80
 * gpa.1=4.0
 * effect.COFFEE=42000
 * </pre>
 */
public class FileSaveRepository implements SaveRepository {

    /** 기본 저장 파일 경로 (실행 위치 기준) */
    public static final Path DEFAULT_PATH = Paths.get("save", "cnu_life.properties");

    /** 학점 키 접두어 */
    private static final String GPA_PREFIX = "gpa.";
    /** 아이템 효과 키 접두어 */
    private static final String EFFECT_PREFIX = "effect.";

    /** 저장 파일 경로 */
    private final Path path;

    /** 기본 경로를 쓰는 저장소를 만든다. */
    public FileSaveRepository() {
        this(DEFAULT_PATH);
    }

    /**
     * 지정한 경로를 쓰는 저장소를 만든다.
     *
     * @param path 저장 파일 경로
     */
    public FileSaveRepository(Path path) {
        this.path = path;
    }

    @Override
    public void save(SaveData data) throws IOException {
        Properties p = new Properties();
        p.setProperty("grade", String.valueOf(data.getGrade()));
        p.setProperty("health", String.valueOf(data.getHealth()));
        p.setProperty("money", String.valueOf(data.getMoney()));
        p.setProperty("intelPoint", String.valueOf(data.getIntelPoint()));
        p.setProperty("intelLevel", String.valueOf(data.getIntelLevel()));
        p.setProperty("stress", String.valueOf(data.getStress()));
        p.setProperty("hospitalCount", String.valueOf(data.getHospitalCount()));
        for (Map.Entry<Integer, Double> e : data.getGpaByGrade().entrySet()) {
            p.setProperty(GPA_PREFIX + e.getKey(), String.valueOf(e.getValue()));
        }
        for (Map.Entry<ItemType, Long> e : data.getEffects().entrySet()) {
            p.setProperty(EFFECT_PREFIX + e.getKey().name(), String.valueOf(e.getValue()));
        }

        Path parent = path.toAbsolutePath().getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        try (OutputStream out = Files.newOutputStream(path)) {
            p.store(out, "CNU_life save");
        }
    }

    @Override
    public Optional<SaveData> load() throws IOException {
        if (!exists()) {
            return Optional.empty();
        }
        Properties p = new Properties();
        try (InputStream in = Files.newInputStream(path)) {
            p.load(in);
        }
        try {
            Map<Integer, Double> gpa = new TreeMap<>();
            Map<ItemType, Long> effects = new EnumMap<>(ItemType.class);
            for (String key : p.stringPropertyNames()) {
                if (key.startsWith(GPA_PREFIX)) {
                    gpa.put(Integer.parseInt(key.substring(GPA_PREFIX.length())),
                            Double.parseDouble(p.getProperty(key)));
                } else if (key.startsWith(EFFECT_PREFIX)) {
                    effects.put(ItemType.valueOf(key.substring(EFFECT_PREFIX.length())),
                            Long.parseLong(p.getProperty(key)));
                }
            }
            return Optional.of(new SaveData(
                    readInt(p, "grade"),
                    readInt(p, "health"),
                    readInt(p, "money"),
                    readInt(p, "intelPoint"),
                    readInt(p, "intelLevel"),
                    readInt(p, "stress"),
                    readInt(p, "hospitalCount"),
                    gpa, effects));
        } catch (IllegalArgumentException e) {
            // 숫자 형식 오류, 알 수 없는 ItemType 이름 등
            throw new IOException("저장 파일이 손상되었습니다: " + path, e);
        }
    }

    @Override
    public boolean exists() {
        return Files.isRegularFile(path);
    }

    @Override
    public void delete() throws IOException {
        Files.deleteIfExists(path);
    }

    /**
     * 정수 값을 읽는다. 키가 없으면 오류다.
     *
     * @param p 프로퍼티
     * @param key 키
     * @return 읽은 정수
     * @throws IOException 키가 없는 경우
     */
    private static int readInt(Properties p, String key) throws IOException {
        String v = p.getProperty(key);
        if (v == null) {
            throw new IOException("저장 파일에 '" + key + "' 항목이 없습니다: " + path());
        }
        return Integer.parseInt(v.trim());
    }

    /** @return 오류 메시지용 기본 경로 문자열 */
    private static String path() {
        return DEFAULT_PATH.toString();
    }
}
