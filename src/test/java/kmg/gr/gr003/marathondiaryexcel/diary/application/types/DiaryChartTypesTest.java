package kmg.gr.gr003.marathondiaryexcel.diary.application.types;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * {@link DiaryChartTypes} のテスト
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
public class DiaryChartTypesTest {

    /**
     * デフォルトコンストラクタ
     *
     * @since 0.2.0
     */
    public DiaryChartTypesTest() {

        // 処理なし
    }

    /**
     * 基本ゲッターのテスト - 正常系:横棒グラフ
     *
     * @since 0.2.0
     */
    @Test
    public void testGetters_normalHorizontalBar() {

        /* 準備 */
        final DiaryChartTypes testTarget = DiaryChartTypes.HORIZONTAL_BAR;

        /* 検証の実施 */
        Assertions.assertEquals("HorizontalBar", testTarget.get());
        Assertions.assertEquals("HorizontalBar", testTarget.getKey());
        Assertions.assertEquals("横棒グラフ", testTarget.getDisplayName());
        Assertions.assertEquals("項目数が多い区分の比較", testTarget.getDetail());
        Assertions.assertEquals("HorizontalBar", testTarget.toString());

    }

    /**
     * getDefault / getInitValue / getEnum のテスト - 正常系
     *
     * @since 0.2.0
     */
    @Test
    public void testLookup_normal() {

        /* 検証の実施 */
        Assertions.assertEquals(DiaryChartTypes.NONE, DiaryChartTypes.getDefault());
        Assertions.assertEquals("None", DiaryChartTypes.getInitValue());
        Assertions.assertEquals(DiaryChartTypes.PIE, DiaryChartTypes.getEnum("Pie"));
        Assertions.assertEquals(DiaryChartTypes.NONE, DiaryChartTypes.getEnum("unknown"));

    }

}
