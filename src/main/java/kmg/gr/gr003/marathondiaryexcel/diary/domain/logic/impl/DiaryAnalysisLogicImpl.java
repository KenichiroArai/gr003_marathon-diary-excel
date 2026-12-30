package kmg.gr.gr003.marathondiaryexcel.diary.domain.logic.impl;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import org.springframework.stereotype.Component;

import kmg.core.infrastructure.type.KmgString;
import kmg.gr.gr003.marathondiaryexcel.diary.application.logic.DiaryAnalysisLogic;
import kmg.gr.gr003.marathondiaryexcel.diary.application.logic.DiaryRecordFormatLogic;
import kmg.gr.gr003.marathondiaryexcel.diary.application.model.DiaryAnalysisResultModel;
import kmg.gr.gr003.marathondiaryexcel.diary.application.model.DiaryAnalysisRowModel;
import kmg.gr.gr003.marathondiaryexcel.diary.application.model.DiaryAnalysisSeriesModel;
import kmg.gr.gr003.marathondiaryexcel.diary.application.model.DiaryAnalysisSettingsModel;
import kmg.gr.gr003.marathondiaryexcel.diary.application.model.DiaryAnalysisSummaryItemModel;
import kmg.gr.gr003.marathondiaryexcel.diary.application.model.DiaryRecordModel;
import kmg.gr.gr003.marathondiaryexcel.diary.application.types.DiaryAnalysisLabelTypes;
import kmg.gr.gr003.marathondiaryexcel.diary.application.types.DiaryAnalysisTypes;
import kmg.gr.gr003.marathondiaryexcel.diary.application.types.DiaryChartTypes;
import kmg.gr.gr003.marathondiaryexcel.diary.application.types.DiaryColumnDataTypes;
import kmg.gr.gr003.marathondiaryexcel.diary.application.types.DiaryRecordColumnTypes;
import kmg.gr.gr003.marathondiaryexcel.diary.application.types.DiaryTrendGranularityTypes;

/**
 * 日記の行を列と分析の種類ごとに集計するロジックの実装
 * <p>
 * 集計表の行は、どの分析でも件数と時間の合計（分）を持つ。要約には、どの分析でも件数と合計時間を先頭に置く。
 * </p>
 *
 * @author KenichiroArai
 *
 * @since 0.2.0
 *
 * @version 0.2.0
 */
@Component
public class DiaryAnalysisLogicImpl implements DiaryAnalysisLogic {

    /**
     * 1 日の時間数
     *
     * @since 0.2.0
     */
    private static final int HOURS_PER_DAY = 24;

    /**
     * 1 時間の分
     *
     * @since 0.2.0
     */
    private static final long MINUTES_PER_HOUR = 60L;

    /**
     * 件数の多い順に並べる比較
     *
     * @since 0.2.0
     */
    private static final Comparator<DiaryAnalysisBucket> BY_COUNT_DESC
        = Comparator.comparingLong(DiaryAnalysisBucket::getCount).reversed();

    /**
     * 時間の合計の多い順に並べる比較
     *
     * @since 0.2.0
     */
    private static final Comparator<DiaryAnalysisBucket> BY_MINUTES_DESC
        = Comparator.comparingLong(DiaryAnalysisBucket::getTotalMinutes).reversed();

    /**
     * 割合で見るグラフ（円グラフか横棒グラフ）を選ぶ。
     *
     * @since 0.2.0
     *
     * @param rows
     *                 集計表の行
     * @param settings
     *                 分析の設定
     *
     * @return 件数のある区分が円グラフの最大の区分数以下なら円グラフ、それ以外は横棒グラフ
     */
    private static DiaryChartTypes chooseShareChart(final List<DiaryAnalysisRowModel> rows,
        final DiaryAnalysisSettingsModel settings) {

        final DiaryChartTypes result;
        final long            nonZero = rows.stream().filter(row -> row.getCount() > 0).count();

        /* 円グラフで見やすい区分数か */
        if (nonZero <= settings.getPieMaxSlices()) {

            // 見やすい場合

            // 円グラフにする
            result = DiaryChartTypes.PIE;

        } else {

            // 多い場合

            // 横棒グラフにする
            result = DiaryChartTypes.HORIZONTAL_BAR;

        }

        return result;

    }

