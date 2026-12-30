package kmg.gr.gr003.marathondiaryexcel.diary.domain.logic.impl;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import kmg.gr.gr003.marathondiaryexcel.diary.application.logic.DiaryRecordFormatLogic;
import kmg.gr.gr003.marathondiaryexcel.diary.application.model.DiaryAnalysisResultModel;
import kmg.gr.gr003.marathondiaryexcel.diary.application.model.DiaryAnalysisRowModel;
import kmg.gr.gr003.marathondiaryexcel.diary.application.model.DiaryAnalysisSettingsModel;
import kmg.gr.gr003.marathondiaryexcel.diary.application.model.DiaryAnalysisSummaryItemModel;
import kmg.gr.gr003.marathondiaryexcel.diary.application.model.DiaryRecordModel;
import kmg.gr.gr003.marathondiaryexcel.diary.application.types.DiaryAnalysisTypes;
import kmg.gr.gr003.marathondiaryexcel.diary.application.types.DiaryChartTypes;
import kmg.gr.gr003.marathondiaryexcel.diary.application.types.DiaryRecordColumnTypes;
import kmg.gr.gr003.marathondiaryexcel.diary.application.types.DiaryTrendGranularityTypes;

/**
 * {@link DiaryAnalysisLogicImpl} のテスト
 *
 * @author KenichiroArai
 *
 * @since 0.2.0
 *
 * @version 0.2.0
 */
@SuppressWarnings({
    "nls", "static-method"
})
public class DiaryAnalysisLogicImplTest {

    /**
     * 分析の設定（上位 2 件、円グラフは 2 区分まで、ヒストグラムは 2 区間、区切りは全角スペース）
     *
     * @since 0.2.0
     */
    private static final DiaryAnalysisSettingsModel SETTINGS = new DiaryAnalysisSettingsModel(2, 2, 2, "　");

    /**
     * デフォルトコンストラクタ
     *
     * @since 0.2.0
     */
    public DiaryAnalysisLogicImplTest() {

        // 処理なし
    }

    /**
     * 分析する。
     *
     * @since 0.2.0
     *
     * @param records
     *                     日記の行
     * @param column
     *                     列
     * @param analysisType
     *                     分析の種類
     * @param granularity
     *                     粒度
     * @param listValues
     *                     「リスト」シートの値
     *
     * @return 分析の結果
     */
    private static DiaryAnalysisResultModel analyze(final List<DiaryRecordModel> records,
        final DiaryRecordColumnTypes column, final DiaryAnalysisTypes analysisType,
        final DiaryTrendGranularityTypes granularity, final List<String> listValues) {

        final DiaryAnalysisLogicImpl   testTarget = new DiaryAnalysisLogicImpl(new DiaryRecordFormatLogic());
        final DiaryAnalysisResultModel result     = testTarget.analyze(records, column, analysisType, granularity,
            listValues, DiaryAnalysisLogicImplTest.SETTINGS);
        return result;

    }

    /**
     * 行を作る。
     *
     * @since 0.2.0
     *
     * @param date
     *                 日付
     * @param start
     *                 開始（分）
     * @param duration
     *                 時間（分）
     * @param category
     *                 カテゴリ
     * @param content
     *                 内容
     *
     * @return 行
     */
    private static DiaryRecordModel record(final LocalDate date, final Long start, final Long duration,
        final String category, final String content) {

        final DiaryRecordModel result = new DiaryRecordModel(date, "a.xlsx", "1", 2, null, start, null, duration, null,
            category, null, content, null);
        return result;

    }

    /**
     * 集計表の行の名前を返す。
     *
     * @since 0.2.0
     *
     * @param rows
     *             集計表の行
     *
     * @return 名前
     */
    private static List<String> labels(final List<DiaryAnalysisRowModel> rows) {

        final List<String> result = rows.stream().map(DiaryAnalysisRowModel::getLabel).toList();
        return result;

    }

