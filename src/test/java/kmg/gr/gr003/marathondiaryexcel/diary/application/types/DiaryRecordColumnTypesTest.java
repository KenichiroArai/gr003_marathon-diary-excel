package kmg.gr.gr003.marathondiaryexcel.diary.application.types;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * {@link DiaryRecordColumnTypes} のテスト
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
public class DiaryRecordColumnTypesTest {

    /**
     * デフォルトコンストラクタ
     *
     * @since 0.2.0
     */
    public DiaryRecordColumnTypesTest() {

        // 処理なし
    }

    /**
     * 基本ゲッターのテスト - 正常系:カテゴリ
     *
     * @since 0.2.0
     */
    @Test
    public void testGetters_normalCategory() {

        /* 準備 */
        final DiaryRecordColumnTypes testTarget = DiaryRecordColumnTypes.CATEGORY;

        /* 検証の実施 */
        Assertions.assertEquals("Category", testTarget.get());
        Assertions.assertEquals("Category", testTarget.getKey());
        Assertions.assertEquals("カテゴリ", testTarget.getDisplayName());
        Assertions.assertEquals("作業のカテゴリ", testTarget.getDetail());
        Assertions.assertEquals("Category", testTarget.toString());
        Assertions.assertEquals("カテゴリ", testTarget.getLabel());
        Assertions.assertEquals(DiaryColumnDataTypes.CATEGORY, testTarget.getDataType());
        Assertions.assertTrue(testTarget.isFromHeader());
        Assertions.assertTrue(testTarget.isKeywordTarget());
        Assertions.assertTrue(testTarget.isDataChoice());
        Assertions.assertFalse(testTarget.isDataRowIndicator());

    }

    /**
     * 基本ゲッターのテスト - 正常系:日付は見出しから読まない派生列
     *
     * @since 0.2.0
     */
    @Test
    public void testGetters_normalDateDerived() {

        /* 準備 */
        final DiaryRecordColumnTypes testTarget = DiaryRecordColumnTypes.DATE;

        /* 検証の実施 */
        Assertions.assertFalse(testTarget.isFromHeader());
        Assertions.assertEquals(DiaryColumnDataTypes.DATE, testTarget.getDataType());
        Assertions.assertTrue(DiaryRecordColumnTypes.CONTENT.isDataRowIndicator());
        Assertions.assertNull(DiaryRecordColumnTypes.NONE.getLabel());

    }

    /**
     * getDefault / getInitValue / getEnum のテスト - 正常系
     *
     * @since 0.2.0
     */
    @Test
    public void testLookup_normal() {

        /* 検証の実施 */
        Assertions.assertEquals(DiaryRecordColumnTypes.NONE, DiaryRecordColumnTypes.getDefault());
        Assertions.assertEquals("None", DiaryRecordColumnTypes.getInitValue());
        Assertions.assertEquals(DiaryRecordColumnTypes.TICKET_STATUS, DiaryRecordColumnTypes.getEnum("TicketStatus"));
        Assertions.assertEquals(DiaryRecordColumnTypes.NONE, DiaryRecordColumnTypes.getEnum("unknown"));

    }

}
