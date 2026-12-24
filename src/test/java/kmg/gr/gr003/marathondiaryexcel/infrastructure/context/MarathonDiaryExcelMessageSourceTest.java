package kmg.gr.gr003.marathondiaryexcel.infrastructure.context;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * {@link MarathonDiaryExcelMessageSource} のテスト
 *
 * @author KenichiroArai
 *
 * @since 0.1.0
 *
 * @version 0.1.0
 */
@SuppressWarnings({
    "nls", "static-method"
})
public class MarathonDiaryExcelMessageSourceTest {

    /**
     * デフォルトコンストラクタ
     *
     * @since 0.1.0
     */
    public MarathonDiaryExcelMessageSourceTest() {

        // 処理なし
    }

    /**
     * コンストラクタのテスト - 正常系:インスタンスを生成できる場合
     *
     * @since 0.1.0
     */
    @Test
    public void testConstructor_normalInstance() {

        /* 期待値の定義 */

        /* 準備 */

        /* テスト対象の実行 */
        final MarathonDiaryExcelMessageSource testResult = new MarathonDiaryExcelMessageSource();

        /* 検証の準備 */
        final MarathonDiaryExcelMessageSource actual = testResult;

        /* 検証の実施 */
        Assertions.assertNotNull(actual, "インスタンスが生成されること");
        Assertions.assertInstanceOf(MarathonDiaryExcelMessageSource.class, actual, "型が一致しません");

    }

}
