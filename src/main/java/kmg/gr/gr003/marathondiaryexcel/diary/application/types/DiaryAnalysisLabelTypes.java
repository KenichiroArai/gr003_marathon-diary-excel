package kmg.gr.gr003.marathondiaryexcel.diary.application.types;

import java.util.HashMap;
import java.util.Map;

import kmg.core.infrastructure.cmn.KmgCmnTypes;

/**
 * 分析の要約・集計表に出す固定の文言の種類
 * <p>
 * 表示名を画面に出す文言とする。
 * </p>
 *
 * @author KenichiroArai
 *
 * @since 0.2.0
 *
 * @version 0.2.0
 */
@SuppressWarnings("nls")
public enum DiaryAnalysisLabelTypes implements KmgCmnTypes<String> {

    /* 定義：開始 */

    /**
     * 指定無し
     *
     * @since 0.2.0
     */
    NONE("指定無し", "None", "指定無し"),

    /**
     * 空欄
     *
     * @since 0.2.0
     */
    BLANK("(空欄)", "Blank", "値が空の行をまとめた区分"),

    /**
     * その他
     *
     * @since 0.2.0
     */
    OTHER("その他", "Other", "上位に入らない値をまとめた区分"),

    /**
     * 件数
     *
     * @since 0.2.0
     */
    COUNT("件数", "Count", "対象の行数"),

    /**
     * 合計時間
     *
     * @since 0.2.0
     */
    TOTAL_DURATION("合計時間", "TotalDuration", "対象の行の時間の合計"),

    /**
     * 空欄数
     *
     * @since 0.2.0
     */
    BLANK_COUNT("空欄数", "BlankCount", "列の値が空の行数"),

    /**
     * 最小
     *
     * @since 0.2.0
     */
    MIN("最小", "Min", "列の値の最小"),

    /**
     * 最大
     *
     * @since 0.2.0
     */
    MAX("最大", "Max", "列の値の最大"),

    /**
     * 平均
     *
     * @since 0.2.0
     */
    AVERAGE("平均", "Average", "列の値の平均（四捨五入）"),

    /**
     * 中央値
     *
     * @since 0.2.0
     */
    MEDIAN("中央値", "Median", "列の値の中央値（偶数件のときは小さい方）"),

    /**
     * 種類数
     *
     * @since 0.2.0
     */
    DISTINCT_COUNT("種類数", "DistinctCount", "1 件以上ある値の種類の数"),

    /**
     * リスト外の値の数
     *
     * @since 0.2.0
     */
    NOT_IN_LIST_COUNT("リスト外の値の数", "NotInListCount", "「リスト」シートに無い値の種類の数"),

    /**
     * 期間数
     *
     * @since 0.2.0
     */
    PERIOD_COUNT("期間数", "PeriodCount", "推移の期間の数"),

    /**
     * 時
     *
     * @since 0.2.0
     */
    HOUR_SUFFIX("時", "HourSuffix", "時台の区分の後ろに付ける文字"),

    /**
     * 範囲の区切り
     *
     * @since 0.2.0
     */
    RANGE_SEPARATOR("〜", "RangeSeparator", "ヒストグラムの区間の下限と上限の間に置く文字"),

    /* 定義：終了 */
    ;

    /**
     * 種類のマップ
     *
     * @since 0.2.0
     */
    private static final Map<String, DiaryAnalysisLabelTypes> VALUES_MAP = new HashMap<>();

    static {

        /* 種類のマップにプット */
        for (final DiaryAnalysisLabelTypes type : DiaryAnalysisLabelTypes.values()) {

            DiaryAnalysisLabelTypes.VALUES_MAP.put(type.get(), type);

        }

    }

    /**
     * デフォルトの種類を返す
     *
     * @since 0.2.0
     *
     * @return デフォルト値
     */
    public static DiaryAnalysisLabelTypes getDefault() {

        final DiaryAnalysisLabelTypes result = NONE;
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
    public static DiaryAnalysisLabelTypes getEnum(final String key) {

        final DiaryAnalysisLabelTypes result;
        final DiaryAnalysisLabelTypes found = DiaryAnalysisLabelTypes.VALUES_MAP.get(key);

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
     */
    DiaryAnalysisLabelTypes(final String displayName, final String key, final String detail) {

        this.displayName = displayName;
        this.key = key;
        this.detail = detail;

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