    /**
     * 話題（区切り文字より前）を取り出す。
     *
     * @since 0.2.0
     *
     * @param text
     *                  内容
     * @param delimiter
     *                  区切り文字
     *
     * @return 話題。区切り文字が無いときは内容の全体
     */
    private static String extractTopic(final String text, final String delimiter) {

        final String result;
        final int    index = text.indexOf(delimiter);

        /* 区切り文字があるか */
        if (index < 0) {

            // 無い場合

            // 全体を話題にする
            result = text;

        } else {

            // ある場合

            // 前の部分を話題にする
            result = text.substring(0, index).strip();

        }

        return result;

    }

    /**
     * 列の値が「リスト」シートにある値かを決める。
     *
     * @since 0.2.0
     *
     * @param listBacked
     *                   「リスト」シートと突き合わせるか
     * @param text
     *                   列の値
     *
     * @return 突き合わせないとき、または空のときは {@code null}、それ以外は false（リストの値は先に入れてあるため）
     */
    private static Boolean inListFor(final boolean listBacked, final String text) {

        final Boolean result;

        /* 突き合わせないか、空か */
        if (!listBacked || (text == null)) {

            // 突き合わせない、または空の場合

            // 判定しない
            result = null;

        } else {

            // 突き合わせる場合

            // リスト外の値とする
            result = Boolean.FALSE;

        }

        return result;

    }

    /**
     * 要約の項目を作る。
     *
     * @since 0.2.0
     *
     * @param label
     *              項目
     * @param value
     *              表示用の値
     *
     * @return 要約の項目
     */
    private static DiaryAnalysisSummaryItemModel item(final DiaryAnalysisLabelTypes label, final String value) {

        final DiaryAnalysisSummaryItemModel result = new DiaryAnalysisSummaryItemModel(label.getDisplayName(), value);
        return result;

    }

    /**
     * 行の時間（分）を返す。空のときは 0 とする。
     *
     * @since 0.2.0
     *
     * @param record
     *               日記の行
     *
     * @return 時間（分）
     */
    private static long minutesOf(final DiaryRecordModel record) {

        final long result;

        /* 時間が空か */
        if (record.getDurationMinutes() == null) {

            // 空の場合

            // 0 とする
            result = 0L;

        } else {

            // ある場合

            // その値を使う
            result = record.getDurationMinutes().longValue();

        }

        return result;

    }

    /**
     * 次の期間の開始日を返す。
     *
     * @since 0.2.0
     *
     * @param periodStart
     *                    期間の開始日
     * @param granularity
     *                    粒度（NONE のときは月）
     *
     * @return 次の期間の開始日
     */
    private static LocalDate nextPeriod(final LocalDate periodStart, final DiaryTrendGranularityTypes granularity) {

        final LocalDate result = switch (granularity) {

            case DAY -> periodStart.plusDays(1);

            case YEAR -> periodStart.plusYears(1);

            case NONE, MONTH -> periodStart.plusMonths(1);

        };
        return result;

    }

    /**
     * 期間の名前を返す。
     *
     * @since 0.2.0
     *
     * @param periodStart
     *                    期間の開始日
     * @param granularity
     *                    粒度（NONE のときは月）
     *
     * @return 日は yyyy-MM-dd、月は yyyy-MM、年は yyyy
     */
    private static String periodLabel(final LocalDate periodStart, final DiaryTrendGranularityTypes granularity) {

        final String result = switch (granularity) {

            case DAY -> periodStart.toString();

            case YEAR -> String.valueOf(periodStart.getYear());

            case NONE, MONTH -> YearMonth.from(periodStart).toString();

        };
        return result;

    }

