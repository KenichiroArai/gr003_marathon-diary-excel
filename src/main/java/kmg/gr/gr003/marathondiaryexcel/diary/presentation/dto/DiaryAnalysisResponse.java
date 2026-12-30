package kmg.gr.gr003.marathondiaryexcel.diary.presentation.dto;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 日記分析のレスポンス
 *
 * @author KenichiroArai
 *
 * @since 0.2.0
 *
 * @version 0.2.0
 */
public class DiaryAnalysisResponse {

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
     * 条件に合う行数
     *
     * @since 0.2.0
     */
    private final int matchedCount;

    /**
     * 列
     *
     * @since 0.2.0
     */
    private final DiaryRecordOptionDto column;

    /**
     * 列のデータ型のキー
     *
     * @since 0.2.0
     */
    private final String dataType;

    /**
     * 分析の種類
     *
     * @since 0.2.0
     */
    private final DiaryRecordOptionDto analysisType;

    /**
     * 推移の粒度
     *
     * @since 0.2.0
     */
    private final DiaryRecordOptionDto granularity;

    /**
     * グラフの種類のキー
     *
     * @since 0.2.0
     */
    private final String chartType;

    /**
     * 要約
     *
     * @since 0.2.0
     */
    private final List<DiaryAnalysisSummaryItemDto> summary;

    /**
     * 集計表の行
     *
     * @since 0.2.0
     */
    private final List<DiaryAnalysisRowDto> rows;

    /**
     * グラフの系列（値ごとに分けないときは空）
     *
     * @since 0.2.0
     */
    private final List<DiaryAnalysisSeriesDto> series;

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
     *                      読み込んだ範囲の開始の年月
     * @param toYearMonth
     *                      読み込んだ範囲の終了の年月
     * @param fileCount
     *                      読み込んだファイル数
     * @param matchedCount
     *                      条件に合う行数
     * @param column
     *                      列
     * @param dataType
     *                      列のデータ型のキー
     * @param analysisType
     *                      分析の種類
     * @param granularity
     *                      推移の粒度
     * @param chartType
     *                      グラフの種類のキー
     * @param summary
     *                      要約
     * @param rows
     *                      集計表の行
     * @param series
     *                      グラフの系列
     * @param errors
     *                      エラー
     */
    public DiaryAnalysisResponse(final String fromYearMonth, final String toYearMonth, final int fileCount,
        final int matchedCount, final DiaryRecordOptionDto column, final String dataType,
        final DiaryRecordOptionDto analysisType, final DiaryRecordOptionDto granularity, final String chartType,
        final List<DiaryAnalysisSummaryItemDto> summary, final List<DiaryAnalysisRowDto> rows,
        final List<DiaryAnalysisSeriesDto> series, final List<DiaryTypeErrorDto> errors) {

        this.fromYearMonth = fromYearMonth;
        this.toYearMonth = toYearMonth;
        this.fileCount = fileCount;
        this.matchedCount = matchedCount;
        this.column = column;
        this.dataType = dataType;
        this.analysisType = analysisType;
        this.granularity = granularity;
        this.chartType = chartType;
        this.summary = new ArrayList<>(summary);
        this.rows = new ArrayList<>(rows);
        this.series = new ArrayList<>(series);
        this.errors = new ArrayList<>(errors);

    }

    /**
     * 分析の種類を返す。
     *
     * @since 0.2.0
     *
     * @return 分析の種類
     */
    public DiaryRecordOptionDto getAnalysisType() {

        final DiaryRecordOptionDto result = this.analysisType;
        return result;

    }

    /**
     * グラフの種類のキーを返す。
     *
     * @since 0.2.0
     *
     * @return グラフの種類のキー
     */
    public String getChartType() {

        final String result = this.chartType;
        return result;

    }

    /**
     * 列を返す。
     *
     * @since 0.2.0
     *
     * @return 列
     */
    public DiaryRecordOptionDto getColumn() {

        final DiaryRecordOptionDto result = this.column;
        return result;

    }

    /**
     * 列のデータ型のキーを返す。
     *
     * @since 0.2.0
     *
     * @return データ型のキー
     */
    public String getDataType() {

        final String result = this.dataType;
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
     * 推移の粒度を返す。
     *
     * @since 0.2.0
     *
     * @return 粒度
     */
    public DiaryRecordOptionDto getGranularity() {

        final DiaryRecordOptionDto result = this.granularity;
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
     * 集計表の行を返す。
     *
     * @since 0.2.0
     *
     * @return 行
     */
    public List<DiaryAnalysisRowDto> getRows() {

        final List<DiaryAnalysisRowDto> result = Collections.unmodifiableList(this.rows);
        return result;

    }

    /**
     * グラフの系列を返す。
     *
     * @since 0.2.0
     *
     * @return 系列
     */
    public List<DiaryAnalysisSeriesDto> getSeries() {

        final List<DiaryAnalysisSeriesDto> result = Collections.unmodifiableList(this.series);
        return result;

    }

    /**
     * 要約を返す。
     *
     * @since 0.2.0
     *
     * @return 要約
     */
    public List<DiaryAnalysisSummaryItemDto> getSummary() {

        final List<DiaryAnalysisSummaryItemDto> result = Collections.unmodifiableList(this.summary);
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

}
