package kmg.gr.gr003.marathondiaryexcel.diary.application.logic;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Pattern;

import org.springframework.stereotype.Component;

import kmg.core.infrastructure.type.KmgString;
import kmg.gr.gr003.marathondiaryexcel.diary.application.model.DiaryAnalysisSettingsModel;
import kmg.gr.gr003.marathondiaryexcel.diary.application.model.DiaryRecordChoiceFilterModel;
import kmg.gr.gr003.marathondiaryexcel.diary.application.model.DiaryRecordConditionModel;
import kmg.gr.gr003.marathondiaryexcel.diary.application.model.DiaryRecordRangeModel;
import kmg.gr.gr003.marathondiaryexcel.diary.application.types.DiaryRecordColumnTypes;
import kmg.gr.gr003.marathondiaryexcel.diary.application.types.DiarySortOrderTypes;
import kmg.gr.gr003.marathondiaryexcel.diary.presentation.dto.DiaryRecordChoiceFilterDto;
import kmg.gr.gr003.marathondiaryexcel.diary.presentation.dto.DiaryRecordSearchRequest;
import kmg.gr.gr003.marathondiaryexcel.diary.presentation.model.DiaryRecordPropertiesModel;

/**
 * 日記一覧・分析のリクエストを条件にするロジック
 * <p>
 * 年月範囲、ページ、件数は設定の範囲に収める。読めない値は未指定として扱う。
 * </p>
 *
 * @author KenichiroArai
 *
 * @since 0.2.0
 *
 * @version 0.2.0
 */
@Component
public class DiaryRecordRequestLogic {

    /**
     * キーワードの区切り（半角・全角の空白）
     *
     * @since 0.2.0
     */
    private static final Pattern KEYWORD_SEPARATOR = Pattern.compile("[\\s\u3000]+"); //$NON-NLS-1$

    /**
     * 文字列を日付にする。
     *
     * @since 0.2.0
     *
     * @param text
     *             文字列（yyyy-MM-dd）
     *
     * @return 日付。空や読めないときは {@code null}
     */
    private static LocalDate parseDate(final String text) {

        LocalDate result = null;

        /* 空か */
        if (KmgString.isBlank(text)) {

            // 空の場合

            // 未指定とする
            return result;

        }

        try {

            result = LocalDate.parse(text.strip());

        } catch (@SuppressWarnings("unused") final DateTimeParseException e) {

            // 読めない場合

            // 未指定とする
            result = null;

        }

        return result;

    }

    /**
     * 文字列を年月にする。
     *
     * @since 0.2.0
     *
     * @param text
     *             文字列（yyyy-MM）
     *
     * @return 年月。空や読めないときは {@code null}
     */
    private static YearMonth parseYearMonth(final String text) {

        YearMonth result = null;

        /* 空か */
        if (KmgString.isBlank(text)) {

            // 空の場合

            // 未指定とする
            return result;

        }

        try {

            result = YearMonth.parse(text.strip());

        } catch (@SuppressWarnings("unused") final DateTimeParseException e) {

            // 読めない場合

            // 未指定とする
            result = null;

        }

        return result;

    }

    /**
     * キーワードを空白で分ける。
     *
     * @since 0.2.0
     *
     * @param keyword
     *                キーワード
     *
     * @return キーワード（空は除く）
     */
    private static List<String> splitKeywords(final String keyword) {

        final List<String> result = new ArrayList<>();

        /* 空か */
        if (KmgString.isBlank(keyword)) {

            // 空の場合

            // 条件なしとする
            return result;

        }

        result.addAll(Arrays.asList(DiaryRecordRequestLogic.KEYWORD_SEPARATOR.split(keyword.strip())));
        return result;

    }

    /**
     * 設定
     *
     * @since 0.2.0
     */
    private final DiaryRecordPropertiesModel properties;

    /**
     * コンストラクタ
     *
     * @since 0.2.0
     *
     * @param properties
     *                   設定
     */
    public DiaryRecordRequestLogic(final DiaryRecordPropertiesModel properties) {

        this.properties = properties;

    }

    /**
     * ページを決める。
     *
     * @since 0.2.0
     *
     * @param page
     *                  指定のページ。無いときは {@code null}
     * @param pageCount
     *                  ページ数（1 以上）
     *
     * @return 1 からページ数までのページ
     */
    @SuppressWarnings("static-method")
    public int resolvePage(final Integer page, final int pageCount) {

        final int result;

        /* 指定が無いか、1 より小さいか */
        if ((page == null) || (page.intValue() < 1)) {

            // 無い、または小さい場合

            // 先頭のページにする
            result = 1;

        } else {

            // ある場合

            // ページ数に収める
            result = Math.min(page.intValue(), pageCount);

        }

        return result;

    }

