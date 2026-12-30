package kmg.gr.gr003.marathondiaryexcel.diary.application.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import kmg.gr.gr003.marathondiaryexcel.diary.application.types.DiaryRecordColumnTypes;
import kmg.gr.gr003.marathondiaryexcel.diary.application.types.DiarySortOrderTypes;

/**
 * 日記の行の絞り込みと並び替えの条件
 * <p>
 * 年月範囲は読み込むファイルを決める条件のため、ここには持たない。未指定の項目は {@code null} または空とする。
 * </p>
 *
 * @author KenichiroArai
 *
 * @since 0.2.0
 *
 * @version 0.2.0
 */
public class DiaryRecordConditionModel {

    /**
     * 日付の下限（含む）
     *
     * @since 0.2.0
     */
    private final LocalDate dateFrom;

    /**
     * 日付の上限（含む）
     *
     * @since 0.2.0
     */
    private final LocalDate dateTo;

    /**
     * キーワード（すべてを含む行を残す）
     *
     * @since 0.2.0
     */
    private final List<String> keywords;

    /**
     * 選択肢による絞り込み
     *
     * @since 0.2.0
     */
    private final List<DiaryRecordChoiceFilterModel> choiceFilters;

    /**
     * 時間（分）の下限（含む）
     *
     * @since 0.2.0
     */
    private final Long minDurationMinutes;

    /**
     * 時間（分）の上限（含む）
     *
     * @since 0.2.0
     */
    private final Long maxDurationMinutes;

    /**
     * 並び替えの列。NONE のときは読み込み順
     *
     * @since 0.2.0
     */
    private final DiaryRecordColumnTypes sortColumn;

    /**
     * 並び順
     *
     * @since 0.2.0
     */
    private final DiarySortOrderTypes sortOrder;

    /**
     * コンストラクタ
     *
     * @since 0.2.0
     *
     * @param dateFrom
     *                           日付の下限
     * @param dateTo
     *                           日付の上限
     * @param keywords
     *                           キーワード
     * @param choiceFilters
     *                           選択肢による絞り込み
     * @param minDurationMinutes
     *                           時間（分）の下限
     * @param maxDurationMinutes
     *                           時間（分）の上限
     * @param sortColumn
     *                           並び替えの列
     * @param sortOrder
     *                           並び順
     */
    public DiaryRecordConditionModel(final LocalDate dateFrom, final LocalDate dateTo, final List<String> keywords,
        final List<DiaryRecordChoiceFilterModel> choiceFilters, final Long minDurationMinutes,
        final Long maxDurationMinutes, final DiaryRecordColumnTypes sortColumn, final DiarySortOrderTypes sortOrder) {

        this.dateFrom = dateFrom;
        this.dateTo = dateTo;
        this.keywords = new ArrayList<>(keywords);
        this.choiceFilters = new ArrayList<>(choiceFilters);
        this.minDurationMinutes = minDurationMinutes;
        this.maxDurationMinutes = maxDurationMinutes;
        this.sortColumn = sortColumn;
        this.sortOrder = sortOrder;

    }

    /**
     * 選択肢による絞り込みを返す。
     *
     * @since 0.2.0
     *
     * @return 選択肢による絞り込み
     */
    public List<DiaryRecordChoiceFilterModel> getChoiceFilters() {

        final List<DiaryRecordChoiceFilterModel> result = Collections.unmodifiableList(this.choiceFilters);
        return result;

    }

    /**
     * 日付の下限を返す。
     *
     * @since 0.2.0
     *
     * @return 日付の下限。未指定のときは {@code null}
     */
    public LocalDate getDateFrom() {

        final LocalDate result = this.dateFrom;
        return result;

    }

    /**
     * 日付の上限を返す。
     *
     * @since 0.2.0
     *
     * @return 日付の上限。未指定のときは {@code null}
     */
    public LocalDate getDateTo() {

        final LocalDate result = this.dateTo;
        return result;

    }

    /**
     * キーワードを返す。
     *
     * @since 0.2.0
     *
     * @return キーワード
     */
    public List<String> getKeywords() {

        final List<String> result = Collections.unmodifiableList(this.keywords);
        return result;

    }

    /**
     * 時間（分）の上限を返す。
     *
     * @since 0.2.0
     *
     * @return 上限。未指定のときは {@code null}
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
     * @return 下限。未指定のときは {@code null}
     */
    public Long getMinDurationMinutes() {

        final Long result = this.minDurationMinutes;
        return result;

    }

    /**
     * 並び替えの列を返す。
     *
     * @since 0.2.0
     *
     * @return 並び替えの列
     */
    public DiaryRecordColumnTypes getSortColumn() {

        final DiaryRecordColumnTypes result = this.sortColumn;
        return result;

    }

    /**
     * 並び順を返す。
     *
     * @since 0.2.0
     *
     * @return 並び順
     */
    public DiarySortOrderTypes getSortOrder() {

        final DiarySortOrderTypes result = this.sortOrder;
        return result;

    }

}
