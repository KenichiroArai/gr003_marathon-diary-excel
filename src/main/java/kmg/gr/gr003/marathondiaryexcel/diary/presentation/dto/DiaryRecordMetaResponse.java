package kmg.gr.gr003.marathondiaryexcel.diary.presentation.dto;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 日記一覧・分析の画面で使う情報（年月、列、選択肢、既定値）のレスポンス
 *
 * @author KenichiroArai
 *
 * @since 0.2.0
 *
 * @version 0.2.0
 */
public class DiaryRecordMetaResponse {

    /**
     * ファイルがある年月（yyyy-MM、昇順）
     *
     * @since 0.2.0
     */
    private final List<String> yearMonths;

    /**
     * 読み込んだ範囲の開始の年月（yyyy-MM）。ファイルが無いときは空文字
     *
     * @since 0.2.0
     */
    private final String fromYearMonth;

    /**
     * 読み込んだ範囲の終了の年月（yyyy-MM）。ファイルが無いときは空文字
     *
     * @since 0.2.0
     */
    private final String toYearMonth;

    /**
     * 年月範囲の既定の月数
     *
     * @since 0.2.0
     */
    private final int defaultMonthCount;

    /**
     * 年月範囲の最大の月数
     *
     * @since 0.2.0
     */
    private final int maxMonthCount;

    /**
     * 1 ページの既定の件数
     *
     * @since 0.2.0
     */
    private final int pageSize;

    /**
     * 1 ページの最大の件数
     *
     * @since 0.2.0
     */
    private final int maxPageSize;

    /**
     * 読み込んだファイル数
     *
     * @since 0.2.0
     */
    private final int fileCount;

    /**
     * 範囲内の行数
     *
     * @since 0.2.0
     */
    private final int recordCount;

    /**
     * 列
     *
     * @since 0.2.0
     */
    private final List<DiaryRecordColumnDto> columns;

    /**
     * 推移の粒度の選択肢
     *
     * @since 0.2.0
     */
    private final List<DiaryRecordOptionDto> granularities;

    /**
     * エラー
     *
     * @since 0.2.0
     */
    private final List<DiaryTypeErrorDto> errors;

    /**
     * コンストラクタ
     *
     * @since 0.2.0
     *
     * @param yearMonths
     *                          ファイルがある年月
     * @param fromYearMonth
     *                          読み込んだ範囲の開始の年月
     * @param toYearMonth
     *                          読み込んだ範囲の終了の年月
     * @param defaultMonthCount
     *                          年月範囲の既定の月数
     * @param maxMonthCount
     *                          年月範囲の最大の月数
     * @param pageSize
     *                          1 ページの既定の件数
     * @param maxPageSize
     *                          1 ページの最大の件数
     * @param fileCount
     *                          読み込んだファイル数
     * @param recordCount
     *                          範囲内の行数
     * @param columns
     *                          列
     * @param granularities
     *                          推移の粒度の選択肢
     * @param errors
     *                          エラー
     */
    public DiaryRecordMetaResponse(final List<String> yearMonths, final String fromYearMonth, final String toYearMonth,
        final int defaultMonthCount, final int maxMonthCount, final int pageSize, final int maxPageSize,
        final int fileCount, final int recordCount, final List<DiaryRecordColumnDto> columns,
        final List<DiaryRecordOptionDto> granularities, final List<DiaryTypeErrorDto> errors) {

        this.yearMonths = new ArrayList<>(yearMonths);
        this.fromYearMonth = fromYearMonth;
        this.toYearMonth = toYearMonth;
        this.defaultMonthCount = defaultMonthCount;
        this.maxMonthCount = maxMonthCount;
        this.pageSize = pageSize;
        this.maxPageSize = maxPageSize;
        this.fileCount = fileCount;
        this.recordCount = recordCount;
        this.columns = new ArrayList<>(columns);
        this.granularities = new ArrayList<>(granularities);
        this.errors = new ArrayList<>(errors);

    }

    /**
     * 列を返す。
     *
     * @since 0.2.0
     *
     * @return 列
     */
    public List<DiaryRecordColumnDto> getColumns() {

        final List<DiaryRecordColumnDto> result = Collections.unmodifiableList(this.columns);
        return result;

    }

    /**
     * 年月範囲の既定の月数を返す。
     *
     * @since 0.2.0
     *
     * @return 月数
     */
    public int getDefaultMonthCount() {

        final int result = this.defaultMonthCount;
        return result;

    }

    /**
     * エラーを返す。
     *
     * @since 0.2.0
     *
     * @return エラー
     */
    public List<DiaryTypeErrorDto> getErrors() {

        final List<DiaryTypeErrorDto> result = Collections.unmodifiableList(this.errors);
        return result;

    }

    /**
     * 読み込んだファイル数を返す。
     *
     * @since 0.2.0
     *
     * @return ファイル数
     */
    public int getFileCount() {

        final int result = this.fileCount;
        return result;

    }

    /**
     * 読み込んだ範囲の開始の年月を返す。
     *
     * @since 0.2.0
     *
     * @return 年月（yyyy-MM）
     */
    public String getFromYearMonth() {

        final String result = this.fromYearMonth;
        return result;

    }

    /**
     * 推移の粒度の選択肢を返す。
     *
     * @since 0.2.0
     *
     * @return 粒度の選択肢
     */
    public List<DiaryRecordOptionDto> getGranularities() {

        final List<DiaryRecordOptionDto> result = Collections.unmodifiableList(this.granularities);
        return result;

    }

    /**
     * 年月範囲の最大の月数を返す。
     *
     * @since 0.2.0
     *
     * @return 月数
     */
    public int getMaxMonthCount() {

        final int result = this.maxMonthCount;
        return result;

    }

    /**
     * 1 ページの最大の件数を返す。
     *
     * @since 0.2.0
     *
     * @return 件数
     */
    public int getMaxPageSize() {

        final int result = this.maxPageSize;
        return result;

    }

    /**
     * 1 ページの既定の件数を返す。
     *
     * @since 0.2.0
     *
     * @return 件数
     */
    public int getPageSize() {

        final int result = this.pageSize;
        return result;

    }

    /**
     * 範囲内の行数を返す。
     *
     * @since 0.2.0
     *
     * @return 行数
     */
    public int getRecordCount() {

        final int result = this.recordCount;
        return result;

    }

    /**
     * 読み込んだ範囲の終了の年月を返す。
     *
     * @since 0.2.0
     *
     * @return 年月（yyyy-MM）
     */
    public String getToYearMonth() {

        final String result = this.toYearMonth;
        return result;

    }

    /**
     * ファイルがある年月を返す。
     *
     * @since 0.2.0
     *
     * @return 年月（yyyy-MM、昇順）
     */
    public List<String> getYearMonths() {

        final List<String> result = Collections.unmodifiableList(this.yearMonths);
        return result;

    }

}
