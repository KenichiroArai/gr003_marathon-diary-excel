package kmg.gr.gr003.marathondiaryexcel.diary.presentation.service;

import kmg.gr.gr003.marathondiaryexcel.diary.presentation.dto.DiaryCheckResponse;

/**
 * 日記チェックサービス
 *
 * @author KenichiroArai
 *
 * @since 0.3.0
 *
 * @version 0.3.0
 */
public interface DiaryCheckService {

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
     *                    ページ（1 始まり）。無いときは 1
     * @param pageSize
     *                    1 ページの件数。無いときは 100
     *
     * @return レスポンス
     */
    DiaryCheckResponse check(boolean refresh, Integer year, String yearMonth, String issueType, String keyword,
        Integer page, Integer pageSize);

}
