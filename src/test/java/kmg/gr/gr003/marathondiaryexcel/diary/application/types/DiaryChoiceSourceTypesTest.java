package kmg.gr.gr003.marathondiaryexcel.diary.application.types;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * {@link DiaryChoiceSourceTypes} のテスト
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
public class DiaryChoiceSourceTypesTest {

    /**
     * デフォルトコンストラクタ
     *
     * @since 0.2.0
     */
    public DiaryChoiceSourceTypesTest() {

        // 処理なし
    }

    /**
     * 基本ゲッターのテスト - 正常系:リストシート
     *
     * @since 0.2.0
     */
    @Test
    public void testGetters_normalList() {

        /* 準備 */
        final DiaryChoiceSourceTypes testTarget = DiaryChoiceSourceTypes.LIST;

        /* 検証の実施 */
        Assertions.assertEquals("List", testTarget.get());
        Assertions.assertEquals("List", testTarget.getKey());
        Assertions.assertEquals("リストシート", testTarget.getDisplayName());
        Assertions.assertEquals("Excel の「リスト」シートの値（見出しが同じ列に対応させる）", testTarget.getDetail());
        Assertions.assertEquals("List", testTarget.toString());

    }

    /**
     * getDefault / getInitValue / getEnum のテスト - 正常系
     *
     * @since 0.2.0
     */
    @Test
    public void testLookup_normal() {

        /* 検証の実施 */
        Assertions.assertEquals(DiaryChoiceSourceTypes.NONE, DiaryChoiceSourceTypes.getDefault());
        Assertions.assertEquals("None", DiaryChoiceSourceTypes.getInitValue());
        Assertions.assertEquals(DiaryChoiceSourceTypes.DATA, DiaryChoiceSourceTypes.getEnum("Data"));
        Assertions.assertEquals(DiaryChoiceSourceTypes.NONE, DiaryChoiceSourceTypes.getEnum("unknown"));

    }

}
