package kmg.gr.gr003.marathondiaryexcel.diary.presentation.model;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * {@link DiaryRecordPropertiesModel} のテスト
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
public class DiaryRecordPropertiesModelTest {

    /**
     * デフォルトコンストラクタ
     *
     * @since 0.2.0
     */
    public DiaryRecordPropertiesModelTest() {

        // 処理なし
    }

    /**
     * コンストラクタのテスト - 正常系:指定した値をそのまま持つ
     *
     * @since 0.2.0
     */
    @Test
    public void testConstructor_normalValues() {

        /* テスト対象の実行 */
        final DiaryRecordPropertiesModel testResult = new DiaryRecordPropertiesModel(2, 24, 50, 500, 10, 6, 12, "：");

        /* 検証の実施 */
        Assertions.assertEquals(2, testResult.getDefaultMonthCount());
        Assertions.assertEquals(24, testResult.getMaxMonthCount());
        Assertions.assertEquals(50, testResult.getPageSize());
        Assertions.assertEquals(500, testResult.getMaxPageSize());
        Assertions.assertEquals(10, testResult.getFrequencyTopN());
        Assertions.assertEquals(6, testResult.getPieMaxSlices());
        Assertions.assertEquals(12, testResult.getHistogramBinCount());
        Assertions.assertEquals("：", testResult.getTopicDelimiter());

    }

    /**
     * コンストラクタのテスト - 準正常系:1 未満は 1、上限は既定値以上、区切り文字の空は全角スペースに寄せる
     *
     * @since 0.2.0
     */
    @Test
    public void testConstructor_semiClamp() {

        /* テスト対象の実行 */
        final DiaryRecordPropertiesModel testResult    = new DiaryRecordPropertiesModel(3, 0, 0, 0, 0, -1, 0, "");
        final DiaryRecordPropertiesModel nullDelimiter = new DiaryRecordPropertiesModel(1, 1, 1, 1, 1, 1, 1, null);

        /* 検証の実施 */
        Assertions.assertEquals(3, testResult.getDefaultMonthCount());
        Assertions.assertEquals(3, testResult.getMaxMonthCount());
        Assertions.assertEquals(1, testResult.getPageSize());
        Assertions.assertEquals(1, testResult.getMaxPageSize());
        Assertions.assertEquals(1, testResult.getFrequencyTopN());
        Assertions.assertEquals(1, testResult.getPieMaxSlices());
        Assertions.assertEquals(1, testResult.getHistogramBinCount());
        Assertions.assertEquals("　", testResult.getTopicDelimiter());
        Assertions.assertEquals("　", nullDelimiter.getTopicDelimiter());

    }

}
