package kmg.gr.gr003.marathondiaryexcel.diary.presentation.service;

import kmg.gr.gr003.marathondiaryexcel.diary.presentation.dto.DiaryFormatAlignRequest;
import kmg.gr.gr003.marathondiaryexcel.diary.presentation.dto.DiaryFormatAlignResponse;
import kmg.gr.gr003.marathondiaryexcel.diary.presentation.dto.DiaryFormatBackupResponse;

/**
 * フォーマット揃えサービス
 *
 * @author KenichiroArai
 *
 * @since 0.1.0
 *
 * @version 0.1.0
 */
public interface DiaryFormatService {

    /**
     * 日記 Excel を基準タイプのヘッダへ揃える。原本は書き換える。
     *
     * @since 0.1.0
     *
     * @param request
     *                リクエスト
     *
     * @return レスポンス
     */
    DiaryFormatAlignResponse apply(DiaryFormatAlignRequest request);

    /**
     * ルート一式をバックアップする。
     *
     * @since 0.1.0
     *
     * @return レスポンス
     */
    DiaryFormatBackupResponse backup();

    /**
     * 日記 Excel を基準タイプのヘッダへ揃える予定を返す。原本は書き換えない。
     *
     * @since 0.1.0
     *
     * @param request
     *                リクエスト
     *
     * @return レスポンス
     */
    DiaryFormatAlignResponse plan(DiaryFormatAlignRequest request);

}
