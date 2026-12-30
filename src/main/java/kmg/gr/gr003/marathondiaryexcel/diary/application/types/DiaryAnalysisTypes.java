package kmg.gr.gr003.marathondiaryexcel.diary.application.types;

import java.util.HashMap;
import java.util.Map;

import kmg.core.infrastructure.cmn.KmgCmnTypes;

/**
 * 分析タイプの種類
 * <p>
 * 分析の内容と、その内容に合う既定のグラフの種類を持つ。どの列で使えるかは {@link DiaryColumnDataTypes} が決める。
 * </p>
 *
 * @author KenichiroArai
 *
 * @since 0.2.0
 *
 * @version 0.2.0
 */
@SuppressWarnings("nls")
public enum DiaryAnalysisTypes implements KmgCmnTypes<String> {

    /* 定義：開始 */

    /**
     * 指定無し
     *
     * @since 0.2.0
     */
    NONE("指定無し", "None", "指定無し", DiaryChartTypes.NONE),

    /**
     * 基本統計
     *
     * @since 0.2.0
     */
    STATISTICS("基本統計", "Statistics", "件数・合計・平均・最小・最大・中央値", DiaryChartTypes.TABLE),

    /**
     * 値ごとの集計
     *
     * @since 0.2.0
     */
    FREQUENCY("値ごとの集計", "Frequency", "値ごとの件数・合計時間・構成比。値の種類が少なければ円グラフ、多ければ横棒グラフ", DiaryChartTypes.PIE),

    /**
     * 分布
     *
     * @since 0.2.0
     */
    HISTOGRAM("分布", "Histogram", "値を等間隔の階級に分けた件数", DiaryChartTypes.BAR),

    /**
     * 推移
     *
     * @since 0.2.0
     */
    TREND("推移", "Trend", "日・月・年ごとの件数と合計時間の推移", DiaryChartTypes.LINE),

    /**
     * 曜日別
     *
     * @since 0.2.0
     */
    WEEKDAY("曜日別", "Weekday", "曜日ごとの件数と合計時間", DiaryChartTypes.BAR),

    /**
     * 時間帯別
     *
     * @since 0.2.0
     */
    HOUR_OF_DAY("時間帯別", "HourOfDay", "時刻の時（0〜23 時）ごとの件数と合計時間", DiaryChartTypes.BAR),

    /**
     * 作業名ごとの集計
     *
     * @since 0.2.0
     */
    TOPIC("作業名ごとの集計", "Topic", "内容の区切り文字より前を作業名とみなした件数と合計時間", DiaryChartTypes.HORIZONTAL_BAR),

    /* 定義：終了 */
    ;

    /**
     * 種類のマップ
     *
     * @since 0.2.0
     */
    private static final Map<String, DiaryAnalysisTypes> VALUES_MAP = new HashMap<>();

    static {

        /* 種類のマップにプット */
        for (final DiaryAnalysisTypes type : DiaryAnalysisTypes.values()) {

            DiaryAnalysisTypes.VALUES_MAP.put(type.get(), type);

        }

    }

    /**
     * デフォルトの種類を返す
     *
     * @since 0.2.0
     *
     * @return デフォルト値
     */
    public static DiaryAnalysisTypes getDefault() {

        final DiaryAnalysisTypes result = NONE;
        return result;

    }

    /**
     * キーに該当する種類を返す
     *
     * @since 0.2.0
     *
     * @param key
     *            キー
     *
     * @return 種類。無いときは NONE
     */
    public static DiaryAnalysisTypes getEnum(final String key) {

        final DiaryAnalysisTypes result;
        final DiaryAnalysisTypes found = DiaryAnalysisTypes.VALUES_MAP.get(key);

        /* 見つかったか */
        if (found == null) {

            // 無い場合

            // 指定無しにする
            result = NONE;

        } else {

            // ある場合

            // 見つかった種類を使う
            result = found;

        }

        return result;

    }

    /**
     * 初期値を返す
     *
     * @since 0.2.0
     *
     * @return 初期値
     */
    public static String getInitValue() {

        final String result = NONE.get();
        return result;

    }

    /**
     * 表示名
     *
     * @since 0.2.0
     */
    private final String displayName;

    /**
     * キー
     *
     * @since 0.2.0
     */
    private final String key;

    /**
     * 詳細
     *
     * @since 0.2.0
     */
    private final String detail;

    /**
     * 既定のグラフの種類
     *
     * @since 0.2.0
     */
    private final DiaryChartTypes chartType;

    /**
     * コンストラクタ
     *
     * @since 0.2.0
     *
     * @param displayName
     *                    表示名
     * @param key
     *                    キー
     * @param detail
     *                    詳細
     * @param chartType
     *                    既定のグラフの種類
     */
    DiaryAnalysisTypes(final String displayName, final String key, final String detail,
        final DiaryChartTypes chartType) {

        this.displayName = displayName;
        this.key = key;
        this.detail = detail;
        this.chartType = chartType;

    }

    /**
     * キーを返す
     *
     * @since 0.2.0
     *
     * @return キー
     */
    @Override
    public String get() {

        final String result = this.key;
        return result;

    }

    /**
     * 既定のグラフの種類を返す
     *
     * @since 0.2.0
     *
     * @return 既定のグラフの種類
     */
    public DiaryChartTypes getChartType() {

        final DiaryChartTypes result = this.chartType;
        return result;

    }

    /**
     * 詳細を返す
     *
     * @since 0.2.0
     *
     * @return 詳細
     */
    @Override
    public String getDetail() {

        final String result = this.detail;
        return result;

    }

    /**
     * 表示名を返す
     *
     * @since 0.2.0
     *
     * @return 表示名
     */
    @Override
    public String getDisplayName() {

        final String result = this.displayName;
        return result;

    }

    /**
     * キーを返す
     *
     * @since 0.2.0
     *
     * @return キー
     */
    @Override
    public String getKey() {

        final String result = this.key;
        return result;

    }

    /**
     * キーを返す
     *
     * @since 0.2.0
     *
     * @return キー
     */
    @Override
    public String toString() {

        final String result = this.key;
        return result;

    }

}
