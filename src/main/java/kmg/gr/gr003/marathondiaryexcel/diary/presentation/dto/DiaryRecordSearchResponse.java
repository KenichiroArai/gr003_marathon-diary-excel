package kmg.gr.gr003.marathondiaryexcel.diary.presentation.dto;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 日記一覧の検索結果のレスポンス
 *
 * @author KenichiroArai
 *
 * @since 0.2.0
 *
 * @version 0.2.0
 */
public class DiaryRecordSearchResponse {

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
    private final int loadedCount;

    /**
     * 条件に合う行数
     *
     * @since 0.2.0
     */
    private final int matchedCount;

    /**
     * 条件に合う行の時間の合計（分）
     *
     * @since 0.2.0
     */
    private final long totalDurationMinutes;

    /**
     * ページ（1 始まり）
     *
     * @since 0.2.0
     */
    private final int page;

    /**
     * 1 ページの件数
     *
     * @since 0.2.0
     */
    private final int pageSize;

    /**
     * ページ数
     *
     * @since 0.2.0
     */
    private final int pageCount;

    /**
     * 列のキー（行の値の並び）
     *
     * @since 0.2.0
     */
    private final List<String> columnKeys;

    /**
     * このページの行
     *
     * @since 0.2.0
     */
    private final List<DiaryRecordSearchRowDto> rows;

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
     * @param fromYearMonth
     *                             読み込んだ範囲の開始の年月
     * @param toYearMonth
     *                             読み込んだ範囲の終了の年月
     * @param fileCount
     *                             読み込んだファイル数
     * @param loadedCount
     *                             範囲内の行数
     * @param matchedCount
     *                             条件に合う行数
     * @param totalDurationMinutes
     *                             条件に合う行の時間の合計（分）
     * @param page
     *                             ページ
     * @param pageSize
     *                             1 ページの件数
     * @param pageCount
     *                             ページ数
     * @param columnKeys
     *                             列のキー
     * @param rows
     *                             このページの行
     * @param errors
     *                             エラー
     */
    public DiaryRecordSearchResponse(final String fromYearMonth, final String toYearMonth, final int fileCount,
        final int loadedCount, final int matchedCount, final long totalDurationMinutes, final int page,
        final int pageSize, final int pageCount, final List<String> columnKeys,
        final List<DiaryRecordSearchRowDto> rows, final List<DiaryTypeErrorDto> errors) {

        this.fromYearMonth = fromYearMonth;
        this.toYearMonth = toYearMonth;
        this.fileCount = fileCount;
        this.loadedCount = loadedCount;
        this.matchedCount = matchedCount;
        this.totalDurationMinutes = totalDurationMinutes;
        this.page = page;
        this.pageSize = pageSize;
        this.pageCount = pageCount;
        this.columnKeys = new ArrayList<>(columnKeys);
        this.rows = new ArrayList<>(rows);
        this.errors = new ArrayList<>(errors);

    }

    /**
     * 列のキーを返す。
     *
     * @since 0.2.0
     *
     * @return 列のキー
     */
    public List<String> getColumnKeys() {

        final List<String> result = Collections.unmodifiableList(this.columnKeys);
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
     * 範囲内の行数を返す。
     *
     * @since 0.2.0
     *
     * @return 行数
     */
    public int getLoadedCount() {

        final int result = this.loadedCount;
        return result;

    }

    /**
     * 条件に合う行数を返す。
     *
     * @since 0.2.0
     *
     * @return 行数
     */
    public int getMatchedCount() {

        final int result = this.matchedCount;
        return result;

    }

    /**
     * ページを返す。
     *
     * @since 0.2.0
     *
     * @return ページ（1 始まり）
     */
    public int getPage() {

        final int result = this.page;
        return result;

    }

    /**
     * ページ数を返す。
     *
     * @since 0.2.0
     *
     * @return ページ数
     */
    public int getPageCount() {

        final int result = this.pageCount;
        return result;

    }

    /**
     * 1 ページの件数を返す。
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
     * このページの行を返す。
     *
     * @since 0.2.0
     *
     * @return 行
     */
    public List<DiaryRecordSearchRowDto> getRows() {

        final List<DiaryRecordSearchRowDto> result = Collections.unmodifiableList(this.rows);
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
     * 条件に合う行の時間の合計を返す。
     *
     * @since 0.2.0
     *
     * @return 時間の合計（分）
     */
    public long getTotalDurationMinutes() {

        final long result = this.totalDurationMinutes;
        return result;

    }

}
