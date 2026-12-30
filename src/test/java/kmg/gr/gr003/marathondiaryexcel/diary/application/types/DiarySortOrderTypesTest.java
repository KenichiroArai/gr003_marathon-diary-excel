package kmg.gr.gr003.marathondiaryexcel.diary.application.types;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * {@link DiarySortOrderTypes} のテスト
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
public class DiarySortOrderTypesTest {

    /**
     * デフォルトコンストラクタ
     *
     * @since 0.2.0
     */
    public DiarySortOrderTypesTest() {

        // 処理なし
    }

    /**
     * 基本ゲッターのテスト - 正常系:降順
     *
     * @since 0.2.0
     */
    @Test
    public void testGetters_normalDesc() {

        /* 準備 */
        final DiarySortOrderTypes testTarget = DiarySortOrderTypes.DESC;

        /* 検証の実施 */
        Assertions.assertEquals("Desc", testTarget.get());
        Assertions.assertEquals("Desc", testTarget.getKey());
        Assertions.assertEquals("降順", testTarget.getDisplayName());
        Assertions.assertEquals("大きい順・新しい順", testTarget.getDetail());
        Assertions.assertEquals("Desc", testTarget.toString());

    }

    /**
     * getDefault / getInitValue / getEnum のテスト - 正常系
     *
     * @since 0.2.0
     */
    @Test
    public void testLookup_normal() {

        /* 検証の実施 */
        Assertions.assertEquals(DiarySortOrderTypes.NONE, DiarySortOrderTypes.getDefault());
        Assertions.assertEquals("None", DiarySortOrderTypes.getInitValue());
        Assertions.assertEquals(DiarySortOrderTypes.ASC, DiarySortOrderTypes.getEnum("Asc"));
        Assertions.assertEquals(DiarySortOrderTypes.NONE, DiarySortOrderTypes.getEnum("unknown"));

    }

}
