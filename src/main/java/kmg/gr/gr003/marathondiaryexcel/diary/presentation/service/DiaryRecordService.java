package kmg.gr.gr003.marathondiaryexcel.diary.presentation.service;

import kmg.gr.gr003.marathondiaryexcel.diary.presentation.dto.DiaryRecordMetaResponse;
import kmg.gr.gr003.marathondiaryexcel.diary.presentation.dto.DiaryRecordSearchRequest;
import kmg.gr.gr003.marathondiaryexcel.diary.presentation.dto.DiaryRecordSearchResponse;

/**
 * 日記一覧サービス
 *
 * @author KenichiroArai
 *
 * @since 0.2.0
 *
 * @version 0.2.0
 */
public interface DiaryRecordService {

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
    DiaryRecordMetaResponse getMeta(String fromYearMonth, String toYearMonth);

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
    DiaryRecordSearchResponse search(DiaryRecordSearchRequest request);

}
