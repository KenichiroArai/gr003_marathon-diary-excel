package kmg.gr.gr003.marathondiaryexcel.diary.application.service.impl;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;
import org.mockito.Mockito;

import kmg.gr.gr003.marathondiaryexcel.diary.application.logic.DiaryRecordFilterLogic;
import kmg.gr.gr003.marathondiaryexcel.diary.application.logic.DiaryRecordFormatLogic;
import kmg.gr.gr003.marathondiaryexcel.diary.application.logic.DiaryRecordQueryLogic;
import kmg.gr.gr003.marathondiaryexcel.diary.application.logic.DiaryRecordRequestLogic;
import kmg.gr.gr003.marathondiaryexcel.diary.application.model.DiaryRecordChoiceListModel;
import kmg.gr.gr003.marathondiaryexcel.diary.application.model.DiaryRecordModel;
import kmg.gr.gr003.marathondiaryexcel.diary.application.model.DiaryRecordQueryModel;
import kmg.gr.gr003.marathondiaryexcel.diary.application.model.DiaryRecordRangeModel;
import kmg.gr.gr003.marathondiaryexcel.diary.application.model.DiaryTypeErrorModel;
import kmg.gr.gr003.marathondiaryexcel.diary.application.types.DiaryRecordColumnTypes;
import kmg.gr.gr003.marathondiaryexcel.diary.presentation.dto.DiaryRecordColumnDto;
import kmg.gr.gr003.marathondiaryexcel.diary.presentation.dto.DiaryRecordMetaResponse;
import kmg.gr.gr003.marathondiaryexcel.diary.presentation.dto.DiaryRecordOptionDto;
import kmg.gr.gr003.marathondiaryexcel.diary.presentation.dto.DiaryRecordSearchRequest;
import kmg.gr.gr003.marathondiaryexcel.diary.presentation.dto.DiaryRecordSearchResponse;
import kmg.gr.gr003.marathondiaryexcel.diary.presentation.model.DiaryRecordPropertiesModel;

