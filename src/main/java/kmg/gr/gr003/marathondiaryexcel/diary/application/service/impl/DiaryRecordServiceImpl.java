package kmg.gr.gr003.marathondiaryexcel.diary.application.service.impl;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import kmg.gr.gr003.marathondiaryexcel.diary.application.logic.DiaryRecordFilterLogic;
import kmg.gr.gr003.marathondiaryexcel.diary.application.logic.DiaryRecordFormatLogic;
import kmg.gr.gr003.marathondiaryexcel.diary.application.logic.DiaryRecordQueryLogic;
import kmg.gr.gr003.marathondiaryexcel.diary.application.logic.DiaryRecordRequestLogic;
import kmg.gr.gr003.marathondiaryexcel.diary.application.model.DiaryRecordModel;
import kmg.gr.gr003.marathondiaryexcel.diary.application.model.DiaryRecordQueryModel;
import kmg.gr.gr003.marathondiaryexcel.diary.application.types.DiaryAnalysisTypes;
import kmg.gr.gr003.marathondiaryexcel.diary.application.types.DiaryChoiceSourceTypes;
import kmg.gr.gr003.marathondiaryexcel.diary.application.types.DiaryRecordColumnTypes;
import kmg.gr.gr003.marathondiaryexcel.diary.application.types.DiaryTrendGranularityTypes;
import kmg.gr.gr003.marathondiaryexcel.diary.presentation.dto.DiaryAnalysisTypeDto;
import kmg.gr.gr003.marathondiaryexcel.diary.presentation.dto.DiaryRecordColumnDto;
import kmg.gr.gr003.marathondiaryexcel.diary.presentation.dto.DiaryRecordMetaResponse;
import kmg.gr.gr003.marathondiaryexcel.diary.presentation.dto.DiaryRecordOptionDto;
import kmg.gr.gr003.marathondiaryexcel.diary.presentation.dto.DiaryRecordSearchRequest;
import kmg.gr.gr003.marathondiaryexcel.diary.presentation.dto.DiaryRecordSearchResponse;
import kmg.gr.gr003.marathondiaryexcel.diary.presentation.dto.DiaryRecordSearchRowDto;
import kmg.gr.gr003.marathondiaryexcel.diary.presentation.model.DiaryRecordPropertiesModel;
import kmg.gr.gr003.marathondiaryexcel.diary.presentation.service.DiaryRecordService;

/**
 * 日記一覧サービスの実装
 * <p>
 * ログには件数と経過時間だけを出し、行の値は出さない。
 * </p>
 *
 * @author KenichiroArai
 *
 * @since 0.2.0
 *
 * @version 0.2.0
 */
@Service
public class DiaryRecordServiceImpl implements DiaryRecordService {

    /**
     * ロガー
     *
     * @since 0.2.0
     */
    private static final Logger LOGGER = LoggerFactory.getLogger(DiaryRecordServiceImpl.class);

    /**
     * 一覧に出す列（NONE 以外）
     *
     * @since 0.2.0
     */
    private static final List<DiaryRecordColumnTypes> COLUMNS = List.of(DiaryRecordColumnTypes.values()).stream()
        .filter(column -> column != DiaryRecordColumnTypes.NONE).toList();

    /**
     * 列の分析の種類をレスポンス用に変換する。
     *
     * @since 0.2.0
     *
     * @param column
     *               列
     *
     * @return 分析の種類
     */
    private static List<DiaryAnalysisTypeDto> toAnalysisTypeDtos(final DiaryRecordColumnTypes column) {

        final List<DiaryAnalysisTypeDto> result = new ArrayList<>();

        for (final DiaryAnalysisTypes analysisType : column.getDataType().getAnalysisTypes()) {

            result.add(new DiaryAnalysisTypeDto(analysisType.getKey(), analysisType.getDisplayName(),
                analysisType.getDetail(), analysisType.getChartType().getKey()));

        }

        return result;

    }

