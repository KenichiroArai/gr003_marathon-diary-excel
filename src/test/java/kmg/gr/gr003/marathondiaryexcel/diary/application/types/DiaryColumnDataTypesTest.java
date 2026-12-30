package kmg.gr.gr003.marathondiaryexcel.diary.application.types;

import java.util.List;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * {@link DiaryColumnDataTypes} のテスト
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
public class DiaryColumnDataTypesTest {

    /**
     * デフォルトコンストラクタ
     *
     * @since 0.2.0
     */
    public DiaryColumnDataTypesTest() {

        // 処理なし
    }

    /**
     * getAnalysisTypes のテスト - 異常系:変更できない
     *
     * @since 0.2.0
     */
    @Test
    public void testGetAnalysisTypes_errorUnmodifiable() {

        /* 準備 */
        final List<DiaryAnalysisTypes> testResult = DiaryColumnDataTypes.TEXT.getAnalysisTypes();

        /* 検証の実施 */
        Assertions.assertThrows(UnsupportedOperationException.class, () -> testResult.add(DiaryAnalysisTypes.TREND));

    }

    /**
     * 基本ゲッターのテスト - 正常系:時間
     *
     * @since 0.2.0
     */
    @Test
    public void testGetters_normalDuration() {

        /* 期待値の定義 */
        final List<DiaryAnalysisTypes> expectedTypes
            = List.of(DiaryAnalysisTypes.STATISTICS, DiaryAnalysisTypes.HISTOGRAM, DiaryAnalysisTypes.TREND);

        /* 準備 */
        final DiaryColumnDataTypes testTarget = DiaryColumnDataTypes.DURATION;

        /* 検証の実施 */
        Assertions.assertEquals("Duration", testTarget.get());
        Assertions.assertEquals("Duration", testTarget.getKey());
        Assertions.assertEquals("時間", testTarget.getDisplayName());
        Assertions.assertEquals("経過時間（分で持つ）", testTarget.getDetail());
        Assertions.assertEquals("Duration", testTarget.toString());
        Assertions.assertEquals(expectedTypes, testTarget.getAnalysisTypes());

    }

    /**
     * getDefault / getInitValue / getEnum のテスト - 正常系
     *
     * @since 0.2.0
     */
    @Test
    public void testLookup_normal() {

        /* 検証の実施 */
        Assertions.assertEquals(DiaryColumnDataTypes.NONE, DiaryColumnDataTypes.getDefault());
        Assertions.assertEquals("None", DiaryColumnDataTypes.getInitValue());
        Assertions.assertEquals(DiaryColumnDataTypes.CATEGORY, DiaryColumnDataTypes.getEnum("Category"));
        Assertions.assertEquals(DiaryColumnDataTypes.NONE, DiaryColumnDataTypes.getEnum("unknown"));

    }

    /**
     * supports のテスト - 正常系:対応する分析と対応しない分析
     *
     * @since 0.2.0
     */
    @Test
    public void testSupports_normal() {

        /* 検証の実施 */
        Assertions.assertTrue(DiaryColumnDataTypes.DATE.supports(DiaryAnalysisTypes.WEEKDAY));
        Assertions.assertFalse(DiaryColumnDataTypes.DATE.supports(DiaryAnalysisTypes.HISTOGRAM));
        Assertions.assertFalse(DiaryColumnDataTypes.NONE.supports(DiaryAnalysisTypes.NONE));

    }

}
