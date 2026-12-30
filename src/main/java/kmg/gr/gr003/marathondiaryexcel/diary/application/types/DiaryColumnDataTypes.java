package kmg.gr.gr003.marathondiaryexcel.diary.application.types;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import kmg.core.infrastructure.cmn.KmgCmnTypes;

/**
 * 日記の列のデータ型の種類
 * <p>
 * データ型ごとに、使える分析タイプを先頭が既定となる順で持つ。
 * </p>
 *
 * @author KenichiroArai
 *
 * @since 0.2.0
 *
 * @version 0.2.0
 */
@SuppressWarnings("nls")
public enum DiaryColumnDataTypes implements KmgCmnTypes<String> {

    /* 定義：開始 */

    /**
     * 指定無し
     *
     * @since 0.2.0
     */
    NONE("指定無し", "None", "指定無し", List.of()),

    /**
     * 日付
     *
     * @since 0.2.0
     */
    DATE("日付", "Date", "年月日", List.of(DiaryAnalysisTypes.TREND, DiaryAnalysisTypes.WEEKDAY)),

    /**
     * 整数
     *
     * @since 0.2.0
     */
    INTEGER("整数", "Integer", "番号・連番などの整数",
        List.of(DiaryAnalysisTypes.STATISTICS, DiaryAnalysisTypes.HISTOGRAM)),

    /**
     * 時刻
     *
     * @since 0.2.0
     */
    TIME("時刻", "Time", "開始・終了などの時刻（分で持つ）",
        List.of(DiaryAnalysisTypes.HOUR_OF_DAY, DiaryAnalysisTypes.STATISTICS)),

    /**
     * 時間
     *
     * @since 0.2.0
     */
    DURATION("時間", "Duration", "経過時間（分で持つ）",
        List.of(DiaryAnalysisTypes.STATISTICS, DiaryAnalysisTypes.HISTOGRAM, DiaryAnalysisTypes.TREND)),

    /**
     * 区分
     *
     * @since 0.2.0
     */
    CATEGORY("区分", "Category", "カテゴリ・状態など、決まった値から選ぶ文字列",
        List.of(DiaryAnalysisTypes.FREQUENCY, DiaryAnalysisTypes.TREND)),

    /**
     * 文章
     *
     * @since 0.2.0
     */
    TEXT("文章", "Text", "内容など自由に書く文字列", List.of(DiaryAnalysisTypes.TOPIC, DiaryAnalysisTypes.FREQUENCY)),

    /* 定義：終了 */
    ;

    /**
     * 種類のマップ
     *
     * @since 0.2.0
     */
    private static final Map<String, DiaryColumnDataTypes> VALUES_MAP = new HashMap<>();

    static {

        /* 種類のマップにプット */
        for (final DiaryColumnDataTypes type : DiaryColumnDataTypes.values()) {

            DiaryColumnDataTypes.VALUES_MAP.put(type.get(), type);

        }

    }

    /**
     * デフォルトの種類を返す
     *
     * @since 0.2.0
     *
     * @return デフォルト値
     */
    public static DiaryColumnDataTypes getDefault() {

        final DiaryColumnDataTypes result = NONE;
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
    public static DiaryColumnDataTypes getEnum(final String key) {

        final DiaryColumnDataTypes result;
        final DiaryColumnDataTypes found = DiaryColumnDataTypes.VALUES_MAP.get(key);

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
     * 使える分析タイプ（先頭が既定）
     *
     * @since 0.2.0
     */
    private final List<DiaryAnalysisTypes> analysisTypes;

    /**
     * コンストラクタ
     *
     * @since 0.2.0
     *
     * @param displayName
     *                      表示名
     * @param key
     *                      キー
     * @param detail
     *                      詳細
     * @param analysisTypes
     *                      使える分析タイプ（先頭が既定）
     */
    DiaryColumnDataTypes(final String displayName, final String key, final String detail,
        final List<DiaryAnalysisTypes> analysisTypes) {

        this.displayName = displayName;
        this.key = key;
        this.detail = detail;
        this.analysisTypes = analysisTypes;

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
     * 使える分析タイプを返す
     *
     * @since 0.2.0
     *
     * @return 使える分析タイプ（先頭が既定）
     */
    public List<DiaryAnalysisTypes> getAnalysisTypes() {

        final List<DiaryAnalysisTypes> result = Collections.unmodifiableList(this.analysisTypes);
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
     * 分析タイプが使えるか判定する
     *
     * @since 0.2.0
     *
     * @param analysisType
     *                     分析タイプ
     *
     * @return 使えるなら true
     */
    public boolean supports(final DiaryAnalysisTypes analysisType) {

        final boolean result = this.analysisTypes.contains(analysisType);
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
