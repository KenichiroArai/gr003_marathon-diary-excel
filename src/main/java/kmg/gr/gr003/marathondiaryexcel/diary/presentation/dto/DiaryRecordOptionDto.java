package kmg.gr.gr003.marathondiaryexcel.diary.presentation.dto;

/**
 * 画面の選択肢 1 件（キーと表示名）
 *
 * @author KenichiroArai
 *
 * @since 0.2.0
 *
 * @version 0.2.0
 */
public class DiaryRecordOptionDto {

    /**
     * キー
     *
     * @since 0.2.0
     */
    private final String key;

    /**
     * 表示名
     *
     * @since 0.2.0
     */
    private final String label;

    /**
     * コンストラクタ
     *
     * @since 0.2.0
     *
     * @param key
     *              キー
     * @param label
     *              表示名
     */
    public DiaryRecordOptionDto(final String key, final String label) {

        this.key = key;
        this.label = label;

    }

    /**
     * キーを返す。
     *
     * @since 0.2.0
     *
     * @return キー
     */
    public String getKey() {

        final String result = this.key;
        return result;

    }

    /**
     * 表示名を返す。
     *
     * @since 0.2.0
     *
     * @return 表示名
     */
    public String getLabel() {

        final String result = this.label;
        return result;

    }

}
