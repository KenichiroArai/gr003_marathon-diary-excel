package kmg.gr.gr003.marathondiaryexcel.diary.presentation.dto;

/**
 * 日記チェックの不備の種類 1 件
 *
 * @author KenichiroArai
 *
 * @since 0.3.0
 *
 * @version 0.3.0
 */
public class DiaryCheckIssueTypeDto {

    /**
     * キー
     *
     * @since 0.3.0
     */
    private final String key;

    /**
     * 表示名
     *
     * @since 0.3.0
     */
    private final String displayName;

    /**
     * コンストラクタ
     *
     * @since 0.3.0
     *
     * @param key
     *                    キー
     * @param displayName
     *                    表示名
     */
    public DiaryCheckIssueTypeDto(final String key, final String displayName) {

        this.key = key;
        this.displayName = displayName;

    }

    /**
     * 表示名を返す。
     *
     * @since 0.3.0
     *
     * @return 表示名
     */
    public String getDisplayName() {

        final String result = this.displayName;
        return result;

    }

    /**
     * キーを返す。
     *
     * @since 0.3.0
     *
     * @return キー
     */
    public String getKey() {

        final String result = this.key;
        return result;

    }

}