    /**
     * 要約の値を返す。
     *
     * @since 0.2.0
     *
     * @param summary
     *                要約
     *
     * @return 「項目名=値」の並び
     */
    private static List<String> summary(final List<DiaryAnalysisSummaryItemModel> summary) {

        final List<String> result = summary.stream().map(item -> item.getLabel() + "=" + item.getValue()).toList();
        return result;

    }

    /**
     * analyze のテスト - 正常系:頻度（リストと突き合わせる）
     *
     * @since 0.2.0
     */
    @Test
    public void testAnalyze_normalFrequencyWithList() {

        /* 準備 */
        final LocalDate              date    = LocalDate.of(2026, 1, 5);
        final List<DiaryRecordModel> records = List.of(
            DiaryAnalysisLogicImplTest.record(date, null, Long.valueOf(60L), "カテゴリA", null),
            DiaryAnalysisLogicImplTest.record(date, null, Long.valueOf(30L), "カテゴリA", null),
            DiaryAnalysisLogicImplTest.record(date, null, null, "カテゴリZ", null),
            DiaryAnalysisLogicImplTest.record(date, null, Long.valueOf(10L), null, null));

        /* テスト対象の実行 */
        final DiaryAnalysisResultModel testResult = DiaryAnalysisLogicImplTest.analyze(records,
            DiaryRecordColumnTypes.CATEGORY, DiaryAnalysisTypes.FREQUENCY, DiaryTrendGranularityTypes.NONE,
            List.of("カテゴリA", "カテゴリB"));

        /* 検証の準備 */
        final List<DiaryAnalysisRowModel> rows = testResult.getRows();

        /* 検証の実施 */
        Assertions.assertEquals(List.of("カテゴリA", "カテゴリZ", "(空欄)", "カテゴリB"), DiaryAnalysisLogicImplTest.labels(rows),
            "件数の多い順、リストの件数 0 の値も出す");
        Assertions.assertEquals(2L, rows.get(0).getCount());
        Assertions.assertEquals(90L, rows.get(0).getTotalMinutes());
        Assertions.assertEquals(0.5d, rows.get(0).getRatio(), 1e-9);
        Assertions.assertEquals(Boolean.TRUE, rows.get(0).getInList());
        Assertions.assertEquals(Boolean.FALSE, rows.get(1).getInList(), "リスト外の値");
        Assertions.assertNull(rows.get(2).getInList(), "空欄は突き合わせない");
        Assertions.assertEquals(0L, rows.get(3).getCount());
        Assertions.assertEquals(DiaryChartTypes.HORIZONTAL_BAR, testResult.getChartType(), "件数のある区分が多い");
        Assertions.assertEquals(List.of("件数=4", "合計時間=1:40", "種類数=3", "リスト外の値の数=1"),
            DiaryAnalysisLogicImplTest.summary(testResult.getSummary()));
        Assertions.assertEquals(List.of(), testResult.getSeries());

    }

    /**
     * analyze のテスト - 正常系:頻度（リストなし、上位とその他）
     *
     * @since 0.2.0
     */
    @Test
    public void testAnalyze_normalFrequencyTopAndOther() {

        /* 準備 */
        final LocalDate              date    = LocalDate.of(2026, 1, 5);
        final List<DiaryRecordModel> records = List.of(
            DiaryAnalysisLogicImplTest.record(date, null, null, null, "作業X"),
            DiaryAnalysisLogicImplTest.record(date, null, null, null, "作業X"),
            DiaryAnalysisLogicImplTest.record(date, null, null, null, "作業Y"),
            DiaryAnalysisLogicImplTest.record(date, null, null, null, "作業Z"));

        /* テスト対象の実行 */
        final DiaryAnalysisResultModel testResult = DiaryAnalysisLogicImplTest.analyze(records,
            DiaryRecordColumnTypes.CONTENT, DiaryAnalysisTypes.FREQUENCY, DiaryTrendGranularityTypes.NONE, List.of());

        /* 検証の実施 */
        Assertions.assertEquals(List.of("作業X", "作業Y", "その他"), DiaryAnalysisLogicImplTest.labels(testResult.getRows()));
        Assertions.assertNull(testResult.getRows().get(0).getInList());
        Assertions.assertEquals(1L, testResult.getRows().get(2).getCount());
        Assertions.assertEquals(DiaryChartTypes.HORIZONTAL_BAR, testResult.getChartType());

    }