    /**
     * 日付が含まれる期間の開始日を返す。
     *
     * @since 0.2.0
     *
     * @param date
     *                    日付
     * @param granularity
     *                    粒度（NONE のときは月）
     *
     * @return 期間の開始日
     */
    private static LocalDate toPeriodStart(final LocalDate date, final DiaryTrendGranularityTypes granularity) {

        final LocalDate result = switch (granularity) {

            case DAY -> date;

            case YEAR -> date.withDayOfYear(1);

            case NONE, MONTH -> date.withDayOfMonth(1);

        };
        return result;

    }

    /**
     * 区分を集計表の行にする。割合は区分の件数の合計に対する件数の割合とする。
     *
     * @since 0.2.0
     *
     * @param buckets
     *                区分
     *
     * @return 集計表の行
     */
    private static List<DiaryAnalysisRowModel> toRows(final List<DiaryAnalysisBucket> buckets) {

        final List<DiaryAnalysisRowModel> result = new ArrayList<>();
        final long                        total  = buckets.stream().mapToLong(DiaryAnalysisBucket::getCount).sum();

        for (final DiaryAnalysisBucket bucket : buckets) {

            final double ratio = total == 0 ? 0d : (double) bucket.getCount() / total;
            result.add(new DiaryAnalysisRowModel(bucket.getLabel(), bucket.getCount(), bucket.getTotalMinutes(), ratio,
                bucket.getInList()));

        }

        return result;

    }

    /**
     * 上位の区分だけを残し、残りを「その他」にまとめる。
     *
     * @since 0.2.0
     *
     * @param sorted
     *               並べた区分
     * @param topN
     *               残す数
     *
     * @return 区分
     */
    private static List<DiaryAnalysisBucket> topWithOther(final List<DiaryAnalysisBucket> sorted, final int topN) {

        final List<DiaryAnalysisBucket> result = new ArrayList<>();

        /* まとめる必要が無いか */
        if (sorted.size() <= topN) {

            // 無い場合

            // そのまま返す
            result.addAll(sorted);
            return result;

        }

        final DiaryAnalysisBucket other = new DiaryAnalysisBucket(DiaryAnalysisLabelTypes.OTHER.getDisplayName(), null);

        for (int i = 0; i < sorted.size(); i++) {

            /* 上位か */
            if (i < topN) {

                // 上位の場合

                // そのまま残す
                result.add(sorted.get(i));

            } else {

                // 上位でない場合

                // その他に足す
                other.addAll(sorted.get(i));

            }

        }

        result.add(other);
        return result;

    }

    /**
     * 表示用の値にするロジック
     *
     * @since 0.2.0
     */
    private final DiaryRecordFormatLogic formatLogic;

    /**
     * コンストラクタ
     *
     * @since 0.2.0
     *
     * @param formatLogic
     *                    表示用の値にするロジック
     */
    public DiaryAnalysisLogicImpl(final DiaryRecordFormatLogic formatLogic) {

        this.formatLogic = formatLogic;

    }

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
    @Override
    public DiaryAnalysisResultModel analyze(final List<DiaryRecordModel> records, final DiaryRecordColumnTypes column,
        final DiaryAnalysisTypes analysisType, final DiaryTrendGranularityTypes granularity,
        final List<String> listValues, final DiaryAnalysisSettingsModel settings) {

        final List<DiaryAnalysisSummaryItemModel> summary = this.createCommonSummary(records);

        final DiaryAnalysisResultModel result = switch (analysisType) {

            case STATISTICS -> this.analyzeStatistics(records, column, summary);

            case FREQUENCY -> DiaryAnalysisLogicImpl.analyzeFrequency(records, column, listValues, settings, summary);

            case HISTOGRAM -> this.analyzeHistogram(records, column, settings, summary);

            case TREND -> DiaryAnalysisLogicImpl.analyzeTrend(records, column, granularity, settings, summary);

            case WEEKDAY -> DiaryAnalysisLogicImpl.analyzeWeekday(records, summary);

            case HOUR_OF_DAY -> DiaryAnalysisLogicImpl.analyzeHourOfDay(records, column, summary);

            case TOPIC -> DiaryAnalysisLogicImpl.analyzeTopic(records, column, settings, summary);

            case NONE -> new DiaryAnalysisResultModel(DiaryChartTypes.NONE, summary, List.of(), List.of());

        };
        return result;

    }

