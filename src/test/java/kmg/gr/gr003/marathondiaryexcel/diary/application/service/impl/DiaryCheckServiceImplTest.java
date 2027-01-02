package kmg.gr.gr003.marathondiaryexcel.diary.application.service.impl;

import java.nio.file.Path;
import java.time.YearMonth;
import java.util.List;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;
import org.mockito.Mockito;

import kmg.gr.gr003.marathondiaryexcel.diary.application.logic.DiaryCheckLoadLogic;
import kmg.gr.gr003.marathondiaryexcel.diary.application.logic.DiaryCheckLogic;
import kmg.gr.gr003.marathondiaryexcel.diary.application.model.DiaryCheckFileModel;
import kmg.gr.gr003.marathondiaryexcel.diary.application.model.DiaryCheckFileSummaryModel;
import kmg.gr.gr003.marathondiaryexcel.diary.application.model.DiaryCheckIssueModel;
import kmg.gr.gr003.marathondiaryexcel.diary.application.model.DiaryCheckLoadModel;
import kmg.gr.gr003.marathondiaryexcel.diary.application.model.DiaryCheckResultModel;
import kmg.gr.gr003.marathondiaryexcel.diary.application.model.DiaryTypeErrorModel;
import kmg.gr.gr003.marathondiaryexcel.diary.presentation.dto.DiaryCheckResponse;
import kmg.gr.gr003.marathondiaryexcel.diary.presentation.model.DiaryPropertiesModel;