/**
 * {@link DiaryRecordServiceImpl} のテスト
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
public class DiaryRecordServiceImplTest {

    /**
     * 列を探す。
     *
     * @since 0.2.0
     *
     * @param columns
     *                列の一覧
     * @param key
     *                キー
     *
     * @return 列
     */
    private static DiaryRecordColumnDto findColumn(final List<DiaryRecordColumnDto> columns, final String key) {

        final DiaryRecordColumnDto result
            = columns.stream().filter(column -> key.equals(column.getKey())).findFirst().orElseThrow();
        return result;

    }

    /**
     * 行を作る。
     *
     * @since 0.2.0
     *
     * @param day
     *                 日
     * @param duration
     *                 時間（分）
     *
     * @return 行
     */
    private static DiaryRecordModel record(final int day, final Long duration) {

        final DiaryRecordModel result = new DiaryRecordModel(LocalDate.of(2026, 1, day), "a.xlsx", String.valueOf(day),
            day + 1, (long) day, 540L, null, duration, "#0001", "カテゴリA", null, "作業X　テスト内容", null);
        return result;

    }

    /**
     * デフォルトコンストラクタ
     *
     * @since 0.2.0
     */
    public DiaryRecordServiceImplTest() {

        // 処理なし
    }

    /**
     * getMeta のテスト - 正常系:選択肢の出どころ（リスト・データ・なし）
     *
     * @since 0.2.0
     */
    @Test
    public void testGetMeta_normal() {

        /* 準備 */
        final DiaryRecordQueryLogic  queryLogic  = Mockito.mock(DiaryRecordQueryLogic.class);
        final DiaryRecordFilterLogic filterLogic = Mockito.mock(DiaryRecordFilterLogic.class);
        final List<DiaryRecordModel> loaded      = List.of(DiaryRecordServiceImplTest.record(1, 30L));
        Mockito.when(queryLogic.query(ArgumentMatchers.any()))
            .thenReturn(new DiaryRecordQueryModel(List.of(YearMonth.of(2025, 12), YearMonth.of(2026, 1)),
                new DiaryRecordRangeModel(YearMonth.of(2026, 1), YearMonth.of(2026, 1)), 1, loaded, loaded,
                List.of(new DiaryRecordChoiceListModel("カテゴリ", List.of("カテゴリA", "カテゴリC"))),
                List.of(new DiaryTypeErrorModel("b.xlsx", "読めない"))));
        Mockito.when(filterLogic.collectValues(loaded, DiaryRecordColumnTypes.CATEGORY))
            .thenReturn(List.of("カテゴリA", "カテゴリB"));
        Mockito.when(filterLogic.collectValues(loaded, DiaryRecordColumnTypes.TICKET_STATUS))
            .thenReturn(List.of("状態X"));
        final DiaryRecordServiceImpl testTarget
            = new DiaryRecordServiceImpl(new DiaryRecordPropertiesModel(1, 12, 50, 200, 10, 6, 8, "　"), queryLogic,
                filterLogic, new DiaryRecordFormatLogic(),
                new DiaryRecordRequestLogic(new DiaryRecordPropertiesModel(1, 12, 50, 200, 10, 6, 8, "　")));

        /* テスト対象の実行 */
        final DiaryRecordMetaResponse testResult = testTarget.getMeta("2026-01", null);

        /* 検証の準備 */
        final DiaryRecordColumnDto category = DiaryRecordServiceImplTest.findColumn(testResult.getColumns(),
            "Category");
        final DiaryRecordColumnDto status   = DiaryRecordServiceImplTest.findColumn(testResult.getColumns(),
            "TicketStatus");
        final DiaryRecordColumnDto content  = DiaryRecordServiceImplTest.findColumn(testResult.getColumns(), "Content");

        /* 検証の実施 */
        Assertions.assertEquals(List.of("2025-12", "2026-01"), testResult.getYearMonths());
        Assertions.assertEquals("2026-01", testResult.getFromYearMonth());
        Assertions.assertEquals("2026-01", testResult.getToYearMonth());
        Assertions.assertEquals(1, testResult.getDefaultMonthCount());
        Assertions.assertEquals(12, testResult.getMaxMonthCount());
        Assertions.assertEquals(50, testResult.getPageSize());
        Assertions.assertEquals(200, testResult.getMaxPageSize());
        Assertions.assertEquals(1, testResult.getFileCount());
        Assertions.assertEquals(1, testResult.getRecordCount());
        Assertions.assertEquals(10, testResult.getColumns().size(), "指定無しの列は出さない");
        Assertions.assertEquals(List.of("Day", "Month", "Year"),
            testResult.getGranularities().stream().map(DiaryRecordOptionDto::getKey).toList());
        Assertions.assertEquals(1, testResult.getErrors().size());
        Assertions.assertEquals("List", category.getChoiceSource());
        Assertions.assertEquals(List.of("カテゴリA", "カテゴリC", "カテゴリB"), category.getChoices(), "リストの値の後ろにデータだけの値");
        Assertions.assertEquals("カテゴリ", category.getLabel());
        Assertions.assertEquals("Category", category.getDataType());
        Assertions.assertTrue(category.isKeywordTarget());
        Assertions.assertEquals("Frequency", category.getAnalysisTypes().get(0).getKey());
        Assertions.assertEquals("Data", status.getChoiceSource());
        Assertions.assertEquals(List.of("状態X"), status.getChoices());
        Assertions.assertEquals("None", content.getChoiceSource());
        Assertions.assertEquals(List.of(), content.getChoices());

    }

    /**
     * search のテスト - 正常系:ページングと表示用の値
     *
     * @since 0.2.0
     */
    @Test
    public void testSearch_normal() {

        /* 準備 */
        final DiaryRecordQueryLogic  queryLogic = Mockito.mock(DiaryRecordQueryLogic.class);
        final List<DiaryRecordModel> matched    = List.of(DiaryRecordServiceImplTest.record(1, 30L),
            DiaryRecordServiceImplTest.record(2, null), DiaryRecordServiceImplTest.record(3, 75L));
        Mockito.when(queryLogic.query(ArgumentMatchers.any())).thenReturn(new DiaryRecordQueryModel(List.of(),
            new DiaryRecordRangeModel(null, null), 1, matched, matched, List.of(), List.of()));
        final DiaryRecordServiceImpl   testTarget = new DiaryRecordServiceImpl(
            new DiaryRecordPropertiesModel(1, 12, 50, 200, 10, 6, 8, "　"), queryLogic,
            Mockito.mock(DiaryRecordFilterLogic.class), new DiaryRecordFormatLogic(),
            new DiaryRecordRequestLogic(new DiaryRecordPropertiesModel(1, 12, 50, 200, 10, 6, 8, "　")));
        final DiaryRecordSearchRequest request    = new DiaryRecordSearchRequest(null, null, null, null, null, null,
            null, null, null, null, 2, 2);

        /* テスト対象の実行 */
        final DiaryRecordSearchResponse testResult = testTarget.search(request);

        /* 検証の実施 */
        Assertions.assertEquals("", testResult.getFromYearMonth());
        Assertions.assertEquals("", testResult.getToYearMonth());
        Assertions.assertEquals(1, testResult.getFileCount());
        Assertions.assertEquals(3, testResult.getLoadedCount());
        Assertions.assertEquals(3, testResult.getMatchedCount());
        Assertions.assertEquals(105L, testResult.getTotalDurationMinutes(), "時間が空の行は 0 とする");
        Assertions.assertEquals(2, testResult.getPage());
        Assertions.assertEquals(2, testResult.getPageSize());
        Assertions.assertEquals(2, testResult.getPageCount());
        Assertions.assertEquals(10, testResult.getColumnKeys().size());
        Assertions.assertEquals("Date", testResult.getColumnKeys().get(0));
        Assertions.assertEquals(1, testResult.getRows().size());
        Assertions.assertEquals("a.xlsx", testResult.getRows().get(0).getRelativePath());
        Assertions.assertEquals("3", testResult.getRows().get(0).getSheetName());
        Assertions.assertEquals(4, testResult.getRows().get(0).getRowNumber());
        Assertions.assertEquals(List.of("2026-01-03", "3", "9:00", "", "1:15", "#0001", "カテゴリA", "", "作業X　テスト内容", ""),
            testResult.getRows().get(0).getValues());
        Assertions.assertEquals(List.of(), testResult.getErrors());

    }

    /**
     * search のテスト - 準正常系:該当なしでも 1 ページとする
     *
     * @since 0.2.0
     */
    @Test
    public void testSearch_semiEmpty() {

        /* 準備 */
        final DiaryRecordQueryLogic queryLogic = Mockito.mock(DiaryRecordQueryLogic.class);
        Mockito.when(queryLogic.query(ArgumentMatchers.any())).thenReturn(new DiaryRecordQueryModel(List.of(),
            new DiaryRecordRangeModel(null, null), 0, List.of(), List.of(), List.of(), List.of()));
        final DiaryRecordServiceImpl testTarget
            = new DiaryRecordServiceImpl(new DiaryRecordPropertiesModel(1, 12, 50, 200, 10, 6, 8, "　"), queryLogic,
                Mockito.mock(DiaryRecordFilterLogic.class), new DiaryRecordFormatLogic(),
                new DiaryRecordRequestLogic(new DiaryRecordPropertiesModel(1, 12, 50, 200, 10, 6, 8, "　")));

        /* テスト対象の実行 */
        final DiaryRecordSearchResponse testResult = testTarget.search(
            new DiaryRecordSearchRequest(null, null, null, null, null, null, null, null, null, null, null, null));

        /* 検証の実施 */
        Assertions.assertEquals(1, testResult.getPage());
        Assertions.assertEquals(1, testResult.getPageCount());
        Assertions.assertEquals(50, testResult.getPageSize());
        Assertions.assertEquals(List.of(), testResult.getRows());

    }

}
