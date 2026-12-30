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

import kmg.gr.gr003.marathondiaryexcel.diary.presentation.dto.DiaryAnalysisTypeDto;
import kmg.gr.gr003.marathondiaryexcel.diary.presentation.dto.DiaryRecordColumnDto;
import kmg.gr.gr003.marathondiaryexcel.diary.presentation.dto.DiaryRecordMetaResponse;
import kmg.gr.gr003.marathondiaryexcel.diary.presentation.dto.DiaryRecordOptionDto;
import kmg.gr.gr003.marathondiaryexcel.diary.presentation.dto.DiaryRecordSearchRequest;
import kmg.gr.gr003.marathondiaryexcel.diary.presentation.dto.DiaryRecordSearchResponse;
import kmg.gr.gr003.marathondiaryexcel.diary.presentation.dto.DiaryRecordSearchRowDto;
import kmg.gr.gr003.marathondiaryexcel.diary.presentation.dto.DiaryTypeErrorDto;
import kmg.gr.gr003.marathondiaryexcel.diary.presentation.service.DiaryRecordService;

/**
 * {@link DiaryRecordController} のテスト
 *
 * @author KenichiroArai
 *
 * @since 0.2.0
 *
 * @version 0.2.0
 */
@WebMvcTest(DiaryRecordController.class)
@SuppressWarnings({
    "nls",
})
public class DiaryRecordControllerTest {

    /**
     * MockMvc
     *
     * @since 0.2.0
     */
    @Autowired
    private MockMvc mockMvc;

    /**
     * 日記一覧サービスのモック
     *
     * @since 0.2.0
     */
    @MockitoBean
    private DiaryRecordService diaryRecordService;

    /**
     * デフォルトコンストラクタ
     *
     * @since 0.2.0
     */
    public DiaryRecordControllerTest() {

        // 処理なし
    }

    /**
     * getMeta のテスト - 正常系
     *
     * @since 0.2.0
     *
     * @throws Exception
     *                   MockMvc 失敗
     */
    @Test
    public void testGetMeta_normal() throws Exception {

        /* 期待値の定義 */
        final int expectedStatus = 200;

        /* 準備 */
        final DiaryRecordColumnDto    column   = new DiaryRecordColumnDto("Category", "カテゴリ", "Category", true, "List",
            List.of("カテゴリA"), List.of(new DiaryAnalysisTypeDto("Frequency", "値ごとの集計", "詳細", "Pie")));
        final DiaryRecordMetaResponse response = new DiaryRecordMetaResponse(List.of("2026-01"), "2026-01", "2026-01",
            1, 12, 50, 200, 1, 3, List.of(column), List.of(new DiaryRecordOptionDto("Month", "月")),
            List.of(new DiaryTypeErrorDto("b.xlsx", "読めない")));
        Mockito.when(this.diaryRecordService.getMeta("2026-01", null)).thenReturn(response);

        /* テスト対象の実行 */
        final MvcResult testResult = this.mockMvc
            .perform(MockMvcRequestBuilders.get("/api/diary/records/meta").param("fromYearMonth", "2026-01"))
            .andReturn();

        /* 検証の準備 */
        final int    actualStatus  = testResult.getResponse().getStatus();
        final String actualContent = testResult.getResponse().getContentAsString();

        /* 検証の実施 */
        Assertions.assertEquals(expectedStatus, actualStatus, "ステータスが一致しません");
        Assertions.assertTrue(actualContent.contains("\"yearMonths\":[\"2026-01\"]"), "年月がありません");
        Assertions.assertTrue(actualContent.contains("\"recordCount\":3"), "件数がありません");
        Assertions.assertTrue(actualContent.contains("\"choiceSource\":\"List\""), "選択肢の出どころがありません");
        Assertions.assertTrue(actualContent.contains("\"keywordTarget\":true"), "キーワードの対象がありません");
        Assertions.assertTrue(actualContent.contains("\"chartType\":\"Pie\""), "グラフの種類がありません");
        Assertions.assertTrue(actualContent.contains("\"granularities\":[{\"key\":\"Month\""), "粒度がありません");

    }

