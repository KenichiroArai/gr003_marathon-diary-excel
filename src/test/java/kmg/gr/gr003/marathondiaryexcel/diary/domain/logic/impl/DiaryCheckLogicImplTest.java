package kmg.gr.gr003.marathondiaryexcel.diary.domain.logic.impl;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import kmg.gr.gr003.marathondiaryexcel.diary.application.model.DiaryCheckFileModel;
import kmg.gr.gr003.marathondiaryexcel.diary.application.model.DiaryCheckIssueModel;
import kmg.gr.gr003.marathondiaryexcel.diary.application.model.DiaryCheckLoadModel;
import kmg.gr.gr003.marathondiaryexcel.diary.application.model.DiaryCheckResultModel;
import kmg.gr.gr003.marathondiaryexcel.diary.application.model.DiaryRecordModel;
import kmg.gr.gr003.marathondiaryexcel.diary.application.model.DiaryTypeErrorModel;

/**
 * {@link DiaryCheckLogicImpl} のテスト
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
public class DiaryCheckLogicImplTest {

    /**
     * ファイルを作る。
     *
     * @since 0.3.0
     *
     * @param path
     *                         相対パス
     * @param yearMonth
     *                         年月
     * @param records
     *                         行
     * @param categories
     *                         カテゴリ
     * @param categoryPresent
     *                         カテゴリ列があるか
     * @param maxDay
     *                         最大日
     * @param error
     *                         エラー
     *
     * @return ファイル
     */
    private static DiaryCheckFileModel file(final String path, final YearMonth yearMonth,
        final List<DiaryRecordModel> records, final List<String> categories, final boolean categoryPresent,
        final int maxDay, final String error) {

        final DiaryCheckFileModel result = new DiaryCheckFileModel(path, yearMonth, 1L, records, categories,
            categoryPresent, maxDay, error, false);
        return result;

    }

    /**
     * 不備の種類のキー一覧を返す。
     *
     * @since 0.3.0
     *
     * @param result
     *               判定結果
     *
     * @return キー
     */
    private static List<String> issueTypes(final DiaryCheckResultModel result) {

        final List<String> types = new ArrayList<>();

        for (final DiaryCheckIssueModel issue : result.getIssues()) {

            types.add(issue.getIssueType());

        }

        return types;

    }

    /**
     * 正常な行を作る。
     *
     * @since 0.3.0
     *
     * @param date
     *                   日付
     * @param path
     *                   相対パス
     * @param sheet
     *                   シート名
     * @param row
     *                   行番号
     * @param number
     *                   番号
     * @param start
     *                   開始
     * @param end
     *                   終了
     * @param duration
     *                   時間
     * @param category
     *                   カテゴリ
     * @param sequence
     *                   連番
     *
     * @return 行
     */
    private static DiaryRecordModel record(final LocalDate date, final String path, final String sheet, final int row,
        final Long number, final Long start, final Long end, final Long duration, final String category,
        final Long sequence) {

        final DiaryRecordModel result = new DiaryRecordModel(date, path, sheet, row, number, start, end, duration,
            "#0001", category, sequence, "作業X　テスト内容", "済み");
        return result;

    }

    /**
     * デフォルトコンストラクタ
     *
     * @since 0.3.0
     */
    public DiaryCheckLogicImplTest() {

        // 処理なし
    }

    /**
     * check のテスト - 正常系:不備なしの作業中行
     *
     * @since 0.3.0
     */
    @Test
    public void testCheck_normalInProgressOk() {

        /* 準備 */
        final DiaryRecordModel done = DiaryCheckLogicImplTest.record(LocalDate.of(2026, 1, 1), "2026年/a.xlsx", "1", 2, 1L,
            540L, 600L, 60L, "カテゴリA", 1L);
        final DiaryRecordModel last = new DiaryRecordModel(LocalDate.of(2026, 1, 1), "2026年/a.xlsx", "1", 3, 2L, 600L,
            null, 0L, null, "カテゴリA", 2L, null, "済み");
        final DiaryCheckFileModel file = DiaryCheckLogicImplTest.file("2026年/a.xlsx", YearMonth.of(2026, 1),
            List.of(done, last), List.of("カテゴリA"), true, 31, null);
        final DiaryCheckLogicImpl testTarget = new DiaryCheckLogicImpl();

        /* テスト対象の実行 */
        final DiaryCheckResultModel actual = testTarget.check(new DiaryCheckLoadModel(List.of(file), List.of(), false));

        /* 検証の実施 */
        Assertions.assertEquals(2, actual.getRecordCount());
        Assertions.assertEquals(1, actual.getFiles().size());
        Assertions.assertEquals(2, actual.getFiles().get(0).getRecordCount());
        Assertions.assertEquals("2026-01", actual.getFiles().get(0).getYearMonth());
        Assertions.assertTrue(actual.getIssues().isEmpty());
        Assertions.assertTrue(actual.getErrors().isEmpty());

    }

    /**
     * check のテスト - 正常系:24:00 と 0 分
     *
     * @since 0.3.0
     */
    @Test
    public void testCheck_normalMidnightEnd() {

        /* 準備 */
        final DiaryRecordModel overnight = DiaryCheckLogicImplTest.record(LocalDate.of(2026, 1, 1), "2026年/a.xlsx", "1",
            2, 1L, 1380L, 0L, 60L, "カテゴリA", 1L);
        final DiaryRecordModel zero = DiaryCheckLogicImplTest.record(LocalDate.of(2026, 1, 2), "2026年/a.xlsx", "2", 2, 2L,
            0L, 0L, 0L, "カテゴリA", 1L);
        final DiaryCheckFileModel file = DiaryCheckLogicImplTest.file("2026年/a.xlsx", YearMonth.of(2026, 1),
            List.of(overnight, zero), List.of("カテゴリA"), true, 31, null);
        final DiaryCheckLogicImpl testTarget = new DiaryCheckLogicImpl();

        /* テスト対象の実行 */
        final DiaryCheckResultModel actual = testTarget.check(new DiaryCheckLoadModel(List.of(file), List.of(), false));

        /* 検証の実施 */
        Assertions.assertTrue(actual.getIssues().isEmpty(), "24:00 と 0 分は不備にしない");

    }

    /**
     * check のテスト - 正常系:最新の最終シートで開始が無い行は対象外
     *
     * @since 0.3.0
     */
    @Test
    public void testCheck_normalLatestLastSheetSkipsNoStart() {

        /* 準備 */
        final DiaryRecordModel started = DiaryCheckLogicImplTest.record(LocalDate.of(2027, 1, 2), "2027年/b.xlsx", "2", 2,
            1L, 540L, null, null, null, 1L);
        final DiaryRecordModel unused = new DiaryRecordModel(LocalDate.of(2027, 1, 2), "2027年/b.xlsx", "2", 3, 2L, null,
            null, null, null, null, 2L, null, null);
        final DiaryCheckFileModel file = DiaryCheckLogicImplTest.file("2027年/b.xlsx", YearMonth.of(2027, 1),
            List.of(started, unused), List.of("カテゴリA"), true, 2, null);
        final DiaryCheckLogicImpl testTarget = new DiaryCheckLogicImpl();

        /* テスト対象の実行 */
        final DiaryCheckResultModel actual = testTarget.check(new DiaryCheckLoadModel(List.of(file), List.of(), false));

        /* 検証の実施 */
        Assertions.assertEquals(1, actual.getRecordCount());
        Assertions.assertFalse(DiaryCheckLogicImplTest.issueTypes(actual).contains("StartMissing"));

    }

    /**
     * check のテスト - 準正常系:各列の不備
     *
     * @since 0.3.0
     */
    @Test
    public void testCheck_semiEachIssue() {

        /* 準備 */
        final DiaryRecordModel first = new DiaryRecordModel(LocalDate.of(2026, 1, 1), "2026年/a.xlsx", "1", 2, 2L, null,
            500L, 10L, null, "カテゴリZ", 3L, null, "作業中");
        final DiaryRecordModel second = new DiaryRecordModel(LocalDate.of(2026, 1, 1), "2026年/a.xlsx", "1", 3, 2L, 400L,
            300L, 10L, "#0001", "カテゴリA", 1L, "作業X　テスト内容", "済み");
        final DiaryCheckFileModel file = DiaryCheckLogicImplTest.file("2026年/a.xlsx", YearMonth.of(2026, 1),
            List.of(first, second), List.of("カテゴリA"), true, 31, null);
        final DiaryCheckLogicImpl testTarget = new DiaryCheckLogicImpl();

        /* テスト対象の実行 */
        final DiaryCheckResultModel actual = testTarget.check(new DiaryCheckLoadModel(List.of(file), List.of(), false));
        final List<String>          types  = DiaryCheckLogicImplTest.issueTypes(actual);

        /* 検証の実施 */
        Assertions.assertTrue(types.contains("NumberNotFromOne"));
        Assertions.assertTrue(types.contains("StartMissing"));
        Assertions.assertEquals("2026-01", actual.getIssues().get(0).getYearMonth());
        Assertions.assertTrue(types.contains("TicketNumberMissing"));
        Assertions.assertTrue(types.contains("CategoryNotInList"));
        Assertions.assertTrue(types.contains("SequenceMismatch"));
        Assertions.assertTrue(types.contains("ContentMissing"));
        Assertions.assertTrue(types.contains("TicketStatusNotDone"));
        Assertions.assertTrue(types.contains("StartAfterEnd") || types.contains("EndBeforeStart"));
        Assertions.assertTrue(types.contains("StartBeforePrevious"));
        Assertions.assertTrue(types.contains("NumberNotSequential"));
        Assertions.assertTrue(types.contains("DurationMismatch"));

    }

    /**
     * check のテスト - 準正常系:必須欠落とカテゴリ列なし
     *
     * @since 0.3.0
     */
    @Test
    public void testCheck_semiMissingAndNoCategoryColumn() {

        /* 準備 */
        final DiaryRecordModel first = new DiaryRecordModel(LocalDate.of(2026, 1, 1), "2026年/a.xlsx", "1", 2, null, 540L,
            null, 5L, null, null, null, null, null);
        final DiaryRecordModel last = new DiaryRecordModel(LocalDate.of(2026, 1, 2), "2026年/a.xlsx", "2", 2, 3L, 540L,
            null, 8L, null, "カテゴリA", null, null, "済み");
        final DiaryCheckFileModel file = DiaryCheckLogicImplTest.file("2026年/a.xlsx", YearMonth.of(2026, 1),
            List.of(first, last), List.of(), false, 31, null);
        final DiaryCheckFileModel failed = DiaryCheckLogicImplTest.file("2026年/c.xlsx", YearMonth.of(2026, 2), List.of(),
            List.of(), false, 0, "読めない");
        final DiaryCheckLogicImpl testTarget = new DiaryCheckLogicImpl();

        /* テスト対象の実行 */
        final DiaryCheckResultModel actual = testTarget.check(new DiaryCheckLoadModel(List.of(file, failed),
            List.of(new DiaryTypeErrorModel("2026年/c.xlsx", "読めない")), false));
        final List<String> types = DiaryCheckLogicImplTest.issueTypes(actual);

        /* 検証の実施 */
        Assertions.assertTrue(types.contains("NumberMissing"));
        Assertions.assertTrue(types.contains("EndMissing"));
        Assertions.assertTrue(types.contains("CategoryMissing"));
        Assertions.assertTrue(types.contains("SequenceMissing"));
        Assertions.assertEquals(2, actual.getErrors().size());
        Assertions.assertEquals(2, actual.getRecordCount());

    }

    /**
     * interpretEnd のテスト - 正常系と準正常系
     *
     * @since 0.3.0
     */
    @Test
    public void testInterpretEnd_normalAndSemi() {

        /* 検証の実施 */
        Assertions.assertNull(DiaryCheckLogicImpl.interpretEnd(540L, null));
        Assertions.assertEquals(Long.valueOf(1440L), DiaryCheckLogicImpl.interpretEnd(540L, 1440L));
        Assertions.assertEquals(Long.valueOf(600L), DiaryCheckLogicImpl.interpretEnd(540L, 600L));
        Assertions.assertEquals(Long.valueOf(1440L), DiaryCheckLogicImpl.interpretEnd(540L, 0L));
        Assertions.assertEquals(Long.valueOf(0L), DiaryCheckLogicImpl.interpretEnd(0L, 0L));
        Assertions.assertEquals(Long.valueOf(0L), DiaryCheckLogicImpl.interpretEnd(null, 0L));

    }

    /**
     * check のテスト - 正常系:ひとつ前の終了が空なら開始以降
     *
     * @since 0.3.0
     */
    @Test
    public void testCheck_normalPreviousWithoutEnd() {

        /* 準備 */
        final DiaryRecordModel first = new DiaryRecordModel(LocalDate.of(2026, 1, 1), "2026年/a.xlsx", "1", 2, 1L, 540L,
            null, 0L, "#0001", "カテゴリA", 1L, "作業X　テスト内容", "済み");
        final DiaryRecordModel last = DiaryCheckLogicImplTest.record(LocalDate.of(2026, 1, 1), "2026年/a.xlsx", "1", 3, 2L,
            600L, null, null, "カテゴリA", 2L);
        final DiaryCheckFileModel file = DiaryCheckLogicImplTest.file("2026年/a.xlsx", YearMonth.of(2026, 1),
            List.of(first, last), List.of("カテゴリA"), true, 31, null);
        final DiaryCheckLogicImpl testTarget = new DiaryCheckLogicImpl();

        /* テスト対象の実行 */
        final DiaryCheckResultModel actual = testTarget.check(new DiaryCheckLoadModel(List.of(file), List.of(), false));

        /* 検証の実施 */
        Assertions.assertTrue(DiaryCheckLogicImplTest.issueTypes(actual).contains("EndMissing"));
        Assertions.assertFalse(DiaryCheckLogicImplTest.issueTypes(actual).contains("StartBeforePrevious"));

    }

    /**
     * check のテスト - 準正常系:最新以外のシートで開始が無い行はデータにする
     *
     * @since 0.3.0
     */
    @Test
    public void testCheck_semiOlderSheetWithoutStart() {

        /* 準備 */
        final DiaryRecordModel older = new DiaryRecordModel(LocalDate.of(2026, 1, 1), "2026年/a.xlsx", "1", 2, 1L, null,
            600L, 60L, "#0001", "カテゴリA", 1L, "作業X　テスト内容", "済み");
        final DiaryRecordModel latest = DiaryCheckLogicImplTest.record(LocalDate.of(2027, 1, 3), "2027年/b.xlsx", "3", 2,
            2L, 540L, null, null, "カテゴリA", 1L);
        final DiaryCheckFileModel oldFile = DiaryCheckLogicImplTest.file("2026年/a.xlsx", YearMonth.of(2026, 1),
            List.of(older), List.of("カテゴリA"), true, 1, null);
        final DiaryCheckFileModel newFile = DiaryCheckLogicImplTest.file("2027年/b.xlsx", YearMonth.of(2027, 1),
            List.of(latest), List.of("カテゴリA"), true, 3, null);
        final DiaryCheckLogicImpl testTarget = new DiaryCheckLogicImpl();

        /* テスト対象の実行 */
        final DiaryCheckResultModel actual
            = testTarget.check(new DiaryCheckLoadModel(List.of(oldFile, newFile), List.of(), false));

        /* 検証の実施 */
        Assertions.assertEquals(2, actual.getRecordCount());
        Assertions.assertTrue(DiaryCheckLogicImplTest.issueTypes(actual).contains("StartMissing"));

    }

    /**
     * check のテスト - 準正常系:同じ空カテゴリの連番と開始の境界が無い行
     *
     * @since 0.3.0
     */
    @Test
    public void testCheck_semiBlankCategoryAndMissingPreviousStart() {

        /* 準備 */
        final DiaryRecordModel first = new DiaryRecordModel(LocalDate.of(2026, 1, 1), "2026年/a.xlsx", "1", 2, 1L, null,
            null, null, "#0001", null, 1L, "作業X　テスト内容", "済み");
        final DiaryRecordModel last = new DiaryRecordModel(LocalDate.of(2026, 1, 1), "2026年/a.xlsx", "1", 3, 2L, 540L,
            600L, 60L, "#0001", "  ", 2L, "作業X　テスト内容", "済み");
        final DiaryCheckFileModel file = DiaryCheckLogicImplTest.file("2026年/a.xlsx", YearMonth.of(2026, 1),
            List.of(first, last), List.of("カテゴリA"), true, 31, null);
        final DiaryCheckLogicImpl testTarget = new DiaryCheckLogicImpl();

        /* テスト対象の実行 */
        final DiaryCheckResultModel actual = testTarget.check(new DiaryCheckLoadModel(List.of(file), List.of(), false));

        /* 検証の実施 */
        Assertions.assertEquals(2, actual.getRecordCount());
        Assertions.assertTrue(DiaryCheckLogicImplTest.issueTypes(actual).contains("StartMissing"));
        Assertions.assertTrue(DiaryCheckLogicImplTest.issueTypes(actual).contains("CategoryMissing"));

    }

    /**
     * check のテスト - 準正常系:時間が空、対応ファイルが無い、年月が無い
     *
     * @since 0.3.0
     */
    @Test
    public void testCheck_semiNullDurationUnknownFileAndMissingYearMonth() {

        /* 準備 */
        final DiaryRecordModel unknownPath = DiaryCheckLogicImplTest.record(LocalDate.of(2026, 2, 1), "2026年/missing.xlsx",
            "1", 2, 1L, 540L, 600L, null, "カテゴリA", 1L);
        final DiaryRecordModel dated = DiaryCheckLogicImplTest.record(LocalDate.of(2027, 1, 2), "2027年/b.xlsx", "2", 2, 2L,
            540L, 600L, 60L, "カテゴリA", 1L);
        final DiaryRecordModel noStart = new DiaryRecordModel(LocalDate.of(2026, 1, 1), "2026年/nomonth.xlsx", "1", 2, 3L,
            null, 600L, 60L, "#0001", "カテゴリA", 1L, "作業X　テスト内容", "済み");
        final DiaryCheckFileModel later = DiaryCheckLogicImplTest.file("2027年/b.xlsx", YearMonth.of(2027, 1),
            List.of(dated), List.of("カテゴリA"), true, 2, null);
        final DiaryCheckFileModel earlier = DiaryCheckLogicImplTest.file("2026年/a.xlsx", YearMonth.of(2026, 1), List.of(),
            List.of("カテゴリA"), true, 1, null);
        final DiaryCheckFileModel noMonth = new DiaryCheckFileModel("2026年/nomonth.xlsx", null, 1L, List.of(noStart),
            List.of("カテゴリA"), true, 1, null, false);
        final DiaryCheckFileModel orphan = new DiaryCheckFileModel("2026年/other.xlsx", YearMonth.of(2026, 2), 1L,
            List.of(unknownPath), List.of("カテゴリA"), true, 1, null, false);
        final DiaryCheckLogicImpl testTarget = new DiaryCheckLogicImpl();

        /* テスト対象の実行 */
        final DiaryCheckResultModel actual
            = testTarget.check(new DiaryCheckLoadModel(List.of(later, earlier, noMonth, orphan), List.of(), false));
        final List<String> types = DiaryCheckLogicImplTest.issueTypes(actual);

        /* 検証の実施 */
        Assertions.assertEquals(3, actual.getRecordCount());
        Assertions.assertEquals(4, actual.getFiles().size());
        Assertions.assertEquals(0, actual.getFiles().get(1).getRecordCount());
        Assertions.assertTrue(types.contains("DurationMismatch"));
        Assertions.assertTrue(types.contains("StartMissing"));
        Assertions.assertEquals("", actual.getIssues().get(0).getYearMonth());

    }

    /**
     * check のテスト - 準正常系:年月が無いファイルだけのとき
     *
     * @since 0.3.0
     */
    @Test
    public void testCheck_semiAllYearMonthsMissing() {

        /* 準備 */
        final DiaryRecordModel started = DiaryCheckLogicImplTest.record(LocalDate.of(2026, 1, 1), "2026年/a.xlsx", "1", 2,
            1L, 540L, 600L, 60L, "カテゴリA", 1L);
        final DiaryCheckFileModel file = new DiaryCheckFileModel("2026年/a.xlsx", null, 1L, List.of(started),
            List.of("カテゴリA"), true, 1, null, false);
        final DiaryCheckLogicImpl testTarget = new DiaryCheckLogicImpl();

        /* テスト対象の実行 */
        final DiaryCheckResultModel actual = testTarget.check(new DiaryCheckLoadModel(List.of(file), List.of(), false));

        /* 検証の実施 */
        Assertions.assertEquals(1, actual.getRecordCount());
        Assertions.assertTrue(actual.getIssues().isEmpty());

    }

    /**
     * check のテスト - 準正常系:ファイルの年月が無いときはパスから取る
     *
     * @since 0.3.0
     */
    @Test
    public void testCheck_semiYearMonthFromPath() {

        /* 準備 */
        final DiaryRecordModel noFolder = new DiaryRecordModel(LocalDate.of(2026, 1, 1), "マラソン日記_2026年01月.xlsx", "1",
            2, 1L, null, 600L, 60L, "#0001", "カテゴリA", 1L, "作業X　テスト内容", "済み");
        final DiaryRecordModel badMonth = new DiaryRecordModel(LocalDate.of(2026, 1, 2), "2026年\\マラソン日記_2026年13月.xlsx",
            "2", 2, 1L, null, 600L, 60L, "#0001", "カテゴリA", 1L, "作業X　テスト内容", "済み");
        final DiaryRecordModel blankPath = new DiaryRecordModel(LocalDate.of(2026, 1, 3), "", "3", 2, 1L, null, 600L, 60L,
            "#0001", "カテゴリA", 1L, "作業X　テスト内容", "済み");
        final DiaryCheckFileModel fileNoFolder = new DiaryCheckFileModel("マラソン日記_2026年01月.xlsx", null, 1L,
            List.of(noFolder), List.of("カテゴリA"), true, 1, null, false);
        final DiaryCheckFileModel fileBad = new DiaryCheckFileModel("2026年\\マラソン日記_2026年13月.xlsx", null, 1L,
            List.of(badMonth), List.of("カテゴリA"), true, 2, null, false);
        final DiaryCheckFileModel fileBlank = new DiaryCheckFileModel("", null, 1L, List.of(blankPath),
            List.of("カテゴリA"), true, 3, null, false);
        final DiaryCheckLogicImpl testTarget = new DiaryCheckLogicImpl();

        /* テスト対象の実行 */
        final DiaryCheckResultModel actual = testTarget
            .check(new DiaryCheckLoadModel(List.of(fileNoFolder, fileBad, fileBlank), List.of(), false));

        /* 検証の実施 */
        Assertions.assertEquals("2026-01", actual.getIssues().get(0).getYearMonth());
        Assertions.assertEquals("", actual.getIssues().get(1).getYearMonth());
        Assertions.assertEquals("", actual.getIssues().get(2).getYearMonth());

    }

}

