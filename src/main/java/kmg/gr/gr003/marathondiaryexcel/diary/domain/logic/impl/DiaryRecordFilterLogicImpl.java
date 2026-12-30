package kmg.gr.gr003.marathondiaryexcel.diary.domain.logic.impl;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

import org.springframework.stereotype.Component;

import kmg.gr.gr003.marathondiaryexcel.diary.application.logic.DiaryRecordFilterLogic;
import kmg.gr.gr003.marathondiaryexcel.diary.application.model.DiaryRecordChoiceFilterModel;
import kmg.gr.gr003.marathondiaryexcel.diary.application.model.DiaryRecordConditionModel;
import kmg.gr.gr003.marathondiaryexcel.diary.application.model.DiaryRecordModel;
import kmg.gr.gr003.marathondiaryexcel.diary.application.types.DiaryRecordColumnTypes;
import kmg.gr.gr003.marathondiaryexcel.diary.application.types.DiarySortOrderTypes;

/**
 * 日記の行を絞り込み、並び替えるロジックの実装
 * <p>
 * キーワードは、キーワード検索の対象の列のいずれかに含まれれば一致とし（大文字・小文字は区別しない）、全てのキーワードが一致する行を残す。
 * </p>
 *
 * @author KenichiroArai
 *
 * @since 0.2.0
 *
 * @version 0.2.0
 */
@SuppressWarnings("static-method")
@Component
public class DiaryRecordFilterLogicImpl implements DiaryRecordFilterLogic {

    /**
     * キーワード検索の対象の列
     *
     * @since 0.2.0
     */
    private static final List<DiaryRecordColumnTypes> KEYWORD_COLUMNS = Arrays.stream(DiaryRecordColumnTypes.values())
        .filter(DiaryRecordColumnTypes::isKeywordTarget).toList();

    /**
     * 並び替えの比較を作る。空の値は並び順によらず後ろに置く。
     *
     * @since 0.2.0
     *
     * @param column
     *                 列
     * @param order
     *                 並び順
     *
     * @return 比較
     */
    private static Comparator<DiaryRecordModel> createComparator(final DiaryRecordColumnTypes column,
        final DiarySortOrderTypes order) {

        final boolean descending = order == DiarySortOrderTypes.DESC;

        final Comparator<DiaryRecordModel> result = switch (column.getDataType()) {

            case DATE, INTEGER, TIME, DURATION -> Comparator.comparing(record -> record.getNumericValue(column),
                Comparator.nullsLast(descending ? Comparator.<Long> reverseOrder() : Comparator.<Long> naturalOrder()));

            case NONE, CATEGORY, TEXT -> Comparator.comparing(record -> record.getTextValue(column), Comparator
                .nullsLast(descending ? Comparator.<String> reverseOrder() : Comparator.<String> naturalOrder()));

        };
        return result;

    }

    /**
     * 選択肢の条件に合うか判定する。
     *
     * @since 0.2.0
     *
     * @param record
     *                      日記の行
     * @param choiceFilters
     *                      選択肢による絞り込み
     *
     * @return 全ての条件に合えば true（値の無い条件は無視する）
     */
    private static boolean matchesChoices(final DiaryRecordModel record,
        final List<DiaryRecordChoiceFilterModel> choiceFilters) {

        boolean result = true;

        for (final DiaryRecordChoiceFilterModel choiceFilter : choiceFilters) {

            /* 値の無い条件か */
            if (choiceFilter.getValues().isEmpty()) {

                // 無い場合

                // 無視する
                continue;

            }

            final String value = record.getTextValue(choiceFilter.getColumn());
            result = result && choiceFilter.getValues().contains(value);

        }

        return result;

    }

    /**
     * 日付の条件に合うか判定する。
     *
     * @since 0.2.0
     *
     * @param date
     *                 日付
     * @param dateFrom
     *                 日付の下限。未指定のときは {@code null}
     * @param dateTo
     *                 日付の上限。未指定のときは {@code null}
     *
     * @return 合えば true
     */
    private static boolean matchesDate(final LocalDate date, final LocalDate dateFrom, final LocalDate dateTo) {

        final boolean afterFrom = (dateFrom == null) || !date.isBefore(dateFrom);
        final boolean beforeTo  = (dateTo == null) || !date.isAfter(dateTo);
        final boolean result    = afterFrom && beforeTo;
        return result;

    }

