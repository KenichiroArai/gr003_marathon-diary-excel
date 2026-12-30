package kmg.gr.gr003.marathondiaryexcel.diary.application.model;

import java.time.LocalDate;
import java.time.YearMonth;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import kmg.gr.gr003.marathondiaryexcel.diary.application.types.DiaryRecordColumnTypes;

/**
 * {@link DiaryRecordModel} と {@link DiaryRecordRangeModel} のテスト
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
public class DiaryRecordModelTest {

    /**
     * デフォルトコンストラクタ
     *
     * @since 0.2.0
     */
    public DiaryRecordModelTest() {

        // 処理なし
    }

    /**
     * getNumericValue / getTextValue のテスト - 正常系:全ての列
     *
     * @since 0.2.0
     */
    @Test
    public void testGetValue_normalAllColumns() {

        /* 期待値の定義 */
        final LocalDate expectedDate = LocalDate.of(2026, 1, 2);

        /* 準備 */
        final DiaryRecordModel testTarget = new DiaryRecordModel(expectedDate, "2026年/a.xlsx", "2", 3,
            Long.valueOf(1L), Long.valueOf(540L), Long.valueOf(600L), Long.valueOf(60L), "#0001", "カテゴリA",
            Long.valueOf(4L), "作業X　テスト内容", "完了");

        /* 検証の実施 */
        Assertions.assertEquals(expectedDate, testTarget.getDate());
        Assertions.assertEquals("2026年/a.xlsx", testTarget.getRelativePath());
        Assertions.assertEquals("2", testTarget.getSheetName());
        Assertions.assertEquals(3, testTarget.getRowNumber());
        Assertions.assertEquals(Long.valueOf(60L), testTarget.getDurationMinutes());
        Assertions.assertEquals(Long.valueOf(expectedDate.toEpochDay()),
            testTarget.getNumericValue(DiaryRecordColumnTypes.DATE));
        Assertions.assertEquals(Long.valueOf(1L), testTarget.getNumericValue(DiaryRecordColumnTypes.NUMBER));
        Assertions.assertEquals(Long.valueOf(540L), testTarget.getNumericValue(DiaryRecordColumnTypes.START));
        Assertions.assertEquals(Long.valueOf(600L), testTarget.getNumericValue(DiaryRecordColumnTypes.END));
        Assertions.assertEquals(Long.valueOf(60L), testTarget.getNumericValue(DiaryRecordColumnTypes.DURATION));
        Assertions.assertEquals(Long.valueOf(4L), testTarget.getNumericValue(DiaryRecordColumnTypes.SEQUENCE));
        Assertions.assertNull(testTarget.getNumericValue(DiaryRecordColumnTypes.CONTENT));
        Assertions.assertEquals("#0001", testTarget.getTextValue(DiaryRecordColumnTypes.TICKET_NUMBER));
        Assertions.assertEquals("カテゴリA", testTarget.getTextValue(DiaryRecordColumnTypes.CATEGORY));
        Assertions.assertEquals("作業X　テスト内容", testTarget.getTextValue(DiaryRecordColumnTypes.CONTENT));
        Assertions.assertEquals("完了", testTarget.getTextValue(DiaryRecordColumnTypes.TICKET_STATUS));
        Assertions.assertNull(testTarget.getTextValue(DiaryRecordColumnTypes.DATE));

    }

    /**
     * DiaryRecordRangeModel.isPresent のテスト - 正常系:開始と終了の有無
     *
     * @since 0.2.0
     */
    @Test
    public void testRangeIsPresent_normal() {

        /* 準備 */
        final YearMonth yearMonth = YearMonth.of(2026, 1);

        /* 検証の実施 */
        Assertions.assertTrue(new DiaryRecordRangeModel(yearMonth, yearMonth).isPresent());
        Assertions.assertFalse(new DiaryRecordRangeModel(null, yearMonth).isPresent());
        Assertions.assertFalse(new DiaryRecordRangeModel(yearMonth, null).isPresent());

    }

}