    /**
     * 1 ページの件数を決める。
     *
     * @since 0.2.0
     *
     * @param pageSize
     *                 指定の件数。無いときは {@code null}
     *
     * @return 1 から最大の件数までの件数。指定が無いか 1 より小さいときは既定の件数
     */
    public int resolvePageSize(final Integer pageSize) {

        final int result;

        /* 指定が無いか、1 より小さいか */
        if ((pageSize == null) || (pageSize.intValue() < 1)) {

            // 無い、または小さい場合

            // 既定の件数にする
            result = this.properties.getPageSize();

        } else {

            // ある場合

            // 最大の件数に収める
            result = Math.min(pageSize.intValue(), this.properties.getMaxPageSize());

        }

        return result;

    }

    /**
     * 読み込む年月の範囲を決める。
     * <p>
     * 終了の指定が無いときは最新の年月、開始の指定が無いときは終了から既定の月数とする。開始が終了より後なら入れ替え、最大の月数を超えるときは開始を終了に寄せる。
     * </p>
     *
     * @since 0.2.0
     *
     * @param yearMonths
     *                   ファイルがある年月（昇順）
     * @param fromText
     *                   開始の年月（yyyy-MM）
     * @param toText
     *                   終了の年月（yyyy-MM）
     *
     * @return 範囲。ファイルが無いときは開始と終了が {@code null}
     */
    public DiaryRecordRangeModel resolveRange(final List<YearMonth> yearMonths, final String fromText,
        final String toText) {

        final DiaryRecordRangeModel result;

        /* ファイルが無いか */
        if (yearMonths.isEmpty()) {

            // 無い場合

            // 範囲なしにする
            result = new DiaryRecordRangeModel(null, null);
            return result;

        }

        final YearMonth latest     = yearMonths.get(yearMonths.size() - 1);
        final YearMonth parsedTo   = DiaryRecordRequestLogic.parseYearMonth(toText);
        final YearMonth parsedFrom = DiaryRecordRequestLogic.parseYearMonth(fromText);
        final YearMonth rawTo      = parsedTo == null ? latest : parsedTo;
        final YearMonth rawFrom    = parsedFrom == null
            ? rawTo.minusMonths(this.properties.getDefaultMonthCount() - 1L) : parsedFrom;
        final boolean   reversed   = rawFrom.isAfter(rawTo);
        final YearMonth from       = reversed ? rawTo : rawFrom;
        final YearMonth to         = reversed ? rawFrom : rawTo;
        final YearMonth minFrom    = to.minusMonths(this.properties.getMaxMonthCount() - 1L);
        result = new DiaryRecordRangeModel(from.isBefore(minFrom) ? minFrom : from, to);
        return result;

    }

    /**
     * 分析の設定を返す。
     *
     * @since 0.2.0
     *
     * @return 分析の設定
     */
    public DiaryAnalysisSettingsModel toAnalysisSettings() {

        final DiaryAnalysisSettingsModel result = new DiaryAnalysisSettingsModel(this.properties.getFrequencyTopN(),
            this.properties.getPieMaxSlices(), this.properties.getHistogramBinCount(),
            this.properties.getTopicDelimiter());
        return result;

    }

    /**
     * リクエストを絞り込みと並び替えの条件にする。
     *
     * @since 0.2.0
     *
     * @param request
     *                リクエスト
     *
     * @return 条件
     */
    @SuppressWarnings("static-method")
    public DiaryRecordConditionModel toCondition(final DiaryRecordSearchRequest request) {

        final List<DiaryRecordChoiceFilterModel> choiceFilters = new ArrayList<>();

        for (final DiaryRecordChoiceFilterDto choiceFilter : request.getChoiceFilters()) {

            final DiaryRecordColumnTypes column = DiaryRecordColumnTypes.getEnum(choiceFilter.getColumnKey());

            /* 列が無いか、値が無いか */
            if ((column == DiaryRecordColumnTypes.NONE) || choiceFilter.getValues().isEmpty()) {

                // 無い場合

                // 条件にしない
                continue;

            }

            choiceFilters.add(new DiaryRecordChoiceFilterModel(column, choiceFilter.getValues()));

        }

        final DiaryRecordConditionModel result = new DiaryRecordConditionModel(
            DiaryRecordRequestLogic.parseDate(request.getDateFrom()),
            DiaryRecordRequestLogic.parseDate(request.getDateTo()),
            DiaryRecordRequestLogic.splitKeywords(request.getKeyword()), choiceFilters,
            request.getMinDurationMinutes(), request.getMaxDurationMinutes(),
            DiaryRecordColumnTypes.getEnum(request.getSortColumnKey()),
            DiarySortOrderTypes.getEnum(request.getSortOrderKey()));
        return result;

    }

}