    /**
     * analyze のテスト - 正常系:頻度（区分が少なければ円グラフ）
     *
     * @since 0.2.0
     */
    @Test
    public void testAnalyze_normalFrequencyPie() {

        /* 準備 */
        final LocalDate              date    = LocalDate.of(2026, 1, 5);
        final List<DiaryRecordModel> records = List.of(
            DiaryAnalysisLogicImplTest.record(date, null, null, "カテゴリA", null),
            DiaryAnalysisLogicImplTest.record(date, null, null, "カテゴリB", null));

        /* テスト対象の実行 */
        final DiaryAnalysisResultModel testResult = DiaryAnalysisLogicImplTest.analyze(records,
            DiaryRecordColumnTypes.CATEGORY, DiaryAnalysisTypes.FREQUENCY, DiaryTrendGranularityTypes.NONE, List.of());

        /* 検証の実施 */
        Assertions.assertEquals(DiaryChartTypes.PIE, testResult.getChartType());
        Assertions.assertEquals(2, testResult.getRows().size(), "上位件数以下はその他にまとめない");

    }

    /**
     * analyze のテスト - 正常系:基本統計
     *
     * @since 0.2.0
     */
    @Test
    public void testAnalyze_normalStatistics() {

        /* 準備 */
        final LocalDate              date    = LocalDate.of(2026, 1, 5);
        final List<DiaryRecordModel> records = List.of(
            DiaryAnalysisLogicImplTest.record(date, null, Long.valueOf(90L), null, null),
            DiaryAnalysisLogicImplTest.record(date, null, Long.valueOf(30L), null, null),
            DiaryAnalysisLogicImplTest.record(date, null, Long.valueOf(61L), null, null),
            DiaryAnalysisLogicImplTest.record(date, null, Long.valueOf(15L), null, null),
            DiaryAnalysisLogicImplTest.record(date, null, null, null, null));

        /* テスト対象の実行 */
        final DiaryAnalysisResultModel testResult = DiaryAnalysisLogicImplTest.analyze(records,
            DiaryRecordColumnTypes.DURATION, DiaryAnalysisTypes.STATISTICS, DiaryTrendGranularityTypes.NONE, List.of());
        final DiaryAnalysisResultModel empty      = DiaryAnalysisLogicImplTest.analyze(List.of(),
            DiaryRecordColumnTypes.DURATION, DiaryAnalysisTypes.STATISTICS, DiaryTrendGranularityTypes.NONE, List.of());

        /* 検証の実施 */
        Assertions.assertEquals(DiaryChartTypes.TABLE, testResult.getChartType());
        Assertions.assertEquals(List.of("件数=5", "合計時間=3:16", "空欄数=1", "最小=0:15", "最大=1:30", "平均=0:49", "中央値=0:30"),
            DiaryAnalysisLogicImplTest.summary(testResult.getSummary()));
        Assertions.assertEquals(List.of(), testResult.getRows());
        Assertions.assertEquals(List.of("件数=0", "合計時間=0:00", "空欄数=0"),
            DiaryAnalysisLogicImplTest.summary(empty.getSummary()));

    }

