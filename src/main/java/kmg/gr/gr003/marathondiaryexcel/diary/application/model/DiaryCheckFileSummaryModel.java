package kmg.gr.gr003.marathondiaryexcel.diary.application.model;

/**
 * 日記チェックの 1 ファイル分の件数
 *
 * @author KenichiroArai
 *
 * @since 0.3.0
 *
 * @version 0.3.0
 */
public class DiaryCheckFileSummaryModel {

    /**
     * ルートからの相対パス
     *
     * @since 0.3.0
     */
    private final String relativePath;

    /**
     * ファイル名の年月（{@code yyyy-MM}）
     *
     * @since 0.3.0
     */
    private final String yearMonth;

    /**
     * 認識したデータ行の数
     *
     * @since 0.3.0
     */
    private final int recordCount;

    /**
     * コンストラクタ
     *
     * @since 0.3.0
     *
     * @param relativePath
     *                     ルートからの相対パス
     * @param yearMonth
     *                     ファイル名の年月
     * @param recordCount
     *                     認識したデータ行の数
     */
    public DiaryCheckFileSummaryModel(final String relativePath, final String yearMonth, final int recordCount) {

        this.relativePath = relativePath;
        this.yearMonth = yearMonth;
        this.recordCount = recordCount;

    }

    /**
     * 認識したデータ行の数を返す。
     *
     * @since 0.3.0
     *
     * @return データ行の数
     */
    public int getRecordCount() {

        final int result = this.recordCount;
        return result;

    }

    /**
     * ルートからの相対パスを返す。
     *
     * @since 0.3.0
     *
     * @return 相対パス
     */
    public String getRelativePath() {

        final String result = this.relativePath;
        return result;

    }

    /**
     * ファイル名の年月を返す。
     *
     * @since 0.3.0
     *
     * @return 年月
     */
    public String getYearMonth() {

        final String result = this.yearMonth;
        return result;

    }

}
