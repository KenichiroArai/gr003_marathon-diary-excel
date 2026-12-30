package kmg.gr.gr003.marathondiaryexcel.diary.presentation.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import kmg.gr.gr003.marathondiaryexcel.diary.presentation.dto.DiaryRecordMetaResponse;
import kmg.gr.gr003.marathondiaryexcel.diary.presentation.dto.DiaryRecordSearchRequest;
import kmg.gr.gr003.marathondiaryexcel.diary.presentation.dto.DiaryRecordSearchResponse;
import kmg.gr.gr003.marathondiaryexcel.diary.presentation.service.DiaryRecordService;

/**
 * 日記一覧画面のコントローラ
 *
 * @author KenichiroArai
 *
 * @since 0.2.0
 *
 * @version 0.2.0
 */
@RestController
@RequestMapping("/api/diary/records")
public class DiaryRecordController {

    /**
     * 日記一覧サービス
     *
     * @since 0.2.0
     */
    private final DiaryRecordService diaryRecordService;

    /**
     * コンストラクタ
     *
     * @since 0.2.0
     *
     * @param diaryRecordService
     *                           日記一覧サービス
     */
    public DiaryRecordController(final DiaryRecordService diaryRecordService) {

        this.diaryRecordService = diaryRecordService;

    }

    /**
     * 日記一覧・分析の画面で使う情報（年月、列、選択肢、既定値）を返す。
     *
     * @since 0.2.0
     *
     * @param fromYearMonth
     *                      開始の年月（yyyy-MM）。無いときは既定値
     * @param toYearMonth
     *                      終了の年月（yyyy-MM）。無いときは既定値
     *
     * @return レスポンス
     */
    @GetMapping("/meta")
    public DiaryRecordMetaResponse getMeta(@RequestParam(required = false) final String fromYearMonth,
        @RequestParam(required = false) final String toYearMonth) {

        final DiaryRecordMetaResponse result = this.diaryRecordService.getMeta(fromYearMonth, toYearMonth);
        return result;

    }

    /**
     * 条件で日記の行を検索する。
     *
     * @since 0.2.0
     *
     * @param request
     *                リクエスト
     *
     * @return レスポンス
     */
    @PostMapping("/search")
    public DiaryRecordSearchResponse search(@RequestBody final DiaryRecordSearchRequest request) {

        final DiaryRecordSearchResponse result = this.diaryRecordService.search(request);
        return result;

    }

}
