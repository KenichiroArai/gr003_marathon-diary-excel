package kmg.gr.gr003.marathondiaryexcel.diary.application.types;

import java.util.HashMap;
import java.util.Map;

import kmg.core.infrastructure.cmn.KmgCmnTypes;

/**
 * 推移の分析で期間をまとめる粒度の種類
 *
 * @author KenichiroArai
 *
 * @since 0.2.0
 *
 * @version 0.2.0
 */
@SuppressWarnings("nls")
public enum DiaryTrendGranularityTypes implements KmgCmnTypes<String> {

    /* 定義：開始 */

    /**
     * 指定無し
     *
     * @since 0.2.0
     */
    NONE("指定無し", "None", "指定無し"),

    /**
     * 日
     *
     * @since 0.2.0
     */
    DAY("日", "Day", "日ごとにまとめる"),

    /**
     * 月
     *
     * @since 0.2.0
     */
    MONTH("月", "Month", "月ごとにまとめる"),

    /**
     * 年
     *
     * @since 0.2.0
     */
    YEAR("年", "Year", "年ごとにまとめる"),

    /* 定義：終了 */
    ;

    /**
     * 種類のマップ
     *
     * @since 0.2.0
     */
    private static final Map<String, DiaryTrendGranularityTypes> VALUES_MAP = new HashMap<>();

    static {

        /* 種類のマップにプット */
        for (final DiaryTrendGranularityTypes type : DiaryTrendGranularityTypes.values()) {

            DiaryTrendGranularityTypes.VALUES_MAP.put(type.get(), type);

        }

    }

    /**
     * デフォルトの種類を返す
     *
     * @since 0.2.0
     *
     * @return デフォルト値
     */
    public static DiaryTrendGranularityTypes getDefault() {

        final DiaryTrendGranularityTypes result = NONE;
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
    public static DiaryTrendGranularityTypes getEnum(final String key) {

        final DiaryTrendGranularityTypes result;
        final DiaryTrendGranularityTypes found = DiaryTrendGranularityTypes.VALUES_MAP.get(key);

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
    DiaryTrendGranularityTypes(final String displayName, final String key, final String detail) {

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
