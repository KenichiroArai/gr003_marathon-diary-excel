package kmg.gr.gr003.marathondiaryexcel.diary.application.service.impl;

import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import kmg.core.infrastructure.type.KmgString;
import kmg.gr.gr003.marathondiaryexcel.diary.application.logic.DiaryAnalysisLogic;
import kmg.gr.gr003.marathondiaryexcel.diary.application.logic.DiaryRecordQueryLogic;
import kmg.gr.gr003.marathondiaryexcel.diary.application.logic.DiaryRecordRequestLogic;
import kmg.gr.gr003.marathondiaryexcel.diary.application.model.DiaryAnalysisResultModel;
import kmg.gr.gr003.marathondiaryexcel.diary.application.model.DiaryAnalysisRowModel;
import kmg.gr.gr003.marathondiaryexcel.diary.application.model.DiaryAnalysisSeriesModel;
import kmg.gr.gr003.marathondiaryexcel.diary.application.model.DiaryAnalysisSummaryItemModel;
import kmg.gr.gr003.marathondiaryexcel.diary.application.model.DiaryRecordQueryModel;
import kmg.gr.gr003.marathondiaryexcel.diary.application.types.DiaryAnalysisTypes;
import kmg.gr.gr003.marathondiaryexcel.diary.application.types.DiaryChartTypes;
import kmg.gr.gr003.marathondiaryexcel.diary.application.types.DiaryRecordColumnTypes;
import kmg.gr.gr003.marathondiaryexcel.diary.application.types.DiaryTrendGranularityTypes;
import kmg.gr.gr003.marathondiaryexcel.diary.presentation.dto.DiaryAnalysisRequest;
import kmg.gr.gr003.marathondiaryexcel.diary.presentation.dto.DiaryAnalysisResponse;
import kmg.gr.gr003.marathondiaryexcel.diary.presentation.dto.DiaryAnalysisRowDto;
import kmg.gr.gr003.marathondiaryexcel.diary.presentation.dto.DiaryAnalysisSeriesDto;
import kmg.gr.gr003.marathondiaryexcel.diary.presentation.dto.DiaryAnalysisSummaryItemDto;
import kmg.gr.gr003.marathondiaryexcel.diary.presentation.dto.DiaryRecordOptionDto;
import kmg.gr.gr003.marathondiaryexcel.diary.presentation.dto.DiaryTypeErrorDto;
import kmg.gr.gr003.marathondiaryexcel.diary.presentation.service.DiaryAnalysisService;

/**
 * 日記分析サービスの実装
 * <p>
 * 条件は日記一覧と同じ形で受け取り、同じ絞り込みをした行を集計する。ログには件数と経過時間だけを出し、行の値は出さない。
 * </p>
 *
 * @author KenichiroArai
 *
 * @since 0.2.0
 *
 * @version 0.2.0
 */
@Service
public class DiaryAnalysisServiceImpl implements DiaryAnalysisService {

    /**
     * ロガー
     *
     * @since 0.2.0
     */
    private static final Logger LOGGER = LoggerFactory.getLogger(DiaryAnalysisServiceImpl.class);

    /**
     * 推移の粒度を決める。指定が無いときは月とする。
     *
     * @since 0.2.0
     *
     * @param granularityKey
     *                       粒度のキー
     *
     * @return 粒度
     */
    private static DiaryTrendGranularityTypes resolveGranularity(final String granularityKey) {

        final DiaryTrendGranularityTypes result;
        final DiaryTrendGranularityTypes found = DiaryTrendGranularityTypes.getEnum(granularityKey);

        /* 指定が無いか */
        if (found == DiaryTrendGranularityTypes.NONE) {

            // 無い場合

            // 月にする
            result = DiaryTrendGranularityTypes.MONTH;

        } else {

            // ある場合

            // そのまま使う
            result = found;

        }

        return result;

    }

