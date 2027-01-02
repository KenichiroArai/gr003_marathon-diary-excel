package kmg.gr.gr003.marathondiaryexcel.diary.presentation.controller;

import java.util.List;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import kmg.gr.gr003.marathondiaryexcel.diary.presentation.dto.DiaryCheckIssueDto;
import kmg.gr.gr003.marathondiaryexcel.diary.presentation.dto.DiaryCheckIssueTypeDto;
import kmg.gr.gr003.marathondiaryexcel.diary.presentation.dto.DiaryCheckResponse;
import kmg.gr.gr003.marathondiaryexcel.diary.presentation.service.DiaryCheckService;

/**
 * {@link DiaryCheckController} のテスト
 *
 * @author KenichiroArai
 *
 * @since 0.3.0
 *
 * @version 0.3.0
 */
@WebMvcTest(DiaryCheckController.class)
@SuppressWarnings({
    "nls",
})
public class DiaryCheckControllerTest {

    /**
     * MockMvc
     *
     * @since 0.3.0
     */
    @Autowired
    private MockMvc mockMvc;

    /**
     * 日記チェックサービスのモック
     *
     * @since 0.3.0
     */
    @MockitoBean
    private DiaryCheckService diaryCheckService;

    /**
     * デフォルトコンストラクタ
     *
     * @since 0.3.0
     */
    public DiaryCheckControllerTest() {

        // 処理なし
    }

    /**
     * check のテスト - 正常系
     *
     * @since 0.3.0
     *
     * @throws Exception
     *                   MockMvc 失敗
     */
    @Test
    public void testCheck_normal() throws Exception {

        /* 期待値の定義 */
        final int expectedStatus = 200;

        /* 準備 */
        final DiaryCheckResponse response = new DiaryCheckResponse(1, 2, 1, 1, 1, 100, 1, false,
            List.of(new DiaryCheckIssueTypeDto("TicketStatusNotDone", "チケット状態が済みではない")),
            List.of(), List.of(), List.of(),
            List.of(new DiaryCheckIssueDto("2026年/マラソン日記_2026年01月.xlsx", "2026-01", "1", 2, "TicketStatus", "チケット状態",
                "TicketStatusNotDone", "チケット状態が済みではありません", false)),
            List.of());
        Mockito.when(this.diaryCheckService.check(ArgumentMatchers.anyBoolean(), ArgumentMatchers.any(),
            ArgumentMatchers.any(), ArgumentMatchers.any(), ArgumentMatchers.any(), ArgumentMatchers.any(),
            ArgumentMatchers.any())).thenReturn(response);

        /* テスト対象の実行 */
        final MvcResult testResult = this.mockMvc.perform(MockMvcRequestBuilders.get("/api/diary/check")).andReturn();

        /* 検証の準備 */
        final int    actualStatus  = testResult.getResponse().getStatus();
        final String actualContent = testResult.getResponse().getContentAsString();

        /* 検証の実施 */
        Assertions.assertEquals(expectedStatus, actualStatus, "ステータスが一致しません");
        Assertions.assertTrue(actualContent.contains("\"issueCount\":1"), "issueCount がありません");
        Assertions.assertTrue(actualContent.contains("\"issueType\":\"TicketStatusNotDone\""), "不備の種類がありません");
        Mockito.verify(this.diaryCheckService).check(false, null, null, null, null, null, null);

    }

    /**
     * check のテスト - 正常系:再読込
     *
     * @since 0.3.0
     *
     * @throws Exception
     *                   MockMvc 失敗
     */
    @Test
    public void testCheck_normalRefresh() throws Exception {

        /* 期待値の定義 */
        final int expectedStatus = 200;

        /* 準備 */
        final DiaryCheckResponse response
            = new DiaryCheckResponse(0, 0, 0, 0, 1, 100, 1, false, List.of(), List.of(), List.of(), List.of(), List.of(),
                List.of());
        Mockito.when(this.diaryCheckService.check(true, Integer.valueOf(2026), "2026-01", "StartMissing", "開始",
            Integer.valueOf(2), Integer.valueOf(50))).thenReturn(response);

        /* テスト対象の実行 */
        final MvcResult testResult = this.mockMvc
            .perform(MockMvcRequestBuilders.get("/api/diary/check").param("refresh", "true").param("year", "2026")
                .param("yearMonth", "2026-01").param("issueType", "StartMissing").param("keyword", "開始")
                .param("page", "2").param("pageSize", "50"))
            .andReturn();

        /* 検証の準備 */
        final int actualStatus = testResult.getResponse().getStatus();

        /* 検証の実施 */
        Assertions.assertEquals(expectedStatus, actualStatus, "ステータスが一致しません");
        Mockito.verify(this.diaryCheckService).check(true, Integer.valueOf(2026), "2026-01", "StartMissing", "開始",
            Integer.valueOf(2), Integer.valueOf(50));

    }

}
