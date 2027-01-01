package kmg.gr.gr003.marathondiaryexcel.diary.presentation.dto;

import java.util.List;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * 日記チェックの DTO のテスト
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
public class DiaryCheckDtosTest {

    /**
     * デフォルトコンストラクタ
     *
     * @since 0.3.0
     */
    public DiaryCheckDtosTest() {

        // 処理なし
    }

    /**
     * DTO のテスト - 正常系
     *
     * @since 0.3.0
     */
    @Test
    public void testGetters_normal() {

        /* 準備 */
        final DiaryCheckIssueTypeDto type  = new DiaryCheckIssueTypeDto("StartMissing", "開始が無い");
        final DiaryCheckIssueDto     issue = new DiaryCheckIssueDto("2026年/a.xlsx", "2026-01", "1", 2, "Start", "開始",
            "StartMissing", "開始が無い", false);
        final DiaryCheckYearCountDto yearCount = new DiaryCheckYearCountDto(2026, 1);
        final DiaryCheckYearMonthCountDto yearMonthCount = new DiaryCheckYearMonthCountDto("2026-01", 2026, 1);
        final DiaryCheckIssueTypeCountDto typeCount
            = new DiaryCheckIssueTypeCountDto("StartMissing", "開始が無い", 1);
        final DiaryCheckResponse     response
            = new DiaryCheckResponse(1, 2, 1, 1, 1, 100, 1, true, List.of(type), List.of(yearCount),
                List.of(yearMonthCount), List.of(typeCount), List.of(issue), List.of());

        /* 検証の実施 */
        Assertions.assertEquals("StartMissing", type.getKey());
        Assertions.assertEquals("開始が無い", type.getDisplayName());
        Assertions.assertEquals("2026年/a.xlsx", issue.getRelativePath());
        Assertions.assertEquals("2026-01", issue.getYearMonth());
        Assertions.assertEquals("1", issue.getSheetName());
        Assertions.assertEquals(2, issue.getRowNumber());
        Assertions.assertEquals("Start", issue.getColumnKey());
        Assertions.assertEquals("開始", issue.getColumnLabel());
        Assertions.assertEquals("StartMissing", issue.getIssueType());
        Assertions.assertEquals("開始が無い", issue.getReason());
        Assertions.assertFalse(issue.isInProgress());
        Assertions.assertEquals(1, response.getFileCount());
        Assertions.assertEquals(2, response.getRecordCount());
        Assertions.assertEquals(1, response.getIssueCount());
        Assertions.assertEquals(1, response.getMatchedCount());
        Assertions.assertEquals(1, response.getPage());
        Assertions.assertEquals(100, response.getPageSize());
        Assertions.assertEquals(1, response.getPageCount());
        Assertions.assertTrue(response.isFromCache());
        Assertions.assertEquals(1, response.getIssueTypes().size());
        Assertions.assertEquals(2026, yearCount.getYear());
        Assertions.assertEquals(1, yearCount.getCount());
        Assertions.assertEquals("2026-01", yearMonthCount.getYearMonth());
        Assertions.assertEquals(2026, yearMonthCount.getYear());
        Assertions.assertEquals(1, yearMonthCount.getCount());
        Assertions.assertEquals("StartMissing", typeCount.getKey());
        Assertions.assertEquals("開始が無い", typeCount.getDisplayName());
        Assertions.assertEquals(1, typeCount.getCount());
        Assertions.assertEquals(1, response.getYears().size());
        Assertions.assertEquals(1, response.getYearMonths().size());
        Assertions.assertEquals(1, response.getIssueTypeCounts().size());
        Assertions.assertEquals(1, response.getIssues().size());
        Assertions.assertTrue(response.getErrors().isEmpty());

    }

}