    /**
     * 分析の結果をレスポンス用の部品に変換し、レスポンスを作る。
     *
     * @since 0.2.0
     *
     * @param query
     *                     取り出した結果
     * @param column
     *                     列
     * @param analysisType
     *                     分析の種類
     * @param granularity
     *                     推移の粒度
     * @param analysis
     *                     分析の結果
     * @param errors
     *                     エラー
     *
     * @return レスポンス
     */
    private static DiaryAnalysisResponse toResponse(final DiaryRecordQueryModel query,
        final DiaryRecordColumnTypes column, final DiaryAnalysisTypes analysisType,
        final DiaryTrendGranularityTypes granularity, final DiaryAnalysisResultModel analysis,
        final List<DiaryTypeErrorDto> errors) {

        final List<DiaryAnalysisSummaryItemDto> summary = new ArrayList<>();

        for (final DiaryAnalysisSummaryItemModel item : analysis.getSummary()) {

            summary.add(new DiaryAnalysisSummaryItemDto(item.getLabel(), item.getValue()));

        }

        final List<DiaryAnalysisRowDto> rows = new ArrayList<>();

        for (final DiaryAnalysisRowModel row : analysis.getRows()) {

            rows.add(new DiaryAnalysisRowDto(row.getLabel(), row.getCount(), row.getTotalMinutes(), row.getRatio(),
                row.getInList()));

        }

        final List<DiaryAnalysisSeriesDto> series = new ArrayList<>();

        for (final DiaryAnalysisSeriesModel item : analysis.getSeries()) {

            series.add(new DiaryAnalysisSeriesDto(item.getName(), item.getValues()));

        }

        final DiaryAnalysisResponse result
            = new DiaryAnalysisResponse(DiaryRecordQueryLogic.toYearMonthText(query.getRange().getFrom()),
                DiaryRecordQueryLogic.toYearMonthText(query.getRange().getTo()), query.getFileCount(),
                query.getMatchedRecords().size(), new DiaryRecordOptionDto(column.getKey(), column.getDisplayName()),
                column.getDataType().getKey(),
                new DiaryRecordOptionDto(analysisType.getKey(), analysisType.getDisplayName()),
                new DiaryRecordOptionDto(granularity.getKey(), granularity.getDisplayName()),
                analysis.getChartType().getKey(), summary, rows, series, errors);
        return result;

    }

    /**
     * 条件で行を取り出すロジック
     *
     * @since 0.2.0
     */
    private final DiaryRecordQueryLogic queryLogic;

    /**
     * 分析ロジック
     *
     * @since 0.2.0
     */
    private final DiaryAnalysisLogic analysisLogic;

    /**
     * リクエストを条件にするロジック（分析の設定に使う）
     *
     * @since 0.2.0
     */
    private final DiaryRecordRequestLogic requestLogic;

    /**
     * コンストラクタ
     *
     * @since 0.2.0
     *
     * @param queryLogic
     *                      条件で行を取り出すロジック
     * @param analysisLogic
     *                      分析ロジック
     * @param requestLogic
     *                      リクエストを条件にするロジック
     */
    public DiaryAnalysisServiceImpl(final DiaryRecordQueryLogic queryLogic, final DiaryAnalysisLogic analysisLogic,
        final DiaryRecordRequestLogic requestLogic) {

        this.queryLogic = queryLogic;
        this.analysisLogic = analysisLogic;
        this.requestLogic = requestLogic;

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
    @Override
    public DiaryAnalysisResponse analyze(final DiaryAnalysisRequest request) {

        final long                       startMillis  = System.currentTimeMillis();
        final DiaryRecordQueryModel      query        = this.queryLogic.query(request.getCondition());
        final DiaryRecordColumnTypes     column       = DiaryRecordColumnTypes.getEnum(request.getColumnKey());
        final DiaryAnalysisTypes         analysisType = DiaryAnalysisTypes.getEnum(request.getAnalysisTypeKey());
        final DiaryTrendGranularityTypes granularity  = DiaryAnalysisServiceImpl
            .resolveGranularity(request.getGranularityKey());
        final List<DiaryTypeErrorDto>    errors       = DiaryRecordQueryLogic.toErrorDtos(query.getErrors());
        final DiaryAnalysisResultModel   analysis;

        /* 列のデータ型が分析の種類に対応しているか */
        if (column.getDataType().supports(analysisType)) {

            // 対応している場合

            // 集計する
            analysis = this.analysisLogic.analyze(query.getMatchedRecords(), column, analysisType, granularity,
                DiaryRecordQueryLogic.findListValues(query.getChoiceLists(), column),
                this.requestLogic.toAnalysisSettings());

        } else {

            // 対応していない場合

            // エラーにして空の結果にする
            errors.add(new DiaryTypeErrorDto(KmgString.EMPTY, KmgString.concat("列「", column.getDisplayName(), //$NON-NLS-1$
                "」では「", analysisType.getDisplayName(), "」の分析を使えません"))); //$NON-NLS-1$ //$NON-NLS-2$
            analysis = new DiaryAnalysisResultModel(DiaryChartTypes.NONE, List.of(), List.of(), List.of());

        }

        final DiaryAnalysisResponse result
            = DiaryAnalysisServiceImpl.toResponse(query, column, analysisType, granularity, analysis, errors);

        final long elapsedMillis = System.currentTimeMillis() - startMillis;
        DiaryAnalysisServiceImpl.LOGGER.info("日記分析: column={} type={} matched={} errors={} elapsedMs={}", //$NON-NLS-1$
            column.getKey(), analysisType.getKey(), Integer.valueOf(result.getMatchedCount()),
            Integer.valueOf(result.getErrors().size()), Long.valueOf(elapsedMillis));
        return result;

    }

}
