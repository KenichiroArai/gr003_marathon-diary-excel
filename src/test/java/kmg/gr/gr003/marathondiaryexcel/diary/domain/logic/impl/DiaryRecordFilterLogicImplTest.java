package kmg.gr.gr003.marathondiaryexcel.diary.domain.logic.impl;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import kmg.gr.gr003.marathondiaryexcel.diary.application.model.DiaryRecordChoiceFilterModel;
import kmg.gr.gr003.marathondiaryexcel.diary.application.model.DiaryRecordConditionModel;
import kmg.gr.gr003.marathondiaryexcel.diary.application.model.DiaryRecordModel;
import kmg.gr.gr003.marathondiaryexcel.diary.application.types.DiaryRecordColumnTypes;
import kmg.gr.gr003.marathondiaryexcel.diary.application.types.DiarySortOrderTypes;

/**
 * {@link DiaryRecordFilterLogicImpl} のテスト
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
public class DiaryRecordFilterLogicImplTest {

    /**
     * 1 日目の行（カテゴリA、60 分）
     *
     * @since 0.2.0
     */
    private static final DiaryRecordModel DAY1 = DiaryRecordFilterLogicImplTest.record(1, Long.valueOf(60L), "#0001",
        "カテゴリA", "作業X　テスト内容");

    /**
     * 2 日目の行（カテゴリB、時間なし）
     *
     * @since 0.2.0
     */
    private static final DiaryRecordModel DAY2 = DiaryRecordFilterLogicImplTest.record(2, null, null, "カテゴリB",
        "作業Y　Review");

    /**
     * 3 日目の行（カテゴリなし、30 分）
     *
     * @since 0.2.0
     */
    private static final DiaryRecordModel DAY3 = DiaryRecordFilterLogicImplTest.record(3, Long.valueOf(30L), null,
        null, "作業X　確認");

    /**
     * 全ての行
     *
     * @since 0.2.0
     */
    private static final List<DiaryRecordModel> RECORDS = List.of(DiaryRecordFilterLogicImplTest.DAY1,
        DiaryRecordFilterLogicImplTest.DAY2, DiaryRecordFilterLogicImplTest.DAY3);

    /**
     * デフォルトコンストラクタ
     *
     * @since 0.2.0
     */
    public DiaryRecordFilterLogicImplTest() {

        // 処理なし
    }

    /**
     * 条件を作る。
     *
     * @since 0.2.0
     *
     * @param dateFrom
     *                      日付の下限
     * @param dateTo
     *                      日付の上限
     * @param keywords
     *                      キーワード
     * @param choiceFilters
     *                      選択肢による絞り込み
     * @param min
     *                      時間の下限
     * @param max
     *                      時間の上限
     *
     * @return 条件（並び替えなし）
     */
    private static DiaryRecordConditionModel condition(final LocalDate dateFrom, final LocalDate dateTo,
        final List<String> keywords, final List<DiaryRecordChoiceFilterModel> choiceFilters, final Long min,
        final Long max) {

        final DiaryRecordConditionModel result = new DiaryRecordConditionModel(dateFrom, dateTo, keywords,
            choiceFilters, min, max, DiaryRecordColumnTypes.NONE, DiarySortOrderTypes.NONE);
        return result;

    }

    /**
     * 行を作る。
     *
     * @since 0.2.0
     *
     * @param day
     *                     日
     * @param duration
     *                     時間（分）
     * @param ticketNumber
     *                     チケット番号
     * @param category
     *                     カテゴリ
     * @param content
     *                     内容
     *
     * @return 行
     */
    private static DiaryRecordModel record(final int day, final Long duration, final String ticketNumber,
        final String category, final String content) {

        final DiaryRecordModel result = new DiaryRecordModel(LocalDate.of(2026, 1, day), "a.xlsx",
            String.valueOf(day), 2, Long.valueOf(day), null, null, duration, ticketNumber, category, null, content,
            null);
        return result;

    }

    /**
     * 並び替えの条件を作る。
     *
     * @since 0.2.0
     *
     * @param column
     *               列
     * @param order
     *               並び順
     *
     * @return 条件（絞り込みなし）
     */
    private static DiaryRecordConditionModel sortCondition(final DiaryRecordColumnTypes column,
        final DiarySortOrderTypes order) {

        final DiaryRecordConditionModel result = new DiaryRecordConditionModel(null, null, List.of(), List.of(), null,
            null, column, order);
        return result;

    }

    /**
     * collectValues のテスト - 正常系:空を除き重複なしの昇順
     *
     * @since 0.2.0
     */
    @Test
    public void testCollectValues_normal() {

        /* 準備 */
        final DiaryRecordFilterLogicImpl testTarget = new DiaryRecordFilterLogicImpl();

        /* テスト対象の実行 */
        final List<String> testResult = testTarget.collectValues(List.of(DiaryRecordFilterLogicImplTest.DAY2,
            DiaryRecordFilterLogicImplTest.DAY1, DiaryRecordFilterLogicImplTest.DAY3, DiaryRecordFilterLogicImplTest.DAY1),
            DiaryRecordColumnTypes.CATEGORY);

        /* 検証の実施 */
        Assertions.assertEquals(List.of("カテゴリA", "カテゴリB"), testResult);

    }

    /**
     * filter のテスト - 正常系:選択肢
     *
     * @since 0.2.0
     */
    @Test
    public void testFilter_normalChoices() {

        /* 準備 */
        final DiaryRecordFilterLogicImpl   testTarget = new DiaryRecordFilterLogicImpl();
        final DiaryRecordChoiceFilterModel category   = new DiaryRecordChoiceFilterModel(
            DiaryRecordColumnTypes.CATEGORY, List.of("カテゴリA", "カテゴリB"));
        final DiaryRecordChoiceFilterModel empty      = new DiaryRecordChoiceFilterModel(
            DiaryRecordColumnTypes.TICKET_STATUS, List.of());
        final DiaryRecordChoiceFilterModel ticket     = new DiaryRecordChoiceFilterModel(
            DiaryRecordColumnTypes.TICKET_NUMBER, List.of("#0001"));

        /* テスト対象の実行 */
        final List<DiaryRecordModel> both   = testTarget.filter(DiaryRecordFilterLogicImplTest.RECORDS,
            DiaryRecordFilterLogicImplTest.condition(null, null, List.of(), List.of(category, empty), null, null));
        final List<DiaryRecordModel> narrow = testTarget.filter(DiaryRecordFilterLogicImplTest.RECORDS,
            DiaryRecordFilterLogicImplTest.condition(null, null, List.of(), List.of(category, ticket), null, null));

        /* 検証の実施 */
        Assertions.assertEquals(List.of(DiaryRecordFilterLogicImplTest.DAY1, DiaryRecordFilterLogicImplTest.DAY2), both,
            "値の無い条件は無視する");
        Assertions.assertEquals(List.of(DiaryRecordFilterLogicImplTest.DAY1), narrow);

    }

    /**
     * filter のテスト - 正常系:日付と時間
     *
     * @since 0.2.0
     */
    @Test
    public void testFilter_normalDateAndDuration() {

        /* 準備 */
        final DiaryRecordFilterLogicImpl testTarget = new DiaryRecordFilterLogicImpl();
        final LocalDate                  day2       = LocalDate.of(2026, 1, 2);

        /* テスト対象の実行 */
        final List<DiaryRecordModel> all      = testTarget.filter(DiaryRecordFilterLogicImplTest.RECORDS,
            DiaryRecordFilterLogicImplTest.condition(null, null, List.of(), List.of(), null, null));
        final List<DiaryRecordModel> fromDay2 = testTarget.filter(DiaryRecordFilterLogicImplTest.RECORDS,
            DiaryRecordFilterLogicImplTest.condition(day2, null, List.of(), List.of(), null, null));
        final List<DiaryRecordModel> toDay2   = testTarget.filter(DiaryRecordFilterLogicImplTest.RECORDS,
            DiaryRecordFilterLogicImplTest.condition(null, day2, List.of(), List.of(), null, null));
        final List<DiaryRecordModel> min45    = testTarget.filter(DiaryRecordFilterLogicImplTest.RECORDS,
            DiaryRecordFilterLogicImplTest.condition(null, null, List.of(), List.of(), Long.valueOf(45L), null));
        final List<DiaryRecordModel> max45    = testTarget.filter(DiaryRecordFilterLogicImplTest.RECORDS,
            DiaryRecordFilterLogicImplTest.condition(null, null, List.of(), List.of(), null, Long.valueOf(45L)));

        /* 検証の実施 */
        Assertions.assertEquals(DiaryRecordFilterLogicImplTest.RECORDS, all);
        Assertions.assertEquals(List.of(DiaryRecordFilterLogicImplTest.DAY2, DiaryRecordFilterLogicImplTest.DAY3),
            fromDay2);
        Assertions.assertEquals(List.of(DiaryRecordFilterLogicImplTest.DAY1, DiaryRecordFilterLogicImplTest.DAY2),
            toDay2);
        Assertions.assertEquals(List.of(DiaryRecordFilterLogicImplTest.DAY1), min45, "時間が空の行は合わない");
        Assertions.assertEquals(List.of(DiaryRecordFilterLogicImplTest.DAY3), max45);

    }

    /**
     * filter のテスト - 正常系:キーワードは全てを含み、大文字・小文字を区別しない
     *
     * @since 0.2.0
     */
    @Test
    public void testFilter_normalKeywords() {

        /* 準備 */
        final DiaryRecordFilterLogicImpl testTarget = new DiaryRecordFilterLogicImpl();

        /* テスト対象の実行 */
        final List<DiaryRecordModel> review = testTarget.filter(DiaryRecordFilterLogicImplTest.RECORDS,
            DiaryRecordFilterLogicImplTest.condition(null, null, List.of("REVIEW"), List.of(), null, null));
        final List<DiaryRecordModel> both   = testTarget.filter(DiaryRecordFilterLogicImplTest.RECORDS,
            DiaryRecordFilterLogicImplTest.condition(null, null, List.of("作業X", "#0001"), List.of(), null, null));

        /* 検証の実施 */
        Assertions.assertEquals(List.of(DiaryRecordFilterLogicImplTest.DAY2), review);
        Assertions.assertEquals(List.of(DiaryRecordFilterLogicImplTest.DAY1), both);

    }

    /**
     * filter のテスト - 正常系:並び替え（空は常に後ろ）
     *
     * @since 0.2.0
     */
    @Test
    public void testFilter_normalSort() {

        /* 準備 */
        final DiaryRecordFilterLogicImpl testTarget = new DiaryRecordFilterLogicImpl();

        /* テスト対象の実行 */
        final List<DiaryRecordModel> durationAsc  = testTarget.filter(DiaryRecordFilterLogicImplTest.RECORDS,
            DiaryRecordFilterLogicImplTest.sortCondition(DiaryRecordColumnTypes.DURATION, DiarySortOrderTypes.ASC));
        final List<DiaryRecordModel> durationDesc = testTarget.filter(DiaryRecordFilterLogicImplTest.RECORDS,
            DiaryRecordFilterLogicImplTest.sortCondition(DiaryRecordColumnTypes.DURATION, DiarySortOrderTypes.DESC));
        final List<DiaryRecordModel> categoryAsc  = testTarget.filter(DiaryRecordFilterLogicImplTest.RECORDS,
            DiaryRecordFilterLogicImplTest.sortCondition(DiaryRecordColumnTypes.CATEGORY, DiarySortOrderTypes.NONE));
        final List<DiaryRecordModel> categoryDesc = testTarget.filter(DiaryRecordFilterLogicImplTest.RECORDS,
            DiaryRecordFilterLogicImplTest.sortCondition(DiaryRecordColumnTypes.CATEGORY, DiarySortOrderTypes.DESC));

        /* 検証の実施 */
        Assertions.assertEquals(List.of(DiaryRecordFilterLogicImplTest.DAY3, DiaryRecordFilterLogicImplTest.DAY1,
            DiaryRecordFilterLogicImplTest.DAY2), durationAsc);
        Assertions.assertEquals(List.of(DiaryRecordFilterLogicImplTest.DAY1, DiaryRecordFilterLogicImplTest.DAY3,
            DiaryRecordFilterLogicImplTest.DAY2), durationDesc);
        Assertions.assertEquals(List.of(DiaryRecordFilterLogicImplTest.DAY1, DiaryRecordFilterLogicImplTest.DAY2,
            DiaryRecordFilterLogicImplTest.DAY3), categoryAsc);
        Assertions.assertEquals(List.of(DiaryRecordFilterLogicImplTest.DAY2, DiaryRecordFilterLogicImplTest.DAY1,
            DiaryRecordFilterLogicImplTest.DAY3), categoryDesc);

    }

}
