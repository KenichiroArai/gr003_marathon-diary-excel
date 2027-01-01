package kmg.gr.gr003.marathondiaryexcel.diary.presentation.dto;

/**
 * 日記チェックの種類ごとの不備の件数
 *
 * @author KenichiroArai
 *
 * @since 0.3.0
 *
 * @version 0.3.0
 */
public class DiaryCheckIssueTypeCountDto {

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
     * 不備の件数
     *
     * @since 0.3.0
     */
    private final int count;

    /**
     * コンストラクタ
     *
     * @since 0.3.0
     *
     * @param key
     *                    キー
     * @param displayName
     *                    表示名
     * @param count
     *                    不備の件数
     */
    public DiaryCheckIssueTypeCountDto(final String key, final String displayName, final int count) {

        this.key = key;
        this.displayName = displayName;
        this.count = count;

    }

    /**
     * 不備の件数を返す。
     *
     * @since 0.3.0
     *
     * @return 件数
     */
    public int getCount() {

        final int result = this.count;
        return result;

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
