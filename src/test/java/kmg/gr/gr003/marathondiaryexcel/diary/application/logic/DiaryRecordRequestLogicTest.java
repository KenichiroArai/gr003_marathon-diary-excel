package kmg.gr.gr003.marathondiaryexcel.diary.application.logic;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import kmg.gr.gr003.marathondiaryexcel.diary.application.model.DiaryAnalysisSettingsModel;
import kmg.gr.gr003.marathondiaryexcel.diary.application.model.DiaryRecordConditionModel;
import kmg.gr.gr003.marathondiaryexcel.diary.application.model.DiaryRecordRangeModel;
import kmg.gr.gr003.marathondiaryexcel.diary.application.types.DiaryRecordColumnTypes;
import kmg.gr.gr003.marathondiaryexcel.diary.application.types.DiarySortOrderTypes;
import kmg.gr.gr003.marathondiaryexcel.diary.presentation.dto.DiaryRecordChoiceFilterDto;
import kmg.gr.gr003.marathondiaryexcel.diary.presentation.dto.DiaryRecordSearchRequest;
import kmg.gr.gr003.marathondiaryexcel.diary.presentation.model.DiaryRecordPropertiesModel;

/**
 * {@link DiaryRecordRequestLogic} のテスト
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
public class DiaryRecordRequestLogicTest {

    /**
     * ファイルがある年月
     *
     * @since 0.2.0
     */
    private static final List<YearMonth> YEAR_MONTHS = List.of(YearMonth.of(2025, 10), YearMonth.of(2026, 1));

    /**
     * デフォルトコンストラクタ
     *
     * @since 0.2.0
     */
    public DiaryRecordRequestLogicTest() {

        // 処理なし
    }

    /**
     * テスト対象を作る（既定 1 か月、最大 3 か月、50 件、最大 200 件）。
     *
     * @since 0.2.0
     *
     * @return テスト対象
     */
    private static DiaryRecordRequestLogic create() {

        final DiaryRecordRequestLogic result = new DiaryRecordRequestLogic(
            new DiaryRecordPropertiesModel(1, 3, 50, 200, 10, 6, 8, "　"));
        return result;

    }

    /**
     * resolvePage のテスト - 正常系
     *
     * @since 0.2.0
     */
    @Test
    public void testResolvePage_normal() {

        /* 準備 */
        final DiaryRecordRequestLogic testTarget = DiaryRecordRequestLogicTest.create();

        /* テスト対象の実行・検証の実施 */
        Assertions.assertEquals(1, testTarget.resolvePage(null, 5));
        Assertions.assertEquals(1, testTarget.resolvePage(Integer.valueOf(0), 5));
        Assertions.assertEquals(3, testTarget.resolvePage(Integer.valueOf(3), 5));
        Assertions.assertEquals(5, testTarget.resolvePage(Integer.valueOf(9), 5), "ページ数に収める");

    }

    /**
     * resolvePageSize のテスト - 正常系
     *
     * @since 0.2.0
     */
    @Test
    public void testResolvePageSize_normal() {

        /* 準備 */
        final DiaryRecordRequestLogic testTarget = DiaryRecordRequestLogicTest.create();

        /* テスト対象の実行・検証の実施 */
        Assertions.assertEquals(50, testTarget.resolvePageSize(null));
        Assertions.assertEquals(50, testTarget.resolvePageSize(Integer.valueOf(0)));
        Assertions.assertEquals(20, testTarget.resolvePageSize(Integer.valueOf(20)));
        Assertions.assertEquals(200, testTarget.resolvePageSize(Integer.valueOf(999)), "最大の件数に収める");

    }

    /**
     * resolveRange のテスト - 正常系:指定なしは最新の既定の月数
     *
     * @since 0.2.0
     */
    @Test
    public void testResolveRange_normalDefault() {

        /* 準備 */
        final DiaryRecordRequestLogic testTarget = DiaryRecordRequestLogicTest.create();

        /* テスト対象の実行 */
        final DiaryRecordRangeModel testResult = testTarget.resolveRange(DiaryRecordRequestLogicTest.YEAR_MONTHS, null,
            "  ");

        /* 検証の実施 */
        Assertions.assertEquals(YearMonth.of(2026, 1), testResult.getFrom());
        Assertions.assertEquals(YearMonth.of(2026, 1), testResult.getTo());

    }

    /**
     * resolveRange のテスト - 正常系:指定あり、入れ替え、最大の月数に寄せる
     *
     * @since 0.2.0
     */
    @Test
    public void testResolveRange_normalSpecified() {

        /* 準備 */
        final DiaryRecordRequestLogic testTarget = DiaryRecordRequestLogicTest.create();

        /* テスト対象の実行 */
        final DiaryRecordRangeModel specified = testTarget.resolveRange(DiaryRecordRequestLogicTest.YEAR_MONTHS,
            " 2025-11 ", "2025-12");
        final DiaryRecordRangeModel reversed  = testTarget.resolveRange(DiaryRecordRequestLogicTest.YEAR_MONTHS,
            "2025-12", "2025-11");
        final DiaryRecordRangeModel clamped   = testTarget.resolveRange(DiaryRecordRequestLogicTest.YEAR_MONTHS,
            "2025-01", "2025-12");

        /* 検証の実施 */
        Assertions.assertEquals(YearMonth.of(2025, 11), specified.getFrom());
        Assertions.assertEquals(YearMonth.of(2025, 12), specified.getTo());
        Assertions.assertEquals(YearMonth.of(2025, 11), reversed.getFrom());
        Assertions.assertEquals(YearMonth.of(2025, 12), reversed.getTo());
        Assertions.assertEquals(YearMonth.of(2025, 10), clamped.getFrom());
        Assertions.assertEquals(YearMonth.of(2025, 12), clamped.getTo());

    }

    /**
     * resolveRange のテスト - 準正常系:ファイルなし、読めない年月
     *
     * @since 0.2.0
     */
    @Test
    public void testResolveRange_semi() {

        /* 準備 */
        final DiaryRecordRequestLogic testTarget = DiaryRecordRequestLogicTest.create();

        /* テスト対象の実行 */
        final DiaryRecordRangeModel empty   = testTarget.resolveRange(List.of(), "2025-01", "2025-12");
        final DiaryRecordRangeModel invalid = testTarget.resolveRange(DiaryRecordRequestLogicTest.YEAR_MONTHS,
            "2025/11", "x");

        /* 検証の実施 */
        Assertions.assertFalse(empty.isPresent());
        Assertions.assertEquals(YearMonth.of(2026, 1), invalid.getFrom(), "読めない値は未指定とする");
        Assertions.assertEquals(YearMonth.of(2026, 1), invalid.getTo());

    }

    /**
     * toAnalysisSettings のテスト - 正常系
     *
     * @since 0.2.0
     */
    @Test
    public void testToAnalysisSettings_normal() {

        /* 準備 */
        final DiaryRecordRequestLogic testTarget = DiaryRecordRequestLogicTest.create();

        /* テスト対象の実行 */
        final DiaryAnalysisSettingsModel testResult = testTarget.toAnalysisSettings();

        /* 検証の実施 */
        Assertions.assertEquals(10, testResult.getFrequencyTopN());
        Assertions.assertEquals(6, testResult.getPieMaxSlices());
        Assertions.assertEquals(8, testResult.getHistogramBinCount());
        Assertions.assertEquals("　", testResult.getTopicDelimiter());

    }

    /**
     * toCondition のテスト - 正常系:値のある条件
     *
     * @since 0.2.0
     */
    @Test
    public void testToCondition_normal() {

        /* 準備 */
        final DiaryRecordRequestLogic  testTarget = DiaryRecordRequestLogicTest.create();
        final DiaryRecordSearchRequest request    = new DiaryRecordSearchRequest(null, null, "2026-01-02",
            " 2026-01-31 ", " 作業X　#0001  テスト ",
            List.of(new DiaryRecordChoiceFilterDto("Category", List.of("カテゴリA")),
                new DiaryRecordChoiceFilterDto("Unknown", List.of("カテゴリB")),
                new DiaryRecordChoiceFilterDto("TicketStatus", List.of())),
            Long.valueOf(10L), Long.valueOf(120L), "Duration", "Desc", null, null);

        /* テスト対象の実行 */
        final DiaryRecordConditionModel testResult = testTarget.toCondition(request);

        /* 検証の実施 */
        Assertions.assertEquals(LocalDate.of(2026, 1, 2), testResult.getDateFrom());
        Assertions.assertEquals(LocalDate.of(2026, 1, 31), testResult.getDateTo());
        Assertions.assertEquals(List.of("作業X", "#0001", "テスト"), testResult.getKeywords());
        Assertions.assertEquals(1, testResult.getChoiceFilters().size(), "列の無い条件と値の無い条件は除く");
        Assertions.assertEquals(DiaryRecordColumnTypes.CATEGORY, testResult.getChoiceFilters().get(0).getColumn());
        Assertions.assertEquals(List.of("カテゴリA"), testResult.getChoiceFilters().get(0).getValues());
        Assertions.assertEquals(Long.valueOf(10L), testResult.getMinDurationMinutes());
        Assertions.assertEquals(Long.valueOf(120L), testResult.getMaxDurationMinutes());
        Assertions.assertEquals(DiaryRecordColumnTypes.DURATION, testResult.getSortColumn());
        Assertions.assertEquals(DiarySortOrderTypes.DESC, testResult.getSortOrder());

    }

    /**
     * toCondition のテスト - 準正常系:空と読めない値
     *
     * @since 0.2.0
     */
    @Test
    public void testToCondition_semi() {

        /* 準備 */
        final DiaryRecordRequestLogic  testTarget = DiaryRecordRequestLogicTest.create();
        final DiaryRecordSearchRequest request    = new DiaryRecordSearchRequest(null, null, null, "2026/01/31", " ",
            null, null, null, null, null, null, null);

        /* テスト対象の実行 */
        final DiaryRecordConditionModel testResult = testTarget.toCondition(request);

        /* 検証の実施 */
        Assertions.assertNull(testResult.getDateFrom());
        Assertions.assertNull(testResult.getDateTo());
        Assertions.assertEquals(List.of(), testResult.getKeywords());
        Assertions.assertEquals(List.of(), testResult.getChoiceFilters());
        Assertions.assertEquals(DiaryRecordColumnTypes.NONE, testResult.getSortColumn());
        Assertions.assertEquals(DiarySortOrderTypes.NONE, testResult.getSortOrder());

    }

}