    /**
     * 時間の条件に合うか判定する。下限か上限があるときは、時間が空の行は合わないとする。
     *
     * @since 0.2.0
     *
     * @param duration
     *                 時間（分）
     * @param min
     *                 下限。未指定のときは {@code null}
     * @param max
     *                 上限。未指定のときは {@code null}
     *
     * @return 合えば true
     */
    private static boolean matchesDuration(final Long duration, final Long min, final Long max) {

        final boolean result;

        /* 条件が無いか */
        if ((min == null) && (max == null)) {

            // 無い場合

            // 合うとする
            result = true;
            return result;

        }

        /* 時間が空か */
        if (duration == null) {

            // 空の場合

            // 合わないとする
            result = false;
            return result;

        }

        final boolean aboveMin = (min == null) || (duration.longValue() >= min.longValue());
        final boolean belowMax = (max == null) || (duration.longValue() <= max.longValue());
        result = aboveMin && belowMax;
        return result;

    }

    /**
     * キーワードの条件に合うか判定する。
     *
     * @since 0.2.0
     *
     * @param record
     *                 日記の行
     * @param keywords
     *                 キーワード
     *
     * @return 全てのキーワードがいずれかの対象の列に含まれれば true
     */
    private static boolean matchesKeywords(final DiaryRecordModel record, final List<String> keywords) {

        boolean result = true;

        for (final String keyword : keywords) {

            final String lowerKeyword = keyword.toLowerCase(Locale.ROOT);
            boolean      found        = false;

            for (final DiaryRecordColumnTypes column : DiaryRecordFilterLogicImpl.KEYWORD_COLUMNS) {

                final String value = record.getTextValue(column);
                found = found || ((value != null) && value.toLowerCase(Locale.ROOT).contains(lowerKeyword));

            }

            result = result && found;

        }

        return result;

    }

    /**
     * デフォルトコンストラクタ
     *
     * @since 0.2.0
     */
    public DiaryRecordFilterLogicImpl() {

        // 処理なし
    }

    /**
     * 列の値を集める。
     *
     * @since 0.2.0
     *
     * @param records
     *                日記の行
     * @param column
     *                列
     *
     * @return 空でない値（重複なし、昇順）
     */
    @Override
    public List<String> collectValues(final List<DiaryRecordModel> records, final DiaryRecordColumnTypes column) {

        final List<String> result = records.stream().map(record -> record.getTextValue(column))
            .filter(Objects::nonNull).distinct().sorted().toList();
        return result;

    }

    /**
     * 条件に合う行を残し、並び替える。
     *
     * @since 0.2.0
     *
     * @param records
     *                  日記の行
     * @param condition
     *                  条件
     *
     * @return 条件に合う行（並び替え済み）
     */
    @Override
    public List<DiaryRecordModel> filter(final List<DiaryRecordModel> records,
        final DiaryRecordConditionModel condition) {

        final List<DiaryRecordModel> result = new ArrayList<>();

        for (final DiaryRecordModel record : records) {

            final boolean date     = DiaryRecordFilterLogicImpl.matchesDate(record.getDate(), condition.getDateFrom(),
                condition.getDateTo());
            final boolean duration = DiaryRecordFilterLogicImpl.matchesDuration(record.getDurationMinutes(),
                condition.getMinDurationMinutes(), condition.getMaxDurationMinutes());

            /* 日付と時間の条件に合わないか */
            if (!date || !duration) {

                // 合わない場合

                // 残さない
                continue;

            }

            /* キーワードと選択肢の条件に合うか */
            if (DiaryRecordFilterLogicImpl.matchesKeywords(record, condition.getKeywords())
                && DiaryRecordFilterLogicImpl.matchesChoices(record, condition.getChoiceFilters())) {

                // 合う場合

                // 残す
                result.add(record);

            }

        }

        /* 並び替えの列があるか */
        if (condition.getSortColumn() != DiaryRecordColumnTypes.NONE) {

            // ある場合

            // 並び替える（同じ値は読み込み順のまま）
            result.sort(
                DiaryRecordFilterLogicImpl.createComparator(condition.getSortColumn(), condition.getSortOrder()));

        }

        return result;

    }

}
