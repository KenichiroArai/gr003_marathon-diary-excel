package kmg.gr.gr003.marathondiaryexcel.diary.application.types;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * {@link DiaryAnalysisTypes} のテスト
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
public class DiaryAnalysisTypesTest {

    /**
     * デフォルトコンストラクタ
     *
     * @since 0.2.0
     */
    public DiaryAnalysisTypesTest() {

        // 処理なし
    }

    /**
     * 基本ゲッターのテスト - 正常系:時間帯別
     *
     * @since 0.2.0
     */
    @Test
    public void testGetters_normalHourOfDay() {

        /* 準備 */
        final DiaryAnalysisTypes testTarget = DiaryAnalysisTypes.HOUR_OF_DAY;

        /* 検証の実施 */
        Assertions.assertEquals("HourOfDay", testTarget.get());
        Assertions.assertEquals("HourOfDay", testTarget.getKey());
        Assertions.assertEquals("時間帯別", testTarget.getDisplayName());
        Assertions.assertEquals("時刻の時（0〜23 時）ごとの件数と合計時間", testTarget.getDetail());
        Assertions.assertEquals("HourOfDay", testTarget.toString());
        Assertions.assertEquals(DiaryChartTypes.BAR, testTarget.getChartType());

    }

    /**
     * getChartType のテスト - 正常系:分析の種類ごとの標準のグラフ
     *
     * @since 0.2.0
     */
    @Test
    public void testGetChartType_normalEachType() {

        /* 検証の実施 */
        Assertions.assertEquals(DiaryChartTypes.TABLE, DiaryAnalysisTypes.STATISTICS.getChartType());
        Assertions.assertEquals(DiaryChartTypes.PIE, DiaryAnalysisTypes.FREQUENCY.getChartType());
        Assertions.assertEquals(DiaryChartTypes.LINE, DiaryAnalysisTypes.TREND.getChartType());
        Assertions.assertEquals(DiaryChartTypes.HORIZONTAL_BAR, DiaryAnalysisTypes.TOPIC.getChartType());

    }

    /**
     * getDefault / getInitValue / getEnum のテスト - 正常系
     *
     * @since 0.2.0
     */
    @Test
    public void testLookup_normal() {

        /* 検証の実施 */
        Assertions.assertEquals(DiaryAnalysisTypes.NONE, DiaryAnalysisTypes.getDefault());
        Assertions.assertEquals("None", DiaryAnalysisTypes.getInitValue());
        Assertions.assertEquals(DiaryAnalysisTypes.WEEKDAY, DiaryAnalysisTypes.getEnum("Weekday"));
        Assertions.assertEquals(DiaryAnalysisTypes.NONE, DiaryAnalysisTypes.getEnum("unknown"));

    }

}
