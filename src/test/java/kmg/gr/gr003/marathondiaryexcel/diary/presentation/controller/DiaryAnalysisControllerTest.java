package kmg.gr.gr003.marathondiaryexcel.diary.presentation.controller;

import java.util.List;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.ArgumentMatchers;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import kmg.gr.gr003.marathondiaryexcel.diary.presentation.dto.DiaryAnalysisRequest;
import kmg.gr.gr003.marathondiaryexcel.diary.presentation.dto.DiaryAnalysisResponse;
import kmg.gr.gr003.marathondiaryexcel.diary.presentation.dto.DiaryAnalysisRowDto;
import kmg.gr.gr003.marathondiaryexcel.diary.presentation.dto.DiaryAnalysisSeriesDto;
import kmg.gr.gr003.marathondiaryexcel.diary.presentation.dto.DiaryAnalysisSummaryItemDto;
import kmg.gr.gr003.marathondiaryexcel.diary.presentation.dto.DiaryRecordOptionDto;
import kmg.gr.gr003.marathondiaryexcel.diary.presentation.service.DiaryAnalysisService;

/**
 * {@link DiaryAnalysisController} のテスト
 *
 * @author KenichiroArai
 *
 * @since 0.2.0
 *
 * @version 0.2.0
 */
@WebMvcTest(DiaryAnalysisController.class)
@SuppressWarnings({
    "nls",
})
public class DiaryAnalysisControllerTest {

    /**
     * MockMvc
     *
     * @since 0.2.0
     */
    @Autowired
    private MockMvc mockMvc;

    /**
     * 日記分析サービスのモック
     *
     * @since 0.2.0
     */
    @MockitoBean
    private DiaryAnalysisService diaryAnalysisService;

    /**
     * デフォルトコンストラクタ
     *
     * @since 0.2.0
     */
    public DiaryAnalysisControllerTest() {

        // 処理なし
    }

    /**
     * analyze のテスト - 正常系
     *
     * @since 0.2.0
     *
     * @throws Exception
     *                   MockMvc 失敗
     */
    @Test
    public void testAnalyze_normal() throws Exception {

        /* 期待値の定義 */
        final int expectedStatus = 200;

        /* 準備 */
        final DiaryAnalysisResponse response = new DiaryAnalysisResponse("2026-01", "2026-01", 1, 2,
            new DiaryRecordOptionDto("Category", "カテゴリ"), "Category", new DiaryRecordOptionDto("Frequency", "値ごとの集計"),
            new DiaryRecordOptionDto("Month", "月"), "Pie", List.of(new DiaryAnalysisSummaryItemDto("件数", "2")),
            List.of(new DiaryAnalysisRowDto("カテゴリA", 2L, 90L, 1d, Boolean.TRUE)),
            List.of(new DiaryAnalysisSeriesDto("カテゴリA", List.of(90L))), List.of());
        Mockito.when(this.diaryAnalysisService.analyze(ArgumentMatchers.any())).thenReturn(response);
        final String body = """
            {"condition":{"fromYearMonth":"2026-01","keyword":"作業X"},
             "columnKey":"Category","analysisTypeKey":"Frequency","granularityKey":"Month"}
            """;

        /* テスト対象の実行 */
        final MvcResult testResult = this.mockMvc.perform(
            MockMvcRequestBuilders.post("/api/diary/analysis").contentType(MediaType.APPLICATION_JSON).content(body))
            .andReturn();

        /* 検証の準備 */
        final int                                  actualStatus  = testResult.getResponse().getStatus();
        final String                               actualContent = testResult.getResponse().getContentAsString();
        final ArgumentCaptor<DiaryAnalysisRequest> captor        = ArgumentCaptor.forClass(DiaryAnalysisRequest.class);
        Mockito.verify(this.diaryAnalysisService).analyze(captor.capture());
        final DiaryAnalysisRequest actualRequest = captor.getValue();

        /* 検証の実施 */
        Assertions.assertEquals(expectedStatus, actualStatus, "ステータスが一致しません");
        Assertions.assertTrue(actualContent.contains("\"chartType\":\"Pie\""), "グラフの種類がありません");
        Assertions.assertTrue(actualContent.contains("\"inList\":true"), "リストの値かの印がありません");
        Assertions.assertTrue(actualContent.contains("\"values\":[90]"), "系列の値がありません");
        Assertions.assertTrue(actualContent.contains("\"summary\":[{\"label\":\"件数\",\"value\":\"2\"}]"), "要約がありません");
        Assertions.assertEquals("Category", actualRequest.getColumnKey());
        Assertions.assertEquals("Frequency", actualRequest.getAnalysisTypeKey());
        Assertions.assertEquals("Month", actualRequest.getGranularityKey());
        Assertions.assertEquals("2026-01", actualRequest.getCondition().getFromYearMonth());
        Assertions.assertEquals("作業X", actualRequest.getCondition().getKeyword());

    }

    /**
     * analyze のテスト - 準正常系:条件なし
     *
     * @since 0.2.0
     *
     * @throws Exception
     *                   MockMvc 失敗
     */
    @Test
    public void testAnalyze_semiNoCondition() throws Exception {

        /* 期待値の定義 */
        final int expectedStatus = 200;

        /* 準備 */
        final DiaryAnalysisResponse response = new DiaryAnalysisResponse("", "", 0, 0,
            new DiaryRecordOptionDto("None", "指定無し"), "None", new DiaryRecordOptionDto("None", "指定無し"),
            new DiaryRecordOptionDto("Month", "月"), "None", List.of(), List.of(), List.of(), List.of());
        Mockito.when(this.diaryAnalysisService.analyze(ArgumentMatchers.any())).thenReturn(response);

        /* テスト対象の実行 */
        final MvcResult testResult = this.mockMvc.perform(
            MockMvcRequestBuilders.post("/api/diary/analysis").contentType(MediaType.APPLICATION_JSON).content("{}"))
            .andReturn();

        /* 検証の準備 */
        final int                                  actualStatus = testResult.getResponse().getStatus();
        final ArgumentCaptor<DiaryAnalysisRequest> captor       = ArgumentCaptor.forClass(DiaryAnalysisRequest.class);
        Mockito.verify(this.diaryAnalysisService).analyze(captor.capture());

        /* 検証の実施 */
        Assertions.assertEquals(expectedStatus, actualStatus, "ステータスが一致しません");
        Assertions.assertNotNull(captor.getValue().getCondition(), "条件なしは空の条件にする");
        Assertions.assertNull(captor.getValue().getCondition().getFromYearMonth());

    }

}
