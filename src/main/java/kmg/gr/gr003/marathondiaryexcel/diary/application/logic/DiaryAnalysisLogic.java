package kmg.gr.gr003.marathondiaryexcel.diary.application.logic;

import java.util.List;

import kmg.gr.gr003.marathondiaryexcel.diary.application.model.DiaryAnalysisResultModel;
import kmg.gr.gr003.marathondiaryexcel.diary.application.model.DiaryAnalysisSettingsModel;
import kmg.gr.gr003.marathondiaryexcel.diary.application.model.DiaryRecordModel;
import kmg.gr.gr003.marathondiaryexcel.diary.application.types.DiaryAnalysisTypes;
import kmg.gr.gr003.marathondiaryexcel.diary.application.types.DiaryRecordColumnTypes;
import kmg.gr.gr003.marathondiaryexcel.diary.application.types.DiaryTrendGranularityTypes;

/**
 * 日記の行を列と分析の種類ごとに集計するロジック
 *
 * @author KenichiroArai
 *
 * @since 0.2.0
 *
 * @version 0.2.0
 */
public interface DiaryAnalysisLogic {

    /**
     * 集計する。列のデータ型が対応していない分析の種類は呼び出し側で除くこと。
     *
     * @since 0.2.0
     *
     * @param records
     *                     日記の行
     * @param column
     *                     列
     * @param analysisType
     *                     分析の種類
     * @param granularity
     *                     推移の粒度（NONE のときは月）
     * @param listValues
     *                     「リスト」シートにある、この列の値（無いときは空）
     * @param settings
     *                     分析の設定
     *
     * @return 分析の結果
     */
    DiaryAnalysisResultModel analyze(List<DiaryRecordModel> records, DiaryRecordColumnTypes column,
        DiaryAnalysisTypes analysisType, DiaryTrendGranularityTypes granularity, List<String> listValues,
        DiaryAnalysisSettingsModel settings);

}