    /**
     * 推移の粒度の選択肢を返す。
     *
     * @since 0.2.0
     *
     * @return 粒度の選択肢（NONE 以外）
     */
    private static List<DiaryRecordOptionDto> toGranularityDtos() {

        final List<DiaryRecordOptionDto> result = new ArrayList<>();

        for (final DiaryTrendGranularityTypes granularity : DiaryTrendGranularityTypes.values()) {

            /* 指定無しか */
            if (granularity == DiaryTrendGranularityTypes.NONE) {

                // 指定無しの場合

                // 選択肢にしない
                continue;

            }

            result.add(new DiaryRecordOptionDto(granularity.getKey(), granularity.getDisplayName()));

        }

        return result;

    }

    /**
     * 一覧・分析の設定
     *
     * @since 0.2.0
     */
    private final DiaryRecordPropertiesModel recordProperties;

    /**
     * 条件で行を取り出すロジック
     *
     * @since 0.2.0
     */
    private final DiaryRecordQueryLogic queryLogic;

    /**
     * 絞り込みロジック（値の収集に使う）
     *
     * @since 0.2.0
     */
    private final DiaryRecordFilterLogic filterLogic;

    /**
     * 表示用の値にするロジック
     *
     * @since 0.2.0
     */
    private final DiaryRecordFormatLogic formatLogic;

    /**
     * リクエストを条件にするロジック
     *
     * @since 0.2.0
     */
    private final DiaryRecordRequestLogic requestLogic;