    /**
     * 頻度を集計する。「リスト」シートの値があるときは、件数 0 の値も含めて全て出し、リスト外の値に印を付ける。
     *
     * @since 0.2.0
     *
     * @param records
     *                   日記の行
     * @param column
     *                   列
     * @param listValues
     *                   「リスト」シートの値
     * @param settings
     *                   分析の設定
     * @param summary
     *                   要約（足し込む）
     *
     * @return 分析の結果
     */
    private static DiaryAnalysisResultModel analyzeFrequency(final List<DiaryRecordModel> records,
        final DiaryRecordColumnTypes column, final List<String> listValues, final DiaryAnalysisSettingsModel settings,
        final List<DiaryAnalysisSummaryItemModel> summary) {

        final boolean                          listBacked = !listValues.isEmpty();
        final Map<String, DiaryAnalysisBucket> buckets    = new LinkedHashMap<>();

        for (final String value : listValues) {

            buckets.put(value, new DiaryAnalysisBucket(value, Boolean.TRUE));

        }

        for (final DiaryRecordModel record : records) {

            final String text = record.getTextValue(column);
            final String key  = Objects.requireNonNullElse(text, DiaryAnalysisLabelTypes.BLANK.getDisplayName());
            buckets.computeIfAbsent(key, label -> new DiaryAnalysisBucket(label,
                DiaryAnalysisLogicImpl.inListFor(listBacked, text))).add(DiaryAnalysisLogicImpl.minutesOf(record));

        }

        final List<DiaryAnalysisBucket> sorted = new ArrayList<>(buckets.values());
        sorted.sort(DiaryAnalysisLogicImpl.BY_COUNT_DESC);

        final long distinct = sorted.stream().filter(bucket -> bucket.getCount() > 0).count();
        summary.add(DiaryAnalysisLogicImpl.item(DiaryAnalysisLabelTypes.DISTINCT_COUNT, String.valueOf(distinct)));

        final List<DiaryAnalysisBucket> shown;

        /* 「リスト」シートと突き合わせるか */
        if (listBacked) {

            // 突き合わせる場合

            // 全ての値を出し、リスト外の値の数を要約に足す
            shown = sorted;
            final long notInList = sorted.stream().filter(bucket -> Boolean.FALSE.equals(bucket.getInList())).count();
            summary.add(
                DiaryAnalysisLogicImpl.item(DiaryAnalysisLabelTypes.NOT_IN_LIST_COUNT, String.valueOf(notInList)));

        } else {

            // 突き合わせない場合

            // 上位だけ出す
            shown = DiaryAnalysisLogicImpl.topWithOther(sorted, settings.getFrequencyTopN());

        }

        final List<DiaryAnalysisRowModel> rows   = DiaryAnalysisLogicImpl.toRows(shown);
        final DiaryAnalysisResultModel    result = new DiaryAnalysisResultModel(
            DiaryAnalysisLogicImpl.chooseShareChart(rows, settings), summary, rows, List.of());
        return result;

    }

