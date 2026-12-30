package kmg.gr.gr003.marathondiaryexcel.diary.application.types;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * {@link DiaryTrendGranularityTypes} のテスト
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
public class DiaryTrendGranularityTypesTest {

    /**
     * デフォルトコンストラクタ
     *
     * @since 0.2.0
     */
    public DiaryTrendGranularityTypesTest() {

        // 処理なし
    }

    /**
     * 基本ゲッターのテスト - 正常系:月
     *
     * @since 0.2.0
     */
    @Test
    public void testGetters_normalMonth() {

        /* 準備 */
        final DiaryTrendGranularityTypes testTarget = DiaryTrendGranularityTypes.MONTH;

        /* 検証の実施 */
        Assertions.assertEquals("Month", testTarget.get());
        Assertions.assertEquals("Month", testTarget.getKey());
        Assertions.assertEquals("月", testTarget.getDisplayName());
        Assertions.assertEquals("月ごとにまとめる", testTarget.getDetail());
        Assertions.assertEquals("Month", testTarget.toString());

    }

    /**
     * getDefault / getInitValue / getEnum のテスト - 正常系
     *
     * @since 0.2.0
     */
    @Test
    public void testLookup_normal() {

        /* 検証の実施 */
        Assertions.assertEquals(DiaryTrendGranularityTypes.NONE, DiaryTrendGranularityTypes.getDefault());
        Assertions.assertEquals("None", DiaryTrendGranularityTypes.getInitValue());
        Assertions.assertEquals(DiaryTrendGranularityTypes.YEAR, DiaryTrendGranularityTypes.getEnum("Year"));
        Assertions.assertEquals(DiaryTrendGranularityTypes.NONE, DiaryTrendGranularityTypes.getEnum("unknown"));

    }

}
