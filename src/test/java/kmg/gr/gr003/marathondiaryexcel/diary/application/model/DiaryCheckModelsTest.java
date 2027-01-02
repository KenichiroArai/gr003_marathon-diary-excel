package kmg.gr.gr003.marathondiaryexcel.diary.application.model;

import java.time.YearMonth;
import java.util.List;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * 日記チェックの業務モデルのテスト
 *
 * @author KenichiroArai
 *
 * @since 0.3.0
 *
 * @version 0.3.0
 */
@SuppressWarnings({
    "nls", "static-method"
})
public class DiaryCheckModelsTest {

    /**
     * デフォルトコンストラクタ
     *
     * @since 0.3.0
     */
    public DiaryCheckModelsTest() {

        // 処理なし
    }

    /**
     * ファイルモデルのテスト - 正常系
     *
     * @since 0.3.0
     */
    @Test
    public void testFileModel_normalGetters() {

        /* 準備 */
        final DiaryCheckFileModel testTarget = new DiaryCheckFileModel("2026年/a.xlsx", YearMonth.of(2026, 1), 10L,
            List.of(), List.of("カテゴリA"), true, 31, null, true);

        /* 検証の実施 */
        Assertions.assertEquals("2026年/a.xlsx", testTarget.getRelativePath());
        Assertions.assertEquals(YearMonth.of(2026, 1), testTarget.getYearMonth());
        Assertions.assertEquals(10L, testTarget.getLastModifiedMillis());
        Assertions.assertTrue(testTarget.getRecords().isEmpty());
        Assertions.assertEquals(List.of("カテゴリA"), testTarget.getCategories());
        Assertions.assertTrue(testTarget.isCategoryColumnPresent());
        Assertions.assertEquals(31, testTarget.getMaxDay());
        Assertions.assertNull(testTarget.getErrorMessage());
        Assertions.assertTrue(testTarget.isFromCache());

    }

    /**
     * 不備モデルのテスト - 正常系
     *
     * @since 0.3.0
     */
    @Test
    public void testIssueModel_normalGetters() {

        /* 準備 */
        final DiaryCheckIssueModel testTarget = new DiaryCheckIssueModel("2026年/a.xlsx", "2026-01", "1", 2, "Number",
            "番号", "NumberMissing", "番号が無い", true);

        /* 検証の実施 */
        Assertions.assertEquals("2026年/a.xlsx", testTarget.getRelativePath());
        Assertions.assertEquals("2026-01", testTarget.getYearMonth());
        Assertions.assertEquals("1", testTarget.getSheetName());
        Assertions.assertEquals(2, testTarget.getRowNumber());
        Assertions.assertEquals("Number", testTarget.getColumnKey());
        Assertions.assertEquals("番号", testTarget.getColumnLabel());
        Assertions.assertEquals("NumberMissing", testTarget.getIssueType());
        Assertions.assertEquals("番号が無い", testTarget.getReason());
        Assertions.assertTrue(testTarget.isInProgress());

    }

    /**
     * 読み込み結果と判定結果のテスト - 正常系
     *
     * @since 0.3.0
     */
    @Test
    public void testLoadAndResult_normalGetters() {

        /* 準備 */
        final DiaryCheckFileModel   file   = new DiaryCheckFileModel("2026年/a.xlsx", YearMonth.of(2026, 1), 1L, List.of(),
            List.of(), true, 1, null, false);
        final DiaryCheckLoadModel   load   = new DiaryCheckLoadModel(List.of(file),
            List.of(new DiaryTypeErrorModel("b.xlsx", "読めない")), false);
        final DiaryCheckIssueModel  issue  = new DiaryCheckIssueModel("2026年/a.xlsx", "2026-01", "1", 2, "Start", "開始",
            "StartMissing", "開始が無い", false);
        final DiaryCheckFileSummaryModel summary = new DiaryCheckFileSummaryModel("2026年/a.xlsx", "2026-01", 1);
        final DiaryCheckResultModel      result
            = new DiaryCheckResultModel(1, List.of(summary), List.of(issue), load.getErrors());
        final DiaryCheckResultModel      emptyFiles = new DiaryCheckResultModel(1, List.of(issue), load.getErrors());

        /* 検証の実施 */
        Assertions.assertEquals(1, load.getFileCount());
        Assertions.assertEquals(1, load.getFiles().size());
        Assertions.assertEquals(1, load.getErrors().size());
        Assertions.assertFalse(load.isFromCache());
        Assertions.assertEquals("2026年/a.xlsx", summary.getRelativePath());
        Assertions.assertEquals("2026-01", summary.getYearMonth());
        Assertions.assertEquals(1, summary.getRecordCount());
        Assertions.assertEquals(1, result.getRecordCount());
        Assertions.assertEquals(1, result.getFiles().size());
        Assertions.assertEquals(1, result.getIssues().size());
        Assertions.assertEquals(1, result.getErrors().size());
        Assertions.assertTrue(emptyFiles.getFiles().isEmpty());

    }

}
