package kmg.gr.gr003.marathondiaryexcel.diary.presentation.dto;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * 日記一覧の検索条件のリクエスト（分析の条件にも使う）
 * <p>
 * 未指定の項目は {@code null} とし、サーバーで既定値を決める。
 * </p>
 *
 * @author KenichiroArai
 *
 * @since 0.2.0
 *
 * @version 0.2.0
 */
public class DiaryRecordSearchRequest {

    /**
     * 開始の年月（yyyy-MM）
     *
     * @since 0.2.0
     */
    private final String fromYearMonth;

    /**
     * 終了の年月（yyyy-MM）
     *
     * @since 0.2.0
     */
    private final String toYearMonth;

    /**
     * 日付の下限（yyyy-MM-dd）
     *
     * @since 0.2.0
     */
    private final String dateFrom;

    /**
     * 日付の上限（yyyy-MM-dd）
     *
     * @since 0.2.0
     */
    private final String dateTo;

    /**
     * キーワード（空白区切りで全てを含む）
     *
     * @since 0.2.0
     */
    private final String keyword;

    /**
     * 選択肢による絞り込み
     *
     * @since 0.2.0
     */
    private final List<DiaryRecordChoiceFilterDto> choiceFilters;

    /**
     * 時間（分）の下限
     *
     * @since 0.2.0
     */
    private final Long minDurationMinutes;

    /**
     * 時間（分）の上限
     *
     * @since 0.2.0
     */
    private final Long maxDurationMinutes;

    /**
     * 並び替えの列のキー
     *
     * @since 0.2.0
     */
    private final String sortColumnKey;

    /**
     * 並び順のキー
     *
     * @since 0.2.0
     */
    private final String sortOrderKey;

    /**
     * ページ（1 始まり）
     *
     * @since 0.2.0
     */
    private final Integer page;

    /**
     * 1 ページの件数
     *
     * @since 0.2.0
     */
    private final Integer pageSize;

    /**
     * コンストラクタ
     *
     * @since 0.2.0
     *
     * @param fromYearMonth
     *                           開始の年月（yyyy-MM）
     * @param toYearMonth
     *                           終了の年月（yyyy-MM）
     * @param dateFrom
     *                           日付の下限（yyyy-MM-dd）
     * @param dateTo
     *                           日付の上限（yyyy-MM-dd）
     * @param keyword
     *                           キーワード
     * @param choiceFilters
     *                           選択肢による絞り込み
     * @param minDurationMinutes
     *                           時間（分）の下限
     * @param maxDurationMinutes
     *                           時間（分）の上限
     * @param sortColumnKey
     *                           並び替えの列のキー
     * @param sortOrderKey
     *                           並び順のキー
     * @param page
     *                           ページ（1 始まり）
     * @param pageSize
     *                           1 ページの件数
     */
    @JsonCreator
    public DiaryRecordSearchRequest(@JsonProperty("fromYearMonth") final String fromYearMonth,
        @JsonProperty("toYearMonth") final String toYearMonth, @JsonProperty("dateFrom") final String dateFrom,
        @JsonProperty("dateTo") final String dateTo, @JsonProperty("keyword") final String keyword,
        @JsonProperty("choiceFilters") final List<DiaryRecordChoiceFilterDto> choiceFilters,
        @JsonProperty("minDurationMinutes") final Long minDurationMinutes,
        @JsonProperty("maxDurationMinutes") final Long maxDurationMinutes,
        @JsonProperty("sortColumnKey") final String sortColumnKey,
        @JsonProperty("sortOrderKey") final String sortOrderKey, @JsonProperty("page") final Integer page,
        @JsonProperty("pageSize") final Integer pageSize) {

        this.fromYearMonth = fromYearMonth;
        this.toYearMonth = toYearMonth;
        this.dateFrom = dateFrom;
        this.dateTo = dateTo;
        this.keyword = keyword;

        /* 選択肢による絞り込みが無いか */
        if (choiceFilters == null) {

            // 無い場合

            // 空リストにする
            this.choiceFilters = List.of();

        } else {

            // ある場合

            // コピーを持つ
            this.choiceFilters = new ArrayList<>(choiceFilters);

        }

        this.minDurationMinutes = minDurationMinutes;
        this.maxDurationMinutes = maxDurationMinutes;
        this.sortColumnKey = sortColumnKey;
        this.sortOrderKey = sortOrderKey;
        this.page = page;
        this.pageSize = pageSize;

    }

    /**
     * 選択肢による絞り込みを返す。
     *
     * @since 0.2.0
     *
     * @return 選択肢による絞り込み
     */
    public List<DiaryRecordChoiceFilterDto> getChoiceFilters() {

        final List<DiaryRecordChoiceFilterDto> result = Collections.unmodifiableList(this.choiceFilters);
        return result;

    }

    /**
     * 日付の下限を返す。
     *
     * @since 0.2.0
     *
     * @return 日付の下限（yyyy-MM-dd）
     */
    public String getDateFrom() {

        final String result = this.dateFrom;
        return result;

    }

    /**
     * 日付の上限を返す。
     *
     * @since 0.2.0
     *
     * @return 日付の上限（yyyy-MM-dd）
     */
    public String getDateTo() {

        final String result = this.dateTo;
        return result;

    }

    /**
     * 開始の年月を返す。
     *
     * @since 0.2.0
     *
     * @return 開始の年月（yyyy-MM）
     */
    public String getFromYearMonth() {

        final String result = this.fromYearMonth;
        return result;

    }

    /**
     * キーワードを返す。
     *
     * @since 0.2.0
     *
     * @return キーワード
     */
    public String getKeyword() {

        final String result = this.keyword;
        return result;

    }

    /**
     * 時間（分）の上限を返す。
     *
     * @since 0.2.0
     *
     * @return 上限
     */
    public Long getMaxDurationMinutes() {

        final Long result = this.maxDurationMinutes;
        return result;

    }

    /**
     * 時間（分）の下限を返す。
     *
     * @since 0.2.0
     *
     * @return 下限
     */
    public Long getMinDurationMinutes() {

        final Long result = this.minDurationMinutes;
        return result;

    }

    /**
     * ページを返す。
     *
     * @since 0.2.0
     *
     * @return ページ（1 始まり）
     */
    public Integer getPage() {

        final Integer result = this.page;
        return result;

    }

    /**
     * 1 ページの件数を返す。
     *
     * @since 0.2.0
     *
     * @return 件数
     */
    public Integer getPageSize() {

        final Integer result = this.pageSize;
        return result;

    }

    /**
     * 並び替えの列のキーを返す。
     *
     * @since 0.2.0
     *
     * @return 列のキー
     */
    public String getSortColumnKey() {

        final String result = this.sortColumnKey;
        return result;

    }

    /**
     * 並び順のキーを返す。
     *
     * @since 0.2.0
     *
     * @return 並び順のキー
     */
    public String getSortOrderKey() {

        final String result = this.sortOrderKey;
        return result;

    }

    /**
     * 終了の年月を返す。
     *
     * @since 0.2.0
     *
     * @return 終了の年月（yyyy-MM）
     */
    public String getToYearMonth() {

        final String result = this.toYearMonth;
        return result;

    }

}