    /**
     * analyze のテスト - 正常系:分布
     *
     * @since 0.2.0
     */
    @Test
    public void testAnalyze_normalHistogram() {

        /* 準備 */
        final LocalDate              date    = LocalDate.of(2026, 1, 5);
        final List<DiaryRecordModel> records = List.of(
            DiaryAnalysisLogicImplTest.record(date, null, Long.valueOf(10L), null, null),
            DiaryAnalysisLogicImplTest.record(date, null, Long.valueOf(14L), null, null),
            DiaryAnalysisLogicImplTest.record(date, null, Long.valueOf(15L), null, null),
            DiaryAnalysisLogicImplTest.record(date, null, null, null, null));

        /* テスト対象の実行 */
        final DiaryAnalysisResultModel testResult = DiaryAnalysisLogicImplTest.analyze(records,
            DiaryRecordColumnTypes.DURATION, DiaryAnalysisTypes.HISTOGRAM, DiaryTrendGranularityTypes.NONE, List.of());
        final DiaryAnalysisResultModel empty      = DiaryAnalysisLogicImplTest.analyze(List.of(),
            DiaryRecordColumnTypes.DURATION, DiaryAnalysisTypes.HISTOGRAM, DiaryTrendGranularityTypes.NONE, List.of());

        /* 検証の実施 */
        Assertions.assertEquals(DiaryChartTypes.BAR, testResult.getChartType());
        Assertions.assertEquals(List.of("0:10〜0:12", "0:13〜0:15"), DiaryAnalysisLogicImplTest.labels(testResult.getRows()));
        Assertions.assertEquals(1L, testResult.getRows().get(0).getCount());
        Assertions.assertEquals(2L, testResult.getRows().get(1).getCount());
        Assertions.assertEquals(29L, testResult.getRows().get(1).getTotalMinutes());
        Assertions.assertEquals("空欄数=1", DiaryAnalysisLogicImplTest.summary(testResult.getSummary()).get(2));
        Assertions.assertEquals(List.of(), empty.getRows());

    }

    /**
     * analyze のテスト - 正常系:時間帯別
     *
     * @since 0.2.0
     */
    @Test
    public void testAnalyze_normalHourOfDay() {

        /* 準備 */
        final LocalDate              date    = LocalDate.of(2026, 1, 5);
        final List<DiaryRecordModel> records = List.of(
            DiaryAnalysisLogicImplTest.record(date, Long.valueOf(545L), Long.valueOf(15L), null, null),
            DiaryAnalysisLogicImplTest.record(date, Long.valueOf(1500L), null, null, null),
            DiaryAnalysisLogicImplTest.record(date, null, null, null, null));

        /* テスト対象の実行 */
        final DiaryAnalysisResultModel testResult = DiaryAnalysisLogicImplTest.analyze(records,
            DiaryRecordColumnTypes.START, DiaryAnalysisTypes.HOUR_OF_DAY, DiaryTrendGranularityTypes.NONE, List.of());

        /* 検証の実施 */
        Assertions.assertEquals(24, testResult.getRows().size());
        Assertions.assertEquals("9時", testResult.getRows().get(9).getLabel());
        Assertions.assertEquals(1L, testResult.getRows().get(9).getCount());
        Assertions.assertEquals(1L, testResult.getRows().get(1).getCount(), "25 時は 1 時台");
        Assertions.assertEquals("空欄数=1", DiaryAnalysisLogicImplTest.summary(testResult.getSummary()).get(2));
        Assertions.assertEquals(DiaryChartTypes.BAR, testResult.getChartType());

    }

    /**
     * analyze のテスト - 正常系:指定無しの分析は空
     *
     * @since 0.2.0
     */
    @Test
    public void testAnalyze_normalNone() {

        /* テスト対象の実行 */
        final DiaryAnalysisResultModel testResult = DiaryAnalysisLogicImplTest.analyze(List.of(),
            DiaryRecordColumnTypes.NONE, DiaryAnalysisTypes.NONE, DiaryTrendGranularityTypes.NONE, List.of());

        /* 検証の実施 */
        Assertions.assertEquals(DiaryChartTypes.NONE, testResult.getChartType());
        Assertions.assertEquals(List.of(), testResult.getRows());
        Assertions.assertEquals(2, testResult.getSummary().size());

    }