/**
 * {@link DiaryCheckServiceImpl} のテスト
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
public class DiaryCheckServiceImplTest {

    /**
     * 不備を作る。
     *
     * @since 0.3.0
     *
     * @param issueType
     *                  種類
     * @param row
     *                  行
     *
     * @return 不備
     */
    private static DiaryCheckIssueModel issue(final String issueType, final int row) {

        final DiaryCheckIssueModel result = DiaryCheckServiceImplTest.issue(issueType, row, "2026-01",
            "2026年/マラソン日記_2026年01月.xlsx");
        return result;

    }

    /**
     * 年月付きの不備を作る。
     *
     * @since 0.3.0
     *
     * @param issueType
     *                   種類
     * @param row
     *                   行
     * @param yearMonth
     *                   年月
     * @param path
     *                   相対パス
     *
     * @return 不備
     */
    private static DiaryCheckIssueModel issue(final String issueType, final int row, final String yearMonth,
        final String path) {

        final DiaryCheckIssueModel result
            = new DiaryCheckIssueModel(path, yearMonth, "1", row, "TicketStatus", "チケット状態", issueType, "理由", false);
        return result;

    }

    /**
     * 読み込んだファイルを作る。
     *
     * @since 0.3.0
     *
     * @param path
     *                  相対パス
     * @param yearMonth
     *                  年月
     *
     * @return ファイル
     */
    private static DiaryCheckFileModel file(final String path, final YearMonth yearMonth) {

        final DiaryCheckFileModel result
            = new DiaryCheckFileModel(path, yearMonth, 1L, List.of(), List.of(), true, 1, null, false);
        return result;

    }

    /**
     * デフォルトコンストラクタ
     *
     * @since 0.3.0
     */
    public DiaryCheckServiceImplTest() {

        // 処理なし
    }

    /**
     * check のテスト - 正常系
     *
     * @since 0.3.0
     */
    @Test
    public void testCheck_normal() {

        /* 期待値の定義 */
        final int expectedIssueCount = 1;

        /* 準備 */
        final DiaryPropertiesModel properties = Mockito.mock(DiaryPropertiesModel.class);
        final DiaryCheckLoadLogic  loadLogic  = Mockito.mock(DiaryCheckLoadLogic.class);
        final DiaryCheckLogic      checkLogic = Mockito.mock(DiaryCheckLogic.class);
        final Path                 rootDir    = Path.of("D:/path/to/diary");
        Mockito.when(properties.getRootDir()).thenReturn(rootDir);
        final DiaryCheckLoadModel load = new DiaryCheckLoadModel(List.of(), List.of(), true);
        Mockito.when(loadLogic.load(rootDir)).thenReturn(load);
        final DiaryCheckIssueModel issue = DiaryCheckServiceImplTest.issue("TicketStatusNotDone", 2);
        Mockito.when(checkLogic.check(load)).thenReturn(new DiaryCheckResultModel(2, List.of(issue),
            List.of(new DiaryTypeErrorModel("b.xlsx", "読めない"))));
        final DiaryCheckServiceImpl testTarget = new DiaryCheckServiceImpl(properties, loadLogic, checkLogic);

        /* テスト対象の実行 */
        final DiaryCheckResponse actual = testTarget.check(false, null, null, null, null, null, null);

        /* 検証の実施 */
        Assertions.assertEquals(0, actual.getFileCount());
        Assertions.assertEquals(2, actual.getRecordCount());
        Assertions.assertEquals(expectedIssueCount, actual.getIssueCount());
        Assertions.assertEquals(1, actual.getMatchedCount());
        Assertions.assertEquals(1, actual.getPage());
        Assertions.assertEquals(100, actual.getPageSize());
        Assertions.assertEquals(1, actual.getPageCount());
        Assertions.assertTrue(actual.isFromCache());
        Assertions.assertEquals("TicketStatusNotDone", actual.getIssues().get(0).getIssueType());
        Assertions.assertEquals("2026-01", actual.getIssues().get(0).getYearMonth());
        Assertions.assertEquals(1, actual.getYears().size());
        Assertions.assertEquals(2026, actual.getYears().get(0).getYear());
        Assertions.assertEquals(1, actual.getYearMonths().size());
        Assertions.assertEquals(1, actual.getIssueTypeCounts().size());
        Assertions.assertEquals(1, actual.getErrors().size());
        Assertions.assertEquals(1, actual.getIssueTypes().size());
        Assertions.assertEquals("TicketStatusNotDone", actual.getIssueTypes().get(0).getKey());
        Mockito.verify(loadLogic, Mockito.never()).clearCache();

    }

    /**
     * check のテスト - 正常系:再読込
     *
     * @since 0.3.0
     */
    @Test
    public void testCheck_normalRefresh() {

        /* 準備 */
        final DiaryPropertiesModel properties = Mockito.mock(DiaryPropertiesModel.class);
        final DiaryCheckLoadLogic  loadLogic  = Mockito.mock(DiaryCheckLoadLogic.class);
        final DiaryCheckLogic      checkLogic = Mockito.mock(DiaryCheckLogic.class);
        final Path                 rootDir    = Path.of("D:/path/to/diary");
        Mockito.when(properties.getRootDir()).thenReturn(rootDir);
        final DiaryCheckLoadModel load = new DiaryCheckLoadModel(List.of(), List.of(), false);
        Mockito.when(loadLogic.load(rootDir)).thenReturn(load);
        Mockito.when(checkLogic.check(load)).thenReturn(new DiaryCheckResultModel(0, List.of(), List.of()));
        final DiaryCheckServiceImpl testTarget = new DiaryCheckServiceImpl(properties, loadLogic, checkLogic);

        /* テスト対象の実行 */
        final DiaryCheckResponse actual
            = testTarget.check(true, null, "", "", "", Integer.valueOf(1), Integer.valueOf(10));

        /* 検証の実施 */
        Assertions.assertFalse(actual.isFromCache());
        Assertions.assertEquals(0, actual.getMatchedCount());
        Assertions.assertEquals(1, actual.getPageCount());
        Mockito.verify(loadLogic).clearCache();

    }

    /**
     * check のテスト - 正常系:ファイルがキャッシュなら判定をやり直さない
     *
     * @since 0.3.0
     */
    @Test
    public void testCheck_normalReuseCachedResult() {

        /* 準備 */
        final DiaryPropertiesModel properties = Mockito.mock(DiaryPropertiesModel.class);
        final DiaryCheckLoadLogic  loadLogic  = Mockito.mock(DiaryCheckLoadLogic.class);
        final DiaryCheckLogic      checkLogic = Mockito.mock(DiaryCheckLogic.class);
        final Path                 rootDir    = Path.of("D:/path/to/diary");
        Mockito.when(properties.getRootDir()).thenReturn(rootDir);
        final DiaryCheckLoadModel first  = new DiaryCheckLoadModel(List.of(), List.of(), false);
        final DiaryCheckLoadModel cached = new DiaryCheckLoadModel(List.of(), List.of(), true);
        Mockito.when(loadLogic.load(rootDir)).thenReturn(first, cached);
        Mockito.when(checkLogic.check(first)).thenReturn(new DiaryCheckResultModel(1,
            List.of(DiaryCheckServiceImplTest.issue("StartMissing", 2)), List.of()));
        final DiaryCheckServiceImpl testTarget = new DiaryCheckServiceImpl(properties, loadLogic, checkLogic);

        /* テスト対象の実行 */
        testTarget.check(false, null, null, null, null, null, null);
        final DiaryCheckResponse actual
            = testTarget.check(false, null, null, "StartMissing", null, Integer.valueOf(1), null);

        /* 検証の実施 */
        Assertions.assertTrue(actual.isFromCache());
        Assertions.assertEquals(1, actual.getMatchedCount());
        Mockito.verify(checkLogic, Mockito.times(1)).check(ArgumentMatchers.any());

    }

    /**
     * check のテスト - 準正常系:絞り込みとページ
     *
     * @since 0.3.0
     */
    @Test
    public void testCheck_semiFilterAndPage() {

        /* 準備 */
        final DiaryPropertiesModel properties = Mockito.mock(DiaryPropertiesModel.class);
        final DiaryCheckLoadLogic  loadLogic  = Mockito.mock(DiaryCheckLoadLogic.class);
        final DiaryCheckLogic      checkLogic = Mockito.mock(DiaryCheckLogic.class);
        final Path                 rootDir    = Path.of("D:/path/to/diary");
        Mockito.when(properties.getRootDir()).thenReturn(rootDir);
        final DiaryCheckLoadModel load = new DiaryCheckLoadModel(List.of(), List.of(), false);
        Mockito.when(loadLogic.load(rootDir)).thenReturn(load);
        Mockito.when(checkLogic.check(load)).thenReturn(new DiaryCheckResultModel(3,
            List.of(DiaryCheckServiceImplTest.issue("StartMissing", 2),
                DiaryCheckServiceImplTest.issue("TicketStatusNotDone", 3),
                DiaryCheckServiceImplTest.issue("StartMissing", 4),
                DiaryCheckServiceImplTest.issue("StartMissing", 0)),
            List.of()));
        final DiaryCheckServiceImpl testTarget = new DiaryCheckServiceImpl(properties, loadLogic, checkLogic);

        /* テスト対象の実行 */
        final DiaryCheckResponse actual
            = testTarget.check(false, null, null, "StartMissing", null, Integer.valueOf(9), Integer.valueOf(1));
        final DiaryCheckResponse smallPage = testTarget.check(false, null, null, "StartMissing", null,
            Integer.valueOf(0), Integer.valueOf(0));
        final DiaryCheckResponse capped
            = testTarget.check(false, null, null, "None", null, Integer.valueOf(1), Integer.valueOf(800));
        final DiaryCheckResponse missing = testTarget.check(false, null, null, "ContentMissing", null,
            Integer.valueOf(1), Integer.valueOf(10));

        /* 検証の実施 */
        Assertions.assertEquals(3, actual.getIssueCount());
        Assertions.assertEquals(3, actual.getMatchedCount());
        Assertions.assertEquals(1, actual.getFileCount());
        Assertions.assertEquals(2, actual.getRecordCount());
        Assertions.assertEquals(2, actual.getIssueTypes().size());
        Assertions.assertEquals(3, actual.getPage());
        Assertions.assertEquals(1, actual.getPageSize());
        Assertions.assertEquals(3, actual.getPageCount());
        Assertions.assertEquals(0, actual.getIssues().get(0).getRowNumber());
        Assertions.assertEquals(1, smallPage.getPage());
        Assertions.assertEquals(100, smallPage.getPageSize());
        Assertions.assertEquals(0, capped.getMatchedCount());
        Assertions.assertEquals(500, capped.getPageSize());
        Assertions.assertTrue(missing.getIssues().isEmpty());
        Assertions.assertEquals(1, missing.getPageCount());

    }

    /**
     * check のテスト - 準正常系:一覧を検索する
     *
     * @since 0.3.0
     */
    @Test
    public void testCheck_semiKeyword() {

        /* 準備 */
        final DiaryPropertiesModel properties = Mockito.mock(DiaryPropertiesModel.class);
        final DiaryCheckLoadLogic  loadLogic  = Mockito.mock(DiaryCheckLoadLogic.class);
        final DiaryCheckLogic      checkLogic = Mockito.mock(DiaryCheckLogic.class);
        final Path                 rootDir    = Path.of("D:/path/to/diary");
        Mockito.when(properties.getRootDir()).thenReturn(rootDir);
        final DiaryCheckLoadModel load = new DiaryCheckLoadModel(List.of(), List.of(), false);
        Mockito.when(loadLogic.load(rootDir)).thenReturn(load);
        Mockito.when(checkLogic.check(load)).thenReturn(new DiaryCheckResultModel(3, List.of(
            new DiaryCheckIssueModel("2026年/マラソン日記_2026年01月.xlsx", "2026-01", "1", 2, "Start", "開始",
                "StartMissing", "開始がありません", false),
            new DiaryCheckIssueModel("2026年/マラソン日記_2026年02月.xlsx", "2026-02", "作業B", 3, "TicketStatus",
                "チケット状態", "TicketStatusNotDone", "チケット状態が済みではない", false),
            new DiaryCheckIssueModel("other.xlsx", null, "", 0, "", "", "UnknownType", "不明", false)),
            List.of()));
        final DiaryCheckServiceImpl testTarget = new DiaryCheckServiceImpl(properties, loadLogic, checkLogic);

        /* テスト対象の実行 */
        final DiaryCheckResponse byReason
            = testTarget.check(false, null, null, null, "開始がありません", Integer.valueOf(1), null);
        final DiaryCheckResponse byPath
            = testTarget.check(false, null, null, null, "2026年02月", Integer.valueOf(1), null);
        final DiaryCheckResponse byMonth
            = testTarget.check(false, null, null, null, "2026-01", Integer.valueOf(1), null);
        final DiaryCheckResponse bySheet
            = testTarget.check(false, null, null, null, "作業B", Integer.valueOf(1), null);
        final DiaryCheckResponse byColumn
            = testTarget.check(false, null, null, null, "チケット状態", Integer.valueOf(1), null);
        final DiaryCheckResponse byTypeKey
            = testTarget.check(false, null, null, null, "StartMissing", Integer.valueOf(1), null);
        final DiaryCheckResponse byTypeName
            = testTarget.check(false, null, null, null, "開始が無い", Integer.valueOf(1), null);
        final DiaryCheckResponse none
            = testTarget.check(false, null, null, null, "該当なし", Integer.valueOf(1), null);
        final DiaryCheckResponse unknown
            = testTarget.check(false, null, null, null, "UnknownType", Integer.valueOf(1), null);

        /* 検証の実施 */
        Assertions.assertEquals(1, byReason.getMatchedCount());
        Assertions.assertEquals(3, byReason.getIssueCount());
        Assertions.assertEquals(1, byPath.getMatchedCount());
        Assertions.assertEquals(1, byMonth.getMatchedCount());
        Assertions.assertEquals(1, bySheet.getMatchedCount());
        Assertions.assertEquals(1, byColumn.getMatchedCount());
        Assertions.assertEquals(1, byTypeKey.getMatchedCount());
        Assertions.assertEquals(1, byTypeName.getMatchedCount());
        Assertions.assertEquals(0, none.getMatchedCount());
        Assertions.assertEquals(1, unknown.getMatchedCount());
        Assertions.assertEquals(1, byReason.getYears().size());

    }

    /**
     * check のテスト - 準正常系:年と年月で絞る
     *
     * @since 0.3.0
     */
    @Test
    public void testCheck_semiYearAndYearMonth() {

        /* 準備 */
        final DiaryPropertiesModel properties = Mockito.mock(DiaryPropertiesModel.class);
        final DiaryCheckLoadLogic  loadLogic  = Mockito.mock(DiaryCheckLoadLogic.class);
        final DiaryCheckLogic      checkLogic = Mockito.mock(DiaryCheckLogic.class);
        final Path                 rootDir    = Path.of("D:/path/to/diary");
        Mockito.when(properties.getRootDir()).thenReturn(rootDir);
        final DiaryCheckLoadModel load = new DiaryCheckLoadModel(List.of(
            DiaryCheckServiceImplTest.file("2026年/マラソン日記_2026年01月.xlsx", YearMonth.of(2026, 1)),
            DiaryCheckServiceImplTest.file("2026年/マラソン日記_2026年02月.xlsx", YearMonth.of(2026, 2)),
            DiaryCheckServiceImplTest.file("2025年/マラソン日記_2025年12月.xlsx", YearMonth.of(2025, 12)),
            DiaryCheckServiceImplTest.file("nomonth.xlsx", null)), List.of(), false);
        Mockito.when(loadLogic.load(rootDir)).thenReturn(load);
        Mockito.when(checkLogic.check(load)).thenReturn(new DiaryCheckResultModel(4, List.of(
            new DiaryCheckFileSummaryModel("2026年/マラソン日記_2026年01月.xlsx", "2026-01", 2),
            new DiaryCheckFileSummaryModel("2026年/マラソン日記_2026年02月.xlsx", "2026-02", 1),
            new DiaryCheckFileSummaryModel("2025年/マラソン日記_2025年12月.xlsx", "2025-12", 1),
            new DiaryCheckFileSummaryModel("nomonth.xlsx", "", 0)), List.of(
            DiaryCheckServiceImplTest.issue("StartMissing", 2, "2026-01", "2026年/マラソン日記_2026年01月.xlsx"),
            DiaryCheckServiceImplTest.issue("StartMissing", 3, "2026-02", "2026年/マラソン日記_2026年02月.xlsx"),
            DiaryCheckServiceImplTest.issue("TicketStatusNotDone", 4, "2025-12", "2025年/マラソン日記_2025年12月.xlsx"),
            DiaryCheckServiceImplTest.issue("StartMissing", 5, "", "other.xlsx"),
            DiaryCheckServiceImplTest.issue("StartMissing", 6, "20", "short.xlsx"),
            DiaryCheckServiceImplTest.issue("StartMissing", 7, "abcd-01", "bad.xlsx"),
            DiaryCheckServiceImplTest.issue("StartMissing", 8, null, "null.xlsx")),
            List.of(new DiaryTypeErrorModel("2026年/マラソン日記_2026年01月.xlsx", "リストにカテゴリ列がありません"),
                new DiaryTypeErrorModel("2025年/マラソン日記_2025年12月.xlsx", "リストにカテゴリ列がありません"),
                new DiaryTypeErrorModel("", "ルート"),
                new DiaryTypeErrorModel("マラソン日記_2026年13月.xlsx", "月が不正"),
                new DiaryTypeErrorModel("マラソン日記_2026年00月.xlsx", "月が 0"),
                new DiaryTypeErrorModel("2026年\\マラソン日記_2026年02月.xlsx", "区切りが違う"))));
        final DiaryCheckServiceImpl testTarget = new DiaryCheckServiceImpl(properties, loadLogic, checkLogic);

        /* テスト対象の実行 */
        final DiaryCheckResponse all
            = testTarget.check(false, null, null, null, null, Integer.valueOf(1), null);
        final DiaryCheckResponse byYear
            = testTarget.check(false, Integer.valueOf(2026), null, null, null, Integer.valueOf(1), null);
        final DiaryCheckResponse byMonth
            = testTarget.check(false, Integer.valueOf(2025), "2026-02", "StartMissing", null, Integer.valueOf(1),
                null);
        final DiaryCheckResponse monthOnly
            = testTarget.check(false, null, "2026-01", null, null, Integer.valueOf(1), null);
        final DiaryCheckResponse badMonth
            = testTarget.check(false, Integer.valueOf(2026), "bad", null, null, Integer.valueOf(1), null);
        final DiaryCheckResponse badMonthNumber
            = testTarget.check(false, Integer.valueOf(2026), "2026-13", null, null, Integer.valueOf(1), null);
        final DiaryCheckResponse zeroMonth
            = testTarget.check(false, Integer.valueOf(2026), "2026-00", null, null, Integer.valueOf(1), null);

        /* 検証の実施 */
        Assertions.assertEquals(7, all.getMatchedCount());
        Assertions.assertEquals(7, all.getIssueCount());
        Assertions.assertEquals(4, all.getFileCount());
        Assertions.assertEquals(4, all.getRecordCount());
        Assertions.assertEquals(6, all.getErrors().size());
        Assertions.assertEquals(2, all.getYears().size());
        Assertions.assertEquals(3, all.getYearMonths().size());
        Assertions.assertEquals(2, byYear.getMatchedCount());
        Assertions.assertEquals(2, byYear.getIssueCount());
        Assertions.assertEquals(2, byYear.getFileCount());
        Assertions.assertEquals(3, byYear.getRecordCount());
        Assertions.assertEquals(2, byYear.getYearMonths().size());
        Assertions.assertEquals(2, byYear.getErrors().size());
        Assertions.assertEquals(2, byYear.getYears().size());
        Assertions.assertEquals(2, all.getIssueTypes().size());
        Assertions.assertEquals(1, byYear.getIssueTypes().size());
        Assertions.assertEquals("StartMissing", byYear.getIssueTypes().get(0).getKey());
        Assertions.assertEquals(1, monthOnly.getIssueTypes().size());
        Assertions.assertEquals("StartMissing", monthOnly.getIssueTypes().get(0).getKey());
        Assertions.assertEquals(1, byMonth.getIssueTypes().size());
        Assertions.assertEquals("StartMissing", byMonth.getIssueTypes().get(0).getKey());
        Assertions.assertEquals(1, byMonth.getMatchedCount());
        Assertions.assertEquals(1, byMonth.getIssueCount());
        Assertions.assertEquals(1, byMonth.getFileCount());
        Assertions.assertEquals(1, byMonth.getRecordCount());
        Assertions.assertEquals("2026-02", byMonth.getIssues().get(0).getYearMonth());
        Assertions.assertEquals(2, byMonth.getYearMonths().size());
        Assertions.assertEquals(1, byMonth.getErrors().size());
        Assertions.assertEquals(1, monthOnly.getMatchedCount());
        Assertions.assertEquals(1, monthOnly.getIssueCount());
        Assertions.assertEquals(1, monthOnly.getFileCount());
        Assertions.assertEquals(2, monthOnly.getRecordCount());
        Assertions.assertEquals(1, monthOnly.getErrors().size());
        Assertions.assertEquals(2, monthOnly.getYearMonths().size());
        Assertions.assertEquals(2, badMonth.getMatchedCount());
        Assertions.assertEquals(2, badMonth.getFileCount());
        Assertions.assertEquals(2, badMonthNumber.getMatchedCount());
        Assertions.assertEquals(2, zeroMonth.getMatchedCount());

    }

    /**
     * check のテスト - 準正常系:ルート未設定
     *
     * @since 0.3.0
     */
    @Test
    public void testCheck_semiRootMissing() {

        /* 準備 */
        final DiaryPropertiesModel properties = Mockito.mock(DiaryPropertiesModel.class);
        final DiaryCheckLoadLogic  loadLogic  = Mockito.mock(DiaryCheckLoadLogic.class);
        final DiaryCheckLogic      checkLogic = Mockito.mock(DiaryCheckLogic.class);
        Mockito.when(properties.getRootDir()).thenReturn(null);
        final DiaryCheckServiceImpl testTarget = new DiaryCheckServiceImpl(properties, loadLogic, checkLogic);

        /* テスト対象の実行 */
        final DiaryCheckResponse actual = testTarget.check(false, null, null, null, null, null, null);

        /* 検証の実施 */
        Assertions.assertEquals(1, actual.getErrors().size());
        Assertions.assertEquals("MARATHON_DIARY_ROOT_DIR が未設定です", actual.getErrors().get(0).getMessage());
        Assertions.assertTrue(actual.getIssueTypes().isEmpty());
        Mockito.verify(loadLogic, Mockito.never()).load(ArgumentMatchers.any());

    }

}
