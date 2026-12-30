package kmg.gr.gr003.marathondiaryexcel.diary.application.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import kmg.gr.gr003.marathondiaryexcel.diary.application.types.DiaryChartTypes;

/**
 * 分析の結果
 *
 * @author KenichiroArai
 *
 * @since 0.2.0
 *
 * @version 0.2.0
 */
public class DiaryAnalysisResultModel {

    /**
     * グラフの種類
     *
     * @since 0.2.0
     */
    private final DiaryChartTypes chartType;

    /**
     * 要約
     *
     * @since 0.2.0
     */
    private final List<DiaryAnalysisSummaryItemModel> summary;

    /**
     * 集計表の行
     *
     * @since 0.2.0
     */
    private final List<DiaryAnalysisRowModel> rows;

    /**
     * グラフの系列（値ごとに分けないときは空）
     *
     * @since 0.2.0
     */
    private final List<DiaryAnalysisSeriesModel> series;

    /**
     * コンストラクタ
     *
     * @since 0.2.0
     *
     * @param chartType
     *                  グラフの種類
     * @param summary
     *                  要約
     * @param rows
     *                  集計表の行
     * @param series
     *                  グラフの系列
     */
    public DiaryAnalysisResultModel(final DiaryChartTypes chartType, final List<DiaryAnalysisSummaryItemModel> summary,
        final List<DiaryAnalysisRowModel> rows, final List<DiaryAnalysisSeriesModel> series) {

        this.chartType = chartType;
        this.summary = new ArrayList<>(summary);
        this.rows = new ArrayList<>(rows);
        this.series = new ArrayList<>(series);

    }

    /**
     * グラフの種類を返す。
     *
     * @since 0.2.0
     *
     * @return グラフの種類
     */
    public DiaryChartTypes getChartType() {

        final DiaryChartTypes result = this.chartType;
        return result;

    }

    /**
     * 集計表の行を返す。
     *
     * @since 0.2.0
     *
     * @return 集計表の行
     */
    public List<DiaryAnalysisRowModel> getRows() {

        final List<DiaryAnalysisRowModel> result = Collections.unmodifiableList(this.rows);
        return result;

    }

    /**
     * グラフの系列を返す。
     *
     * @since 0.2.0
     *
     * @return 系列
     */
    public List<DiaryAnalysisSeriesModel> getSeries() {

        final List<DiaryAnalysisSeriesModel> result = Collections.unmodifiableList(this.series);
        return result;

    }

    /**
     * 要約を返す。
     *
     * @since 0.2.0
     *
     * @return 要約
     */
    public List<DiaryAnalysisSummaryItemModel> getSummary() {

        final List<DiaryAnalysisSummaryItemModel> result = Collections.unmodifiableList(this.summary);
        return result;

    }

}