    /**
     * analyze のテスト - 正常系:話題
     *
     * @since 0.2.0
     */
    @Test
    public void testAnalyze_normalTopic() {

        /* 準備 */
        final LocalDate              date    = LocalDate.of(2026, 1, 5);
        final List<DiaryRecordModel> records = List.of(
            DiaryAnalysisLogicImplTest.record(date, null, Long.valueOf(20L), null, "作業X　テスト内容"),
            DiaryAnalysisLogicImplTest.record(date, null, Long.valueOf(10L), null, "作業X　確認"),
            DiaryAnalysisLogicImplTest.record(date, null, null, null, "作業Y"),
            DiaryAnalysisLogicImplTest.record(date, null, null, null, "　区切りから始まる"),
            DiaryAnalysisLogicImplTest.record(date, null, null, null, null));

        /* テスト対象の実行 */
        final DiaryAnalysisResultModel testResult = DiaryAnalysisLogicImplTest.analyze(records,
            DiaryRecordColumnTypes.CONTENT, DiaryAnalysisTypes.TOPIC, DiaryTrendGranularityTypes.NONE, List.of());

        /* 検証の実施 */
        Assertions.assertEquals(List.of("作業X", "(空欄)", "その他"), DiaryAnalysisLogicImplTest.labels(testResult.getRows()));
        Assertions.assertEquals(30L, testResult.getRows().get(0).getTotalMinutes());
        Assertions.assertEquals(2L, testResult.getRows().get(1).getCount(), "空と区切りから始まる内容は空欄");
        Assertions.assertEquals("種類数=3", DiaryAnalysisLogicImplTest.summary(testResult.getSummary()).get(2));
        Assertions.assertEquals(DiaryChartTypes.HORIZONTAL_BAR, testResult.getChartType());

    }

    /**
     * analyze のテスト - 正常系:推移（カテゴリは値ごとの系列に分ける）
     *
     * @since 0.2.0
     */
    @Test
    public void testAnalyze_normalTrendCategory() {

        /* 準備 */
        final List<DiaryRecordModel> records = List.of(
            DiaryAnalysisLogicImplTest.record(LocalDate.of(2025, 11, 30), null, Long.valueOf(60L), "カテゴリA", null),
            DiaryAnalysisLogicImplTest.record(LocalDate.of(2026, 1, 2), null, Long.valueOf(30L), "カテゴリB", null),
            DiaryAnalysisLogicImplTest.record(LocalDate.of(2026, 1, 3), null, Long.valueOf(5L), "カテゴリC", null),
            DiaryAnalysisLogicImplTest.record(LocalDate.of(2026, 1, 3), null, Long.valueOf(1L), null, null));

        /* テスト対象の実行 */
        final DiaryAnalysisResultModel testResult = DiaryAnalysisLogicImplTest.analyze(records,
            DiaryRecordColumnTypes.CATEGORY, DiaryAnalysisTypes.TREND, DiaryTrendGranularityTypes.NONE, List.of());

        /* 検証の実施 */
        Assertions.assertEquals(DiaryChartTypes.LINE, testResult.getChartType());
        Assertions.assertEquals(List.of("2025-11", "2025-12", "2026-01"),
            DiaryAnalysisLogicImplTest.labels(testResult.getRows()), "件数 0 の月も切れ目なく並べる");
        Assertions.assertEquals(0L, testResult.getRows().get(1).getCount());
        Assertions.assertEquals(3, testResult.getSeries().size());
        Assertions.assertEquals("カテゴリA", testResult.getSeries().get(0).getName());
        Assertions.assertEquals(List.of(Long.valueOf(60L), Long.valueOf(0L), Long.valueOf(0L)),
            testResult.getSeries().get(0).getValues());
        Assertions.assertEquals("その他", testResult.getSeries().get(2).getName());
        Assertions.assertEquals(List.of(Long.valueOf(0L), Long.valueOf(0L), Long.valueOf(6L)),
            testResult.getSeries().get(2).getValues());
        Assertions.assertEquals("期間数=3", DiaryAnalysisLogicImplTest.summary(testResult.getSummary()).get(2));

    }