    /**
     * search のテスト - 正常系:条件を全て指定
     *
     * @since 0.2.0
     *
     * @throws Exception
     *                   MockMvc 失敗
     */
    @Test
    public void testSearch_normal() throws Exception {

        /* 期待値の定義 */
        final int expectedStatus = 200;

        /* 準備 */
        final DiaryRecordSearchResponse response
            = new DiaryRecordSearchResponse("2026-01", "2026-01", 1, 3, 1, 30L, 1, 50, 1, List.of("Date"),
                List.of(new DiaryRecordSearchRowDto("a.xlsx", "1", 2, List.of("2026-01-01"))), List.of());
        Mockito.when(this.diaryRecordService.search(ArgumentMatchers.any())).thenReturn(response);
        final String body = """
            {"fromYearMonth":"2025-12","toYearMonth":"2026-01","dateFrom":"2026-01-01","dateTo":"2026-01-31",
             "keyword":"作業X","choiceFilters":[{"columnKey":"Category","values":["カテゴリA"]},{"columnKey":"TicketStatus"}],
             "minDurationMinutes":10,"maxDurationMinutes":120,"sortColumnKey":"Duration","sortOrderKey":"Desc",
             "page":2,"pageSize":20}
            """;

        /* テスト対象の実行 */
        final MvcResult testResult = this.mockMvc.perform(MockMvcRequestBuilders.post("/api/diary/records/search")
            .contentType(MediaType.APPLICATION_JSON).content(body)).andReturn();

        /* 検証の準備 */
        final int                                      actualStatus  = testResult.getResponse().getStatus();
        final String                                   actualContent = testResult.getResponse().getContentAsString();
        final ArgumentCaptor<DiaryRecordSearchRequest> captor        = ArgumentCaptor
            .forClass(DiaryRecordSearchRequest.class);
        Mockito.verify(this.diaryRecordService).search(captor.capture());
        final DiaryRecordSearchRequest actualRequest = captor.getValue();

        /* 検証の実施 */
        Assertions.assertEquals(expectedStatus, actualStatus, "ステータスが一致しません");
        Assertions.assertTrue(actualContent.contains("\"totalDurationMinutes\":30"), "合計時間がありません");
        Assertions.assertTrue(actualContent.contains("\"relativePath\":\"a.xlsx\""), "行がありません");
        Assertions.assertTrue(actualContent.contains("\"columnKeys\":[\"Date\"]"), "列のキーがありません");
        Assertions.assertEquals("2025-12", actualRequest.getFromYearMonth());
        Assertions.assertEquals("2026-01", actualRequest.getToYearMonth());
        Assertions.assertEquals("2026-01-01", actualRequest.getDateFrom());
        Assertions.assertEquals("2026-01-31", actualRequest.getDateTo());
        Assertions.assertEquals("作業X", actualRequest.getKeyword());
        Assertions.assertEquals(2, actualRequest.getChoiceFilters().size());
        Assertions.assertEquals("Category", actualRequest.getChoiceFilters().get(0).getColumnKey());
        Assertions.assertEquals(List.of("カテゴリA"), actualRequest.getChoiceFilters().get(0).getValues());
        Assertions.assertEquals(List.of(), actualRequest.getChoiceFilters().get(1).getValues(), "値の無い条件は空");
        Assertions.assertEquals(Long.valueOf(10L), actualRequest.getMinDurationMinutes());
        Assertions.assertEquals(Long.valueOf(120L), actualRequest.getMaxDurationMinutes());
        Assertions.assertEquals("Duration", actualRequest.getSortColumnKey());
        Assertions.assertEquals("Desc", actualRequest.getSortOrderKey());
        Assertions.assertEquals(Integer.valueOf(2), actualRequest.getPage());
        Assertions.assertEquals(Integer.valueOf(20), actualRequest.getPageSize());

    }

    /**
     * search のテスト - 準正常系:空の条件
     *
     * @since 0.2.0
     *
     * @throws Exception
     *                   MockMvc 失敗
     */
    @Test
    public void testSearch_semiEmptyBody() throws Exception {

        /* 期待値の定義 */
        final int expectedStatus = 200;

        /* 準備 */
        final DiaryRecordSearchResponse response
            = new DiaryRecordSearchResponse("", "", 0, 0, 0, 0L, 1, 50, 1, List.of(), List.of(), List.of());
        Mockito.when(this.diaryRecordService.search(ArgumentMatchers.any())).thenReturn(response);

        /* テスト対象の実行 */
        final MvcResult testResult = this.mockMvc.perform(MockMvcRequestBuilders.post("/api/diary/records/search")
            .contentType(MediaType.APPLICATION_JSON).content("{}")).andReturn();

        /* 検証の準備 */
        final int                                      actualStatus = testResult.getResponse().getStatus();
        final ArgumentCaptor<DiaryRecordSearchRequest> captor       = ArgumentCaptor
            .forClass(DiaryRecordSearchRequest.class);
        Mockito.verify(this.diaryRecordService).search(captor.capture());

        /* 検証の実施 */
        Assertions.assertEquals(expectedStatus, actualStatus, "ステータスが一致しません");
        Assertions.assertEquals(List.of(), captor.getValue().getChoiceFilters());
        Assertions.assertNull(captor.getValue().getPage());

    }

}
