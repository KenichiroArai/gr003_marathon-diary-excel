package kmg.gr.gr003.marathondiaryexcel.diary.presentation.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import kmg.gr.gr003.marathondiaryexcel.diary.presentation.dto.DiaryAnalysisRequest;
import kmg.gr.gr003.marathondiaryexcel.diary.presentation.dto.DiaryAnalysisResponse;
import kmg.gr.gr003.marathondiaryexcel.diary.presentation.service.DiaryAnalysisService;

/**
 * 日記分析画面のコントローラ
 *
 * @author KenichiroArai
 *
 * @since 0.2.0
 *
 * @version 0.2.0
 */
@RestController
@RequestMapping("/api/diary/analysis")
public class DiaryAnalysisController {

    /**
     * 日記分析サービス
     *
     * @since 0.2.0
     */
    private final DiaryAnalysisService diaryAnalysisService;

    /**
     * コンストラクタ
     *
     * @since 0.2.0
     *
     * @param diaryAnalysisService
     *                             日記分析サービス
     */
    public DiaryAnalysisController(final DiaryAnalysisService diaryAnalysisService) {

        this.diaryAnalysisService = diaryAnalysisService;

    }

    /**
     * 条件に合う日記の行を、列と分析の種類で集計する。
     *
     * @since 0.2.0
     *
     * @param request
     *                リクエスト
     *
     * @return レスポンス
     */
    @PostMapping
    public DiaryAnalysisResponse analyze(@RequestBody final DiaryAnalysisRequest request) {

        final DiaryAnalysisResponse result = this.diaryAnalysisService.analyze(request);
        return result;

    }

}