    /**
     * 時台ごとに集計する（0 時〜23 時）。24 時を超える時刻は翌日の時台に数える。
     *
     * @since 0.2.0
     *
     * @param records
     *                日記の行
     * @param column
     *                列（時刻）
     * @param summary
     *                要約（足し込む）
     *
     * @return 分析の結果
     */
    private static DiaryAnalysisResultModel analyzeHourOfDay(final List<DiaryRecordModel> records,
        final DiaryRecordColumnTypes column, final List<DiaryAnalysisSummaryItemModel> summary) {

        final List<DiaryAnalysisBucket> buckets = new ArrayList<>();

        for (int hour = 0; hour < DiaryAnalysisLogicImpl.HOURS_PER_DAY; hour++) {

            buckets.add(new DiaryAnalysisBucket(
                KmgString.concat(String.valueOf(hour), DiaryAnalysisLabelTypes.HOUR_SUFFIX.getDisplayName()), null));

        }

        long blank = 0;

        for (final DiaryRecordModel record : records) {

            final Long minutes = record.getNumericValue(column);

            /* 時刻が空か */
            if (minutes == null) {

                // 空の場合

                // 空欄として数える
                blank++;
                continue;

            }

            final long hours = Math.floorDiv(minutes.longValue(), DiaryAnalysisLogicImpl.MINUTES_PER_HOUR);
            final int  index = (int) Math.floorMod(hours, DiaryAnalysisLogicImpl.HOURS_PER_DAY);
            buckets.get(index).add(DiaryAnalysisLogicImpl.minutesOf(record));

        }

        summary.add(DiaryAnalysisLogicImpl.item(DiaryAnalysisLabelTypes.BLANK_COUNT, String.valueOf(blank)));
        final DiaryAnalysisResultModel result = new DiaryAnalysisResultModel(
            DiaryAnalysisTypes.HOUR_OF_DAY.getChartType(), summary, DiaryAnalysisLogicImpl.toRows(buckets), List.of());
        return result;

    }

    /**
     * 話題（内容の区切り文字より前）ごとに集計する。上位だけ出し、残りは「その他」にまとめる。
     *
     * @since 0.2.0
     *
     * @param records
     *                日記の行
     * @param column
     *                列（文字列）
     * @param settings
     *                分析の設定
     * @param summary
     *                要約（足し込む）
     *
     * @return 分析の結果
     */
    private static DiaryAnalysisResultModel analyzeTopic(final List<DiaryRecordModel> records,
        final DiaryRecordColumnTypes column, final DiaryAnalysisSettingsModel settings,
        final List<DiaryAnalysisSummaryItemModel> summary) {

        final Map<String, DiaryAnalysisBucket> buckets = new LinkedHashMap<>();
        final String                           blank   = DiaryAnalysisLabelTypes.BLANK.getDisplayName();

        for (final DiaryRecordModel record : records) {

            final String text  = record.getTextValue(column);
            final String topic = text == null ? blank
                : DiaryAnalysisLogicImpl.extractTopic(text, settings.getTopicDelimiter());
            final String key   = KmgString.isEmpty(topic) ? blank : topic;
            buckets.computeIfAbsent(key, label -> new DiaryAnalysisBucket(label, null))
                .add(DiaryAnalysisLogicImpl.minutesOf(record));

        }

        final List<DiaryAnalysisBucket> sorted = new ArrayList<>(buckets.values());
        sorted.sort(DiaryAnalysisLogicImpl.BY_COUNT_DESC);
        summary.add(DiaryAnalysisLogicImpl.item(DiaryAnalysisLabelTypes.DISTINCT_COUNT, String.valueOf(sorted.size())));

        final List<DiaryAnalysisBucket> shown  = DiaryAnalysisLogicImpl.topWithOther(sorted,
            settings.getFrequencyTopN());
        final DiaryAnalysisResultModel  result = new DiaryAnalysisResultModel(DiaryAnalysisTypes.TOPIC.getChartType(),
            summary, DiaryAnalysisLogicImpl.toRows(shown), List.of());
        return result;

    }

