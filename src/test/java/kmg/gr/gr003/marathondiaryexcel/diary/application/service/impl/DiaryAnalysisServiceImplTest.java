package kmg.gr.gr003.marathondiaryexcel.diary.application.service.impl;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;
import org.mockito.Mockito;

import kmg.gr.gr003.marathondiaryexcel.diary.application.logic.DiaryAnalysisLogic;
import kmg.gr.gr003.marathondiaryexcel.diary.application.logic.DiaryRecordQueryLogic;
import kmg.gr.gr003.marathondiaryexcel.diary.application.logic.DiaryRecordRequestLogic;
import kmg.gr.gr003.marathondiaryexcel.diary.application.model.DiaryAnalysisResultModel;
import kmg.gr.gr003.marathondiaryexcel.diary.application.model.DiaryAnalysisRowModel;
import kmg.gr.gr003.marathondiaryexcel.diary.application.model.DiaryAnalysisSeriesModel;
import kmg.gr.gr003.marathondiaryexcel.diary.application.model.DiaryAnalysisSummaryItemModel;
import kmg.gr.gr003.marathondiaryexcel.diary.application.model.DiaryRecordChoiceListModel;
import kmg.gr.gr003.marathondiaryexcel.diary.application.model.DiaryRecordModel;
import kmg.gr.gr003.marathondiaryexcel.diary.application.model.DiaryRecordQueryModel;
import kmg.gr.gr003.marathondiaryexcel.diary.application.model.DiaryRecordRangeModel;
import kmg.gr.gr003.marathondiaryexcel.diary.application.model.DiaryTypeErrorModel;
import kmg.gr.gr003.marathondiaryexcel.diary.application.types.DiaryAnalysisTypes;
import kmg.gr.gr003.marathondiaryexcel.diary.application.types.DiaryChartTypes;
import kmg.gr.gr003.marathondiaryexcel.diary.application.types.DiaryRecordColumnTypes;
import kmg.gr.gr003.marathondiaryexcel.diary.application.types.DiaryTrendGranularityTypes;
import kmg.gr.gr003.marathondiaryexcel.diary.presentation.dto.DiaryAnalysisRequest;
import kmg.gr.gr003.marathondiaryexcel.diary.presentation.dto.DiaryAnalysisResponse;
import kmg.gr.gr003.marathondiaryexcel.diary.presentation.model.DiaryRecordPropertiesModel;

