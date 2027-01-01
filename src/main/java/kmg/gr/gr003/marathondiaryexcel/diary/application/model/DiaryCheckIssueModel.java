package kmg.gr.gr003.marathondiaryexcel.diary.application.model;

/**
 * 日記チェックの不備 1 件
 *
 * @author KenichiroArai
 *
 * @since 0.3.0
 *
 * @version 0.3.0
 */
public class DiaryCheckIssueModel {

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
     * シート名。ファイル全体のときは空文字
     *
     * @since 0.3.0
     */
    private final String sheetName;

    /**
     * Excel の行番号（1 始まり）。ファイル全体のときは 0
     *
     * @since 0.3.0
     */
    private final int rowNumber;

    /**
     * 列のキー。ファイル全体のときは空文字
     *
     * @since 0.3.0
     */
    private final String columnKey;

    /**
     * 列の見出し。ファイル全体のときは空文字
     *
     * @since 0.3.0
     */
    private final String columnLabel;

    /**
     * 不備の種類のキー
     *
     * @since 0.3.0
     */
    private final String issueType;

    /**
     * 理由
     *
     * @since 0.3.0
     */
    private final String reason;

    /**
     * 作業中の行か
     *
     * @since 0.3.0
     */
    private final boolean inProgress;

    /**
     * コンストラクタ
     *
     * @since 0.3.0
     *
     * @param relativePath
     *                     ルートからの相対パス
     * @param yearMonth
     *                     ファイル名の年月（{@code yyyy-MM}）
     * @param sheetName
     *                     シート名
     * @param rowNumber
     *                     Excel の行番号
     * @param columnKey
     *                     列のキー
     * @param columnLabel
     *                     列の見出し
     * @param issueType
     *                     不備の種類のキー
     * @param reason
     *                     理由
     * @param inProgress
     *                     作業中の行か
     */
    public DiaryCheckIssueModel(final String relativePath, final String yearMonth, final String sheetName,
        final int rowNumber, final String columnKey, final String columnLabel, final String issueType,
        final String reason, final boolean inProgress) {

        this.relativePath = relativePath;
        this.yearMonth = yearMonth;
        this.sheetName = sheetName;
        this.rowNumber = rowNumber;
        this.columnKey = columnKey;
        this.columnLabel = columnLabel;
        this.issueType = issueType;
        this.reason = reason;
        this.inProgress = inProgress;

    }

    /**
     * 列のキーを返す。
     *
     * @since 0.3.0
     *
     * @return 列のキー
     */
    public String getColumnKey() {

        final String result = this.columnKey;
        return result;

    }

    /**
     * 列の見出しを返す。
     *
     * @since 0.3.0
     *
     * @return 列の見出し
     */
    public String getColumnLabel() {

        final String result = this.columnLabel;
        return result;

    }

    /**
     * 不備の種類のキーを返す。
     *
     * @since 0.3.0
     *
     * @return 不備の種類のキー
     */
    public String getIssueType() {

        final String result = this.issueType;
        return result;

    }

    /**
     * 理由を返す。
     *
     * @since 0.3.0
     *
     * @return 理由
     */
    public String getReason() {

        final String result = this.reason;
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
     * Excel の行番号を返す。
     *
     * @since 0.3.0
     *
     * @return 行番号
     */
    public int getRowNumber() {

        final int result = this.rowNumber;
        return result;

    }

    /**
     * シート名を返す。
     *
     * @since 0.3.0
     *
     * @return シート名
     */
    public String getSheetName() {

        final String result = this.sheetName;
        return result;

    }

    /**
     * ファイル名の年月を返す。
     *
     * @since 0.3.0
     *
     * @return 年月（{@code yyyy-MM}）
     */
    public String getYearMonth() {

        final String result = this.yearMonth;
        return result;

    }

    /**
     * 作業中の行かを返す。
     *
     * @since 0.3.0
     *
     * @return 作業中なら true
     */
    public boolean isInProgress() {

        final boolean result = this.inProgress;
        return result;

    }

}