    /**
     * 期間ごとの推移を集計する。期間は行の最初の日から最後の日まで切れ目なく並べる。カテゴリの列は、時間の合計の多い値ごとに系列を分ける。
     *
     * @since 0.2.0
     *
     * @param records
     *                    日記の行
     * @param column
     *                    列
     * @param granularity
     *                    粒度（NONE のときは月）
     * @param settings
     *                    分析の設定
     * @param summary
     *                    要約（足し込む）
     *
     * @return 分析の結果
     */
    private static DiaryAnalysisResultModel analyzeTrend(final List<DiaryRecordModel> records,
        final DiaryRecordColumnTypes column, final DiaryTrendGranularityTypes granularity,
        final DiaryAnalysisSettingsModel settings, final List<DiaryAnalysisSummaryItemModel> summary) {

        final Map<LocalDate, DiaryAnalysisBucket> periods = new LinkedHashMap<>();

        /* 行があるか */
        if (!records.isEmpty()) {

            // ある場合

            // 最初の期間から最後の期間までを並べ、行を足し込む
            final LocalDate first = records.stream().map(DiaryRecordModel::getDate).min(Comparator.naturalOrder())
                .orElseThrow();
            final LocalDate last  = records.stream().map(DiaryRecordModel::getDate).max(Comparator.naturalOrder())
                .orElseThrow();
            final LocalDate end   = DiaryAnalysisLogicImpl.toPeriodStart(last, granularity);

            for (LocalDate period = DiaryAnalysisLogicImpl.toPeriodStart(first, granularity); !period.isAfter(end);
                period = DiaryAnalysisLogicImpl.nextPeriod(period, granularity)) {

                periods.put(period,
                    new DiaryAnalysisBucket(DiaryAnalysisLogicImpl.periodLabel(period, granularity), null));

            }

            for (final DiaryRecordModel record : records) {

                periods.get(DiaryAnalysisLogicImpl.toPeriodStart(record.getDate(), granularity))
                    .add(DiaryAnalysisLogicImpl.minutesOf(record));

            }

        }

        summary.add(DiaryAnalysisLogicImpl.item(DiaryAnalysisLabelTypes.PERIOD_COUNT, String.valueOf(periods.size())));

        final List<DiaryAnalysisSeriesModel> series;

        /* カテゴリの列か */
        if (column.getDataType() == DiaryColumnDataTypes.CATEGORY) {

            // カテゴリの場合

            // 値ごとの系列を作る
            series = DiaryAnalysisLogicImpl.createCategorySeries(records, column, new ArrayList<>(periods.keySet()),
                granularity, settings);

        } else {

            // それ以外の場合

            // 系列は分けない
            series = List.of();

        }

        final DiaryAnalysisResultModel result = new DiaryAnalysisResultModel(DiaryAnalysisTypes.TREND.getChartType(),
            summary, DiaryAnalysisLogicImpl.toRows(new ArrayList<>(periods.values())), series);
        return result;

    }

    /**
     * 曜日ごとに集計する（月〜日）。
     *
     * @since 0.2.0
     *
     * @param records
     *                日記の行
     * @param summary
     *                要約
     *
     * @return 分析の結果
     */
    private static DiaryAnalysisResultModel analyzeWeekday(final List<DiaryRecordModel> records,
        final List<DiaryAnalysisSummaryItemModel> summary) {

        final List<DiaryAnalysisBucket> buckets = new ArrayList<>();

        for (final DayOfWeek dayOfWeek : DayOfWeek.values()) {

            buckets.add(new DiaryAnalysisBucket(dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.JAPANESE), null));

        }

        for (final DiaryRecordModel record : records) {

            buckets.get(record.getDate().getDayOfWeek().getValue() - 1).add(DiaryAnalysisLogicImpl.minutesOf(record));

        }