/**
 * {@link DiaryAnalysisServiceImpl} のテスト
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
public class DiaryAnalysisServiceImplTest {

    /**
     * デフォルトコンストラクタ
     *
     * @since 0.2.0
     */
    public DiaryAnalysisServiceImplTest() {

        // 処理なし
    }

    /**
     * 取り出した結果を作る。
     *
     * @since 0.2.0
     *
     * @param matched
     *                条件に合う行
     *
     * @return 取り出した結果
     */
    private static DiaryRecordQueryModel query(final List<DiaryRecordModel> matched) {

        final DiaryRecordQueryModel result = new DiaryRecordQueryModel(List.of(YearMonth.of(2026, 1)),
            new DiaryRecordRangeModel(YearMonth.of(2026, 1), YearMonth.of(2026, 1)), 1, matched, matched,
            List.of(new DiaryRecordChoiceListModel("カテゴリ", List.of("カテゴリA"))),
            List.of(new DiaryTypeErrorModel("b.xlsx", "読めない")));
        return result;

    }

    /**
     * analyze のテスト - 正常系:対応している分析（粒度の指定なしは月）
     *
     * @since 0.2.0
     */
    @Test
    public void testAnalyze_normal() {

        /* 準備 */
        final DiaryRecordQueryLogic  queryLogic    = Mockito.mock(DiaryRecordQueryLogic.class);
        final DiaryAnalysisLogic     analysisLogic = Mockito.mock(DiaryAnalysisLogic.class);
        final List<DiaryRecordModel> matched       = List.of(new DiaryRecordModel(LocalDate.of(2026, 1, 1), "a.xlsx",
            "1", 2, null, null, null, Long.valueOf(30L), null, "カテゴリA", null, null, null));
        Mockito.when(queryLogic.query(ArgumentMatchers.any())).thenReturn(DiaryAnalysisServiceImplTest.query(matched));
        Mockito
            .when(analysisLogic.analyze(ArgumentMatchers.eq(matched), ArgumentMatchers.eq(DiaryRecordColumnTypes.CATEGORY),
                ArgumentMatchers.eq(DiaryAnalysisTypes.FREQUENCY), ArgumentMatchers.eq(DiaryTrendGranularityTypes.MONTH),
                ArgumentMatchers.eq(List.of("カテゴリA")), ArgumentMatchers.any()))
            .thenReturn(new DiaryAnalysisResultModel(DiaryChartTypes.PIE,
                List.of(new DiaryAnalysisSummaryItemModel("件数", "1")),
                List.of(new DiaryAnalysisRowModel("カテゴリA", 1L, 30L, 1d, Boolean.TRUE)),
                List.of(new DiaryAnalysisSeriesModel("カテゴリA", List.of(Long.valueOf(30L))))));
        final DiaryAnalysisServiceImpl testTarget = new DiaryAnalysisServiceImpl(queryLogic, analysisLogic,
            new DiaryRecordRequestLogic(new DiaryRecordPropertiesModel(1, 12, 50, 200, 10, 6, 8, "　")));

        /* テスト対象の実行 */
        final DiaryAnalysisResponse testResult = testTarget
            .analyze(new DiaryAnalysisRequest(null, "Category", "Frequency", null));

        /* 検証の実施 */
        Assertions.assertEquals("2026-01", testResult.getFromYearMonth());
        Assertions.assertEquals("2026-01", testResult.getToYearMonth());
        Assertions.assertEquals(1, testResult.getFileCount());
        Assertions.assertEquals(1, testResult.getMatchedCount());
        Assertions.assertEquals("Category", testResult.getColumn().getKey());
        Assertions.assertEquals("カテゴリ", testResult.getColumn().getLabel());
        Assertions.assertEquals("Category", testResult.getDataType());
        Assertions.assertEquals("Frequency", testResult.getAnalysisType().getKey());
        Assertions.assertEquals("Month", testResult.getGranularity().getKey());
        Assertions.assertEquals("Pie", testResult.getChartType());
        Assertions.assertEquals("件数", testResult.getSummary().get(0).getLabel());
        Assertions.assertEquals("1", testResult.getSummary().get(0).getValue());
        Assertions.assertEquals("カテゴリA", testResult.getRows().get(0).getLabel());
        Assertions.assertEquals(1L, testResult.getRows().get(0).getCount());
        Assertions.assertEquals(30L, testResult.getRows().get(0).getTotalMinutes());
        Assertions.assertEquals(1d, testResult.getRows().get(0).getRatio(), 1e-9);
        Assertions.assertEquals(Boolean.TRUE, testResult.getRows().get(0).getInList());
        Assertions.assertEquals("カテゴリA", testResult.getSeries().get(0).getName());
        Assertions.assertEquals(List.of(Long.valueOf(30L)), testResult.getSeries().get(0).getValues());
        Assertions.assertEquals(1, testResult.getErrors().size());

    }

    /**
     * analyze のテスト - 準正常系:列のデータ型が対応していない分析
     *
     * @since 0.2.0
     */
    @Test
    public void testAnalyze_semiUnsupported() {

        /* 準備 */
        final DiaryRecordQueryLogic queryLogic    = Mockito.mock(DiaryRecordQueryLogic.class);
        final DiaryAnalysisLogic    analysisLogic = Mockito.mock(DiaryAnalysisLogic.class);
        Mockito.when(queryLogic.query(ArgumentMatchers.any()))
            .thenReturn(DiaryAnalysisServiceImplTest.query(List.of()));
        final DiaryAnalysisServiceImpl testTarget = new DiaryAnalysisServiceImpl(queryLogic, analysisLogic,
            new DiaryRecordRequestLogic(new DiaryRecordPropertiesModel(1, 12, 50, 200, 10, 6, 8, "　")));

        /* テスト対象の実行 */
        final DiaryAnalysisResponse testResult = testTarget
            .analyze(new DiaryAnalysisRequest(null, "Content", "Histogram", "Day"));

        /* 検証の実施 */
        Assertions.assertEquals("None", testResult.getChartType());
        Assertions.assertEquals("Day", testResult.getGranularity().getKey());
        Assertions.assertEquals(List.of(), testResult.getRows());
        Assertions.assertEquals(2, testResult.getErrors().size());
        Assertions.assertEquals("列「内容」では「分布」の分析を使えません", testResult.getErrors().get(1).getMessage());
        Mockito.verifyNoInteractions(analysisLogic);

    }

}