    /**
     * analyze のテスト - 正常系:推移（日・年の粒度、カテゴリでない列、行なし）
     *
     * @since 0.2.0
     */
    @Test
    public void testAnalyze_normalTrendGranularity() {

        /* 準備 */
        final List<DiaryRecordModel> records = List.of(
            DiaryAnalysisLogicImplTest.record(LocalDate.of(2025, 12, 31), null, Long.valueOf(60L), "カテゴリA", null),
            DiaryAnalysisLogicImplTest.record(LocalDate.of(2026, 1, 2), null, Long.valueOf(30L), null, null));

        /* テスト対象の実行 */
        final DiaryAnalysisResultModel day   = DiaryAnalysisLogicImplTest.analyze(records,
            DiaryRecordColumnTypes.DURATION, DiaryAnalysisTypes.TREND, DiaryTrendGranularityTypes.DAY, List.of());
        final DiaryAnalysisResultModel year  = DiaryAnalysisLogicImplTest.analyze(records,
            DiaryRecordColumnTypes.DATE, DiaryAnalysisTypes.TREND, DiaryTrendGranularityTypes.YEAR, List.of());
        final DiaryAnalysisResultModel empty = DiaryAnalysisLogicImplTest.analyze(List.of(),
            DiaryRecordColumnTypes.CATEGORY, DiaryAnalysisTypes.TREND, DiaryTrendGranularityTypes.MONTH, List.of());

        /* 検証の実施 */
        Assertions.assertEquals(List.of("2025-12-31", "2026-01-01", "2026-01-02"),
            DiaryAnalysisLogicImplTest.labels(day.getRows()));
        Assertions.assertEquals(List.of(), day.getSeries());
        Assertions.assertEquals(List.of("2025", "2026"), DiaryAnalysisLogicImplTest.labels(year.getRows()));
        Assertions.assertEquals(List.of(), empty.getRows());
        Assertions.assertEquals(List.of(), empty.getSeries());

    }

    /**
     * analyze のテスト - 正常系:曜日別
     *
     * @since 0.2.0
     */
    @Test
    public void testAnalyze_normalWeekday() {

        /* 準備 */
        final List<DiaryRecordModel> records = List.of(
            DiaryAnalysisLogicImplTest.record(LocalDate.of(2026, 1, 5), null, Long.valueOf(60L), null, null),
            DiaryAnalysisLogicImplTest.record(LocalDate.of(2026, 1, 11), null, null, null, null));

        /* テスト対象の実行 */
        final DiaryAnalysisResultModel testResult = DiaryAnalysisLogicImplTest.analyze(records,
            DiaryRecordColumnTypes.DATE, DiaryAnalysisTypes.WEEKDAY, DiaryTrendGranularityTypes.NONE, List.of());
        final DiaryAnalysisResultModel empty      = DiaryAnalysisLogicImplTest.analyze(List.of(),
            DiaryRecordColumnTypes.DATE, DiaryAnalysisTypes.WEEKDAY, DiaryTrendGranularityTypes.NONE, List.of());

        /* 検証の実施 */
        Assertions.assertEquals(List.of("月", "火", "水", "木", "金", "土", "日"),
            DiaryAnalysisLogicImplTest.labels(testResult.getRows()));
        Assertions.assertEquals(1L, testResult.getRows().get(0).getCount(), "2026-01-05 は月曜");
        Assertions.assertEquals(60L, testResult.getRows().get(0).getTotalMinutes());
        Assertions.assertEquals(1L, testResult.getRows().get(6).getCount(), "2026-01-11 は日曜");
        Assertions.assertEquals(0d, empty.getRows().get(0).getRatio(), 1e-9, "件数が無いときの割合は 0");

    }

}