        final DiaryAnalysisResultModel result = new DiaryAnalysisResultModel(DiaryAnalysisTypes.WEEKDAY.getChartType(),
            summary, DiaryAnalysisLogicImpl.toRows(buckets), List.of());
        return result;

    }

    /**
     * カテゴリの値ごとの推移の系列を作る。時間の合計の多い値を円グラフの最大の区分数まで分け、残りは「その他」にまとめる。
     *
     * @since 0.2.0
     *
     * @param records
     *                    日記の行
     * @param column
     *                    列
     * @param periods
     *                    期間の開始日（並び順）
     * @param granularity
     *                    粒度
     * @param settings
     *                    分析の設定
     *
     * @return 系列（値は期間ごとの時間の合計（分））
     */
    private static List<DiaryAnalysisSeriesModel> createCategorySeries(final List<DiaryRecordModel> records,
        final DiaryRecordColumnTypes column, final List<LocalDate> periods,
        final DiaryTrendGranularityTypes granularity, final DiaryAnalysisSettingsModel settings) {

        final String                           blank  = DiaryAnalysisLabelTypes.BLANK.getDisplayName();
        final String                           other  = DiaryAnalysisLabelTypes.OTHER.getDisplayName();
        final Map<String, DiaryAnalysisBucket> totals = new LinkedHashMap<>();

        for (final DiaryRecordModel record : records) {

            final String key = Objects.requireNonNullElse(record.getTextValue(column), blank);
            totals.computeIfAbsent(key, label -> new DiaryAnalysisBucket(label, null))
                .add(DiaryAnalysisLogicImpl.minutesOf(record));

        }

        final List<DiaryAnalysisBucket> sorted = new ArrayList<>(totals.values());
        sorted.sort(DiaryAnalysisLogicImpl.BY_MINUTES_DESC);

        final List<String> names = new ArrayList<>();

        for (final DiaryAnalysisBucket bucket : sorted.subList(0, Math.min(sorted.size(), settings.getPieMaxSlices()))) {

            names.add(bucket.getLabel());

        }

        final Set<String> topNames = new HashSet<>(names);

        /* まとめる値があるか */
        if (sorted.size() > names.size()) {

            // ある場合

            // その他の系列を足す
            names.add(other);

        }

        final Map<LocalDate, Integer> periodIndexes = new HashMap<>();

        for (int i = 0; i < periods.size(); i++) {

            periodIndexes.put(periods.get(i), Integer.valueOf(i));

        }

        final Map<String, long[]> values = new HashMap<>();

        for (final String name : names) {

            values.put(name, new long[periods.size()]);

        }

        for (final DiaryRecordModel record : records) {

            final String key   = Objects.requireNonNullElse(record.getTextValue(column), blank);
            final String name  = topNames.contains(key) ? key : other;
            final int    index = periodIndexes.get(DiaryAnalysisLogicImpl.toPeriodStart(record.getDate(), granularity))
                .intValue();
            values.get(name)[index] += DiaryAnalysisLogicImpl.minutesOf(record);

        }

        final List<DiaryAnalysisSeriesModel> result = new ArrayList<>();

        for (final String name : names) {

            final List<Long> seriesValues = new ArrayList<>();

            for (final long value : values.get(name)) {

                seriesValues.add(Long.valueOf(value));

            }

            result.add(new DiaryAnalysisSeriesModel(name, seriesValues));

        }

        return result;

    }

    /**
     * どの分析でも先頭に置く要約（件数と合計時間）を作る。
     *
     * @since 0.2.0
     *
     * @param records
     *                日記の行
     *
     * @return 要約（足し込めるリスト）
     */
    private List<DiaryAnalysisSummaryItemModel> createCommonSummary(final List<DiaryRecordModel> records) {

        final List<DiaryAnalysisSummaryItemModel> result       = new ArrayList<>();
        final long                                totalMinutes = records.stream()
            .mapToLong(DiaryAnalysisLogicImpl::minutesOf).sum();
        result.add(DiaryAnalysisLogicImpl.item(DiaryAnalysisLabelTypes.COUNT, String.valueOf(records.size())));
        result.add(DiaryAnalysisLogicImpl.item(DiaryAnalysisLabelTypes.TOTAL_DURATION,
            this.formatLogic.formatMinutes(Long.valueOf(totalMinutes))));
        return result;

    }

    /**
     * 値の範囲を同じ幅の区間に分けて集計する。
     *
     * @since 0.2.0
     *
     * @param records
     *                 日記の行
     * @param column
     *                 列（数値）
     * @param settings
     *                 分析の設定
     * @param summary
     *                 要約（足し込む）
     *
     * @return 分析の結果
     */
    private DiaryAnalysisResultModel analyzeHistogram(final List<DiaryRecordModel> records,
        final DiaryRecordColumnTypes column, final DiaryAnalysisSettingsModel settings,
        final List<DiaryAnalysisSummaryItemModel> summary) {

        final List<DiaryRecordModel>    valued  = records.stream()
            .filter(record -> record.getNumericValue(column) != null).toList();
        final List<DiaryAnalysisBucket> buckets = new ArrayList<>();
        summary.add(DiaryAnalysisLogicImpl.item(DiaryAnalysisLabelTypes.BLANK_COUNT,
            String.valueOf(records.size() - valued.size())));

        /* 値があるか */
        if (!valued.isEmpty()) {

            // ある場合

            // 最小から最大までを区間に分けて足し込む
            final long   min       = valued.stream().mapToLong(record -> record.getNumericValue(column).longValue())
                .min().orElseThrow();
            final long   max       = valued.stream().mapToLong(record -> record.getNumericValue(column).longValue())
                .max().orElseThrow();
            final long   span      = (max - min) + 1;
            final long   width     = Math.max(1L, Math.ceilDiv(span, Math.max(1, settings.getHistogramBinCount())));
            final long   binCount  = Math.ceilDiv(span, width);
            final String separator = DiaryAnalysisLabelTypes.RANGE_SEPARATOR.getDisplayName();

            for (long i = 0; i < binCount; i++) {

                final long lower = min + (i * width);
                final long upper = (lower + width) - 1;
                buckets.add(new DiaryAnalysisBucket(
                    KmgString.concat(this.formatLogic.formatNumber(column.getDataType(), lower), separator,
                        this.formatLogic.formatNumber(column.getDataType(), upper)),
                    null));

            }

            for (final DiaryRecordModel record : valued) {

                final int index = (int) ((record.getNumericValue(column).longValue() - min) / width);
                buckets.get(index).add(DiaryAnalysisLogicImpl.minutesOf(record));

            }

        }

        final DiaryAnalysisResultModel result = new DiaryAnalysisResultModel(
            DiaryAnalysisTypes.HISTOGRAM.getChartType(), summary, DiaryAnalysisLogicImpl.toRows(buckets), List.of());
        return result;

    }

    /**
     * 基本統計（空欄数・最小・最大・平均・中央値）を集計する。
     *
     * @since 0.2.0
     *
     * @param records
     *                日記の行
     * @param column
     *                列（数値）
     * @param summary
     *                要約（足し込む）
     *
     * @return 分析の結果
     */
    private DiaryAnalysisResultModel analyzeStatistics(final List<DiaryRecordModel> records,
        final DiaryRecordColumnTypes column, final List<DiaryAnalysisSummaryItemModel> summary) {

        final List<Long> values = records.stream().map(record -> record.getNumericValue(column))
            .filter(Objects::nonNull).sorted().toList();
        summary.add(DiaryAnalysisLogicImpl.item(DiaryAnalysisLabelTypes.BLANK_COUNT,
            String.valueOf(records.size() - values.size())));

        /* 値があるか */
        if (!values.isEmpty()) {

            // ある場合

            // 最小・最大・平均・中央値を足す
            final DiaryColumnDataTypes dataType = column.getDataType();
            final long                 average  = Math
                .round(values.stream().mapToLong(Long::longValue).average().orElseThrow());
            final long                 median   = values.get((values.size() - 1) / 2).longValue();
            summary.add(DiaryAnalysisLogicImpl.item(DiaryAnalysisLabelTypes.MIN,
                this.formatLogic.formatNumber(dataType, values.get(0).longValue())));
            summary.add(DiaryAnalysisLogicImpl.item(DiaryAnalysisLabelTypes.MAX,
                this.formatLogic.formatNumber(dataType, values.get(values.size() - 1).longValue())));
            summary.add(DiaryAnalysisLogicImpl.item(DiaryAnalysisLabelTypes.AVERAGE,
                this.formatLogic.formatNumber(dataType, average)));
            summary.add(DiaryAnalysisLogicImpl.item(DiaryAnalysisLabelTypes.MEDIAN,
                this.formatLogic.formatNumber(dataType, median)));

        }

        final DiaryAnalysisResultModel result = new DiaryAnalysisResultModel(
            DiaryAnalysisTypes.STATISTICS.getChartType(), summary, List.of(), List.of());
        return result;

    }

}
