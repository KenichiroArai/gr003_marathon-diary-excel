package kmg.gr.gr003.marathondiaryexcel.diary.presentation.service;

import kmg.gr.gr003.marathondiaryexcel.diary.presentation.dto.DiaryAnalysisRequest;
import kmg.gr.gr003.marathondiaryexcel.diary.presentation.dto.DiaryAnalysisResponse;

/**
 * 日記分析サービス
 *
 * @author KenichiroArai
 *
 * @since 0.2.0
 *
 * @version 0.2.0
 */
public interface DiaryAnalysisService {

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
    DiaryAnalysisResponse analyze(DiaryAnalysisRequest request);

}
