package kmg.gr.gr003.marathondiaryexcel.diary.application.types;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * {@link DiaryAnalysisLabelTypes} のテスト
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
public class DiaryAnalysisLabelTypesTest {

    /**
     * デフォルトコンストラクタ
     *
     * @since 0.2.0
     */
    public DiaryAnalysisLabelTypesTest() {

        // 処理なし
    }

    /**
     * 基本ゲッターのテスト - 正常系:空欄
     *
     * @since 0.2.0
     */
    @Test
    public void testGetters_normalBlank() {

        /* 準備 */
        final DiaryAnalysisLabelTypes testTarget = DiaryAnalysisLabelTypes.BLANK;

        /* 検証の実施 */
        Assertions.assertEquals("Blank", testTarget.get());
        Assertions.assertEquals("Blank", testTarget.getKey());
        Assertions.assertEquals("(空欄)", testTarget.getDisplayName());
        Assertions.assertEquals("値が空の行をまとめた区分", testTarget.getDetail());
        Assertions.assertEquals("Blank", testTarget.toString());

    }

    /**
     * getDefault / getInitValue / getEnum のテスト - 正常系
     *
     * @since 0.2.0
     */
    @Test
    public void testLookup_normal() {

        /* 検証の実施 */
        Assertions.assertEquals(DiaryAnalysisLabelTypes.NONE, DiaryAnalysisLabelTypes.getDefault());
        Assertions.assertEquals("None", DiaryAnalysisLabelTypes.getInitValue());
        Assertions.assertEquals(DiaryAnalysisLabelTypes.OTHER, DiaryAnalysisLabelTypes.getEnum("Other"));
        Assertions.assertEquals(DiaryAnalysisLabelTypes.NONE, DiaryAnalysisLabelTypes.getEnum("unknown"));

    }

}
