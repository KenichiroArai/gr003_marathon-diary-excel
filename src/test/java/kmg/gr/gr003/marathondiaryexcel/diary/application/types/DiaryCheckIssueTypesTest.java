package kmg.gr.gr003.marathondiaryexcel.diary.application.types;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * {@link DiaryCheckIssueTypes} のテスト
 *
 * @author KenichiroArai
 *
 * @since 0.3.0
 *
 * @version 0.3.0
 */
@SuppressWarnings({
    "nls", "static-method"
})
public class DiaryCheckIssueTypesTest {

    /**
     * デフォルトコンストラクタ
     *
     * @since 0.3.0
     */
    public DiaryCheckIssueTypesTest() {

        // 処理なし
    }

    /**
     * 基本ゲッターのテスト - 正常系:チケット状態
     *
     * @since 0.3.0
     */
    @Test
    public void testGetters_normalTicketStatus() {

        /* 準備 */
        final DiaryCheckIssueTypes testTarget = DiaryCheckIssueTypes.TICKET_STATUS_NOT_DONE;

        /* 検証の実施 */
        Assertions.assertEquals("TicketStatusNotDone", testTarget.get());
        Assertions.assertEquals("TicketStatusNotDone", testTarget.getKey());
        Assertions.assertEquals("チケット状態が済みではない", testTarget.getDisplayName());
        Assertions.assertEquals("チケット状態が済みではない", testTarget.getDetail());
        Assertions.assertEquals("TicketStatusNotDone", testTarget.toString());

    }

    /**
     * getDefault / getInitValue / getEnum のテスト - 正常系
     *
     * @since 0.3.0
     */
    @Test
    public void testLookup_normal() {

        /* 検証の実施 */
        Assertions.assertEquals(DiaryCheckIssueTypes.NONE, DiaryCheckIssueTypes.getDefault());
        Assertions.assertEquals("None", DiaryCheckIssueTypes.getInitValue());
        Assertions.assertEquals(DiaryCheckIssueTypes.NUMBER_MISSING, DiaryCheckIssueTypes.getEnum("NumberMissing"));
        Assertions.assertEquals(DiaryCheckIssueTypes.NONE, DiaryCheckIssueTypes.getEnum("unknown"));

    }

}