    /**
     * コンストラクタ
     *
     * @since 0.2.0
     *
     * @param recordProperties
     *                         一覧・分析の設定
     * @param queryLogic
     *                         条件で行を取り出すロジック
     * @param filterLogic
     *                         絞り込みロジック
     * @param formatLogic
     *                         表示用の値にするロジック
     * @param requestLogic
     *                         リクエストを条件にするロジック
     */
    public DiaryRecordServiceImpl(final DiaryRecordPropertiesModel recordProperties,
        final DiaryRecordQueryLogic queryLogic, final DiaryRecordFilterLogic filterLogic,
        final DiaryRecordFormatLogic formatLogic, final DiaryRecordRequestLogic requestLogic) {

        this.recordProperties = recordProperties;
        this.queryLogic = queryLogic;
        this.filterLogic = filterLogic;
        this.formatLogic = formatLogic;
        this.requestLogic = requestLogic;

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
    @Override
    public DiaryRecordMetaResponse getMeta(final String fromYearMonth, final String toYearMonth) {

        final long                       startMillis = System.currentTimeMillis();
        final DiaryRecordSearchRequest   request     = new DiaryRecordSearchRequest(fromYearMonth, toYearMonth, null,
            null, null, null, null, null, null, null, null, null);
        final DiaryRecordQueryModel      query       = this.queryLogic.query(request);
        final List<DiaryRecordColumnDto> columns     = new ArrayList<>();

        for (final DiaryRecordColumnTypes column : DiaryRecordServiceImpl.COLUMNS) {

            columns.add(this.toColumnDto(column, query));

        }

        final List<String>            yearMonths = query.getYearMonths().stream().map(Object::toString).toList();
        final DiaryRecordMetaResponse result     = new DiaryRecordMetaResponse(yearMonths,
            DiaryRecordQueryLogic.toYearMonthText(query.getRange().getFrom()),
            DiaryRecordQueryLogic.toYearMonthText(query.getRange().getTo()),
            this.recordProperties.getDefaultMonthCount(), this.recordProperties.getMaxMonthCount(),
            this.recordProperties.getPageSize(), this.recordProperties.getMaxPageSize(), query.getFileCount(),
            query.getLoadedRecords().size(), columns, DiaryRecordServiceImpl.toGranularityDtos(),
            DiaryRecordQueryLogic.toErrorDtos(query.getErrors()));

        final long elapsedMillis = System.currentTimeMillis() - startMillis;
        DiaryRecordServiceImpl.LOGGER.info("日記一覧の情報: files={} records={} errors={} elapsedMs={}", //$NON-NLS-1$
            Integer.valueOf(result.getFileCount()), Integer.valueOf(result.getRecordCount()),
            Integer.valueOf(result.getErrors().size()), Long.valueOf(elapsedMillis));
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
    @Override
    public DiaryRecordSearchResponse search(final DiaryRecordSearchRequest request) {

        final long                          startMillis = System.currentTimeMillis();
        final DiaryRecordQueryModel         query       = this.queryLogic.query(request);
        final List<DiaryRecordModel>        matched     = query.getMatchedRecords();
        final int                           pageSize    = this.requestLogic.resolvePageSize(request.getPageSize());
        final int                           pageCount   = Math.max(1, Math.ceilDiv(matched.size(), pageSize));
        final int                           page        = this.requestLogic.resolvePage(request.getPage(), pageCount);
        final int                           fromIndex   = (page - 1) * pageSize;
        final int                           toIndex     = Math.min(fromIndex + pageSize, matched.size());
        final List<DiaryRecordSearchRowDto> rows        = new ArrayList<>();

        for (final DiaryRecordModel record : matched.subList(fromIndex, toIndex)) {

            final List<String> values = new ArrayList<>();

            for (final DiaryRecordColumnTypes column : DiaryRecordServiceImpl.COLUMNS) {

                values.add(this.formatLogic.formatValue(record, column));

            }

            rows.add(new DiaryRecordSearchRowDto(record.getRelativePath(), record.getSheetName(), record.getRowNumber(),
                values));

        }

        final long                      totalMinutes = matched.stream()
            .mapToLong(record -> record.getNumericValue(DiaryRecordColumnTypes.DURATION) == null ? 0L
                : record.getNumericValue(DiaryRecordColumnTypes.DURATION))
            .sum();
        final List<String>              columnKeys   = DiaryRecordServiceImpl.COLUMNS.stream()
            .map(DiaryRecordColumnTypes::getKey).toList();
        final DiaryRecordSearchResponse result       = new DiaryRecordSearchResponse(
            DiaryRecordQueryLogic.toYearMonthText(query.getRange().getFrom()),
            DiaryRecordQueryLogic.toYearMonthText(query.getRange().getTo()), query.getFileCount(),
            query.getLoadedRecords().size(), matched.size(), totalMinutes, page, pageSize, pageCount, columnKeys, rows,
            DiaryRecordQueryLogic.toErrorDtos(query.getErrors()));

        final long elapsedMillis = System.currentTimeMillis() - startMillis;
        DiaryRecordServiceImpl.LOGGER.info("日記一覧の検索: files={} loaded={} matched={} errors={} elapsedMs={}", //$NON-NLS-1$
            Integer.valueOf(result.getFileCount()), Integer.valueOf(result.getLoadedCount()),
            Integer.valueOf(result.getMatchedCount()), Integer.valueOf(result.getErrors().size()),
            Long.valueOf(elapsedMillis));
        return result;

    }

    /**
     * 列をレスポンス用に変換する。
     * <p>
     * 見出しが同じ「リスト」シートの列があれば、その値にデータにだけある値を足して選択肢にする。無ければ、データの値を選択肢にする列だけデータの値を選択肢にする。
     * </p>
     *
     * @since 0.2.0
     *
     * @param column
     *               列
     * @param query
     *               取り出した結果
     *
     * @return 列
     */
    private DiaryRecordColumnDto toColumnDto(final DiaryRecordColumnTypes column, final DiaryRecordQueryModel query) {

        final List<String>           listValues = DiaryRecordQueryLogic.findListValues(query.getChoiceLists(), column);
        final DiaryChoiceSourceTypes source;
        final List<String>           choices;

        /* 「リスト」シートに同じ見出しがあるか */
        if (!listValues.isEmpty()) {

            // ある場合

            // リストの値の後ろに、データにだけある値を足す
            final Set<String> merged = new LinkedHashSet<>(listValues);
            merged.addAll(this.filterLogic.collectValues(query.getLoadedRecords(), column));
            source = DiaryChoiceSourceTypes.LIST;
            choices = new ArrayList<>(merged);

        } else if (column.isDataChoice()) {

            // 無く、データの値を選択肢にする列の場合

            // データの値を選択肢にする
            source = DiaryChoiceSourceTypes.DATA;
            choices = this.filterLogic.collectValues(query.getLoadedRecords(), column);

        } else {

            // それ以外の場合

            // 選択肢なしにする
            source = DiaryChoiceSourceTypes.NONE;
            choices = List.of();

        }

        final DiaryRecordColumnDto result
            = new DiaryRecordColumnDto(column.getKey(), column.getLabel(), column.getDataType().getKey(),
                column.isKeywordTarget(), source.getKey(), choices, DiaryRecordServiceImpl.toAnalysisTypeDtos(column));
        return result;

    }

}
