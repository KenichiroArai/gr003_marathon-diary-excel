package kmg.gr.gr003.marathondiaryexcel.diary.presentation.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import kmg.gr.gr003.marathondiaryexcel.diary.presentation.dto.DiaryCheckResponse;
import kmg.gr.gr003.marathondiaryexcel.diary.presentation.service.DiaryCheckService;

/**
 * 日記チェック画面のコントローラ
 *
 * @author KenichiroArai
 *
 * @since 0.3.0
 *
 * @version 0.3.0
 */
@RestController
@RequestMapping("/api/diary/check")
public class DiaryCheckController {

    /**
     * 日記チェックサービス
     *
     * @since 0.3.0
     */
    private final DiaryCheckService diaryCheckService;

    /**
     * コンストラクタ
     *
     * @since 0.3.0
     *
     * @param diaryCheckService
     *                          日記チェックサービス
     */
    public DiaryCheckController(final DiaryCheckService diaryCheckService) {

        this.diaryCheckService = diaryCheckService;

    }

    /**
     * 全期間の日記 Excel の不足と不整合を返す。
     *
     * @since 0.3.0
     *
     * @param refresh
     *                    キャッシュを捨てて読み直すか
     * @param year
     *                    西暦。空ならすべて
     * @param yearMonth
     *                    年月。空ならすべて。年と両方あるときは年月を優先する
     * @param issueType
     *                    不備の種類。空ならすべて
     * @param keyword
     *                    一覧の検索語。空なら検索しない
     * @param page
     *                    ページ（1 始まり）
     * @param pageSize
     *                    1 ページの件数
     *
     * @return レスポンス
     */
    @GetMapping
    public DiaryCheckResponse check(@RequestParam(defaultValue = "false") final boolean refresh,
        @RequestParam(required = false) final Integer year, @RequestParam(required = false) final String yearMonth,
        @RequestParam(required = false) final String issueType, @RequestParam(required = false) final String keyword,
        @RequestParam(required = false) final Integer page, @RequestParam(required = false) final Integer pageSize) {

        final DiaryCheckResponse result
            = this.diaryCheckService.check(refresh, year, yearMonth, issueType, keyword, page, pageSize);
        return result;

    }

}
