package kmg.gr.gr003.marathondiaryexcel.diary.application.types;

import java.util.HashMap;
import java.util.Map;

import kmg.core.infrastructure.cmn.KmgCmnTypes;

/**
 * 日記一覧・分析で扱う列の種類
 * <p>
 * 日シートの 1 行目の見出し名とデータ型、検索での扱いを持つ。並びは一覧の列の並びとする。列の値（カテゴリなど）は持たず、Excel の「リスト」シートと日シートから読む。
 * </p>
 *
 * @author KenichiroArai
 *
 * @since 0.2.0
 *
 * @version 0.2.0
 */
@SuppressWarnings("nls")
public enum DiaryRecordColumnTypes implements KmgCmnTypes<String> {

    /* 定義：開始 */

    /**
     * 指定無し
     *
     * @since 0.2.0
     */
    NONE("指定無し", "None", "指定無し", null, DiaryColumnDataTypes.NONE, false, false, false, false),

    /**
     * 日付
     *
     * @since 0.2.0
     */
    DATE("日付", "Date", "ファイル名の年月と日シート名の日から作る派生列", "日付", DiaryColumnDataTypes.DATE, false, false, false, false),

    /**
     * 番号
     *
     * @since 0.2.0
     */
    NUMBER("番号", "Number", "日記の通し番号", "番号", DiaryColumnDataTypes.INTEGER, true, false, false, true),

    /**
     * 開始
     *
     * @since 0.2.0
     */
    START("開始", "Start", "作業の開始時刻", "開始", DiaryColumnDataTypes.TIME, true, false, false, true),

    /**
     * 終了
     *
     * @since 0.2.0
     */
    END("終了", "End", "作業の終了時刻", "終了", DiaryColumnDataTypes.TIME, true, false, false, true),

    /**
     * 時間
     *
     * @since 0.2.0
     */
    DURATION("時間", "Duration", "作業時間（終了 - 開始）", "時間", DiaryColumnDataTypes.DURATION, true, false, false, false),

    /**
     * チケット番号
     *
     * @since 0.2.0
     */
    TICKET_NUMBER("チケット番号", "TicketNumber", "作業に対応するチケットの番号", "チケット番号", DiaryColumnDataTypes.CATEGORY, true, true,
        false, false),

    /**
     * カテゴリ
     *
     * @since 0.2.0
     */
    CATEGORY("カテゴリ", "Category", "作業のカテゴリ", "カテゴリ", DiaryColumnDataTypes.CATEGORY, true, true, true, false),

    /**
     * 連番
     *
     * @since 0.2.0
     */
    SEQUENCE("連番", "Sequence", "日ごとのカテゴリ内の連番", "連番", DiaryColumnDataTypes.INTEGER, true, false, false, false),

    /**
     * 内容
     *
     * @since 0.2.0
     */
    CONTENT("内容", "Content", "作業の内容", "内容", DiaryColumnDataTypes.TEXT, true, true, false, true),

    /**
     * チケット状態
     *
     * @since 0.2.0
     */
    TICKET_STATUS("チケット状態", "TicketStatus", "チケットの状態", "チケット状態", DiaryColumnDataTypes.CATEGORY, true, true, true,
        false),

    /* 定義：終了 */
    ;

    /**
     * 種類のマップ
     *
     * @since 0.2.0
     */
    private static final Map<String, DiaryRecordColumnTypes> VALUES_MAP = new HashMap<>();

    static {

        /* 種類のマップにプット */
        for (final DiaryRecordColumnTypes type : DiaryRecordColumnTypes.values()) {

            DiaryRecordColumnTypes.VALUES_MAP.put(type.get(), type);

        }

    }

    /**
     * デフォルトの種類を返す
     *
     * @since 0.2.0
     *
     * @return デフォルト値
     */
    public static DiaryRecordColumnTypes getDefault() {

        final DiaryRecordColumnTypes result = NONE;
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
    public static DiaryRecordColumnTypes getEnum(final String key) {

        final DiaryRecordColumnTypes result;
        final DiaryRecordColumnTypes found = DiaryRecordColumnTypes.VALUES_MAP.get(key);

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
     * 見出し名（日シートの 1 行目、「リスト」シートの 1 行目と突き合わせる名前）
     *
     * @since 0.2.0
     */
    private final String label;

    /**
     * データ型
     *
     * @since 0.2.0
     */
    private final DiaryColumnDataTypes dataType;

    /**
     * 日シートの見出しから読む列か
     *
     * @since 0.2.0
     */
    private final boolean fromHeader;

    /**
     * キーワード検索の対象か
     *
     * @since 0.2.0
     */
    private final boolean keywordTarget;

    /**
     * 「リスト」シートが無くても、データの値を選択肢にするか
     *
     * @since 0.2.0
     */
    private final boolean dataChoice;

    /**
     * 日記データ行の判定に使う列か（いずれかが空でなければデータ行とする）
     *
     * @since 0.2.0
     */
    private final boolean dataRowIndicator;

    /**
     * コンストラクタ
     *
     * @since 0.2.0
     *
     * @param displayName
     *                         表示名
     * @param key
     *                         キー
     * @param detail
     *                         詳細
     * @param label
     *                         見出し名
     * @param dataType
     *                         データ型
     * @param fromHeader
     *                         日シートの見出しから読む列か
     * @param keywordTarget
     *                         キーワード検索の対象か
     * @param dataChoice
     *                         データの値を選択肢にするか
     * @param dataRowIndicator
     *                         日記データ行の判定に使う列か
     */
    DiaryRecordColumnTypes(final String displayName, final String key, final String detail, final String label,
        final DiaryColumnDataTypes dataType, final boolean fromHeader, final boolean keywordTarget,
        final boolean dataChoice, final boolean dataRowIndicator) {

        this.displayName = displayName;
        this.key = key;
        this.detail = detail;
        this.label = label;
        this.dataType = dataType;
        this.fromHeader = fromHeader;
        this.keywordTarget = keywordTarget;
        this.dataChoice = dataChoice;
        this.dataRowIndicator = dataRowIndicator;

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
     * データ型を返す
     *
     * @since 0.2.0
     *
     * @return データ型
     */
    public DiaryColumnDataTypes getDataType() {

        final DiaryColumnDataTypes result = this.dataType;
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
     * 見出し名を返す
     *
     * @since 0.2.0
     *
     * @return 見出し名。NONE のときは {@code null}
     */
    public String getLabel() {

        final String result = this.label;
        return result;

    }

    /**
     * データの値を選択肢にするか
     *
     * @since 0.2.0
     *
     * @return 「リスト」シートが無くてもデータの値を選択肢にするなら true
     */
    public boolean isDataChoice() {

        final boolean result = this.dataChoice;
        return result;

    }

    /**
     * 日記データ行の判定に使う列か
     *
     * @since 0.2.0
     *
     * @return 判定に使うなら true
     */
    public boolean isDataRowIndicator() {

        final boolean result = this.dataRowIndicator;
        return result;

    }

    /**
     * 日シートの見出しから読む列か
     *
     * @since 0.2.0
     *
     * @return 見出しから読むなら true
     */
    public boolean isFromHeader() {

        final boolean result = this.fromHeader;
        return result;

    }

    /**
     * キーワード検索の対象か
     *
     * @since 0.2.0
     *
     * @return 対象なら true
     */
    public boolean isKeywordTarget() {

        final boolean result = this.keywordTarget;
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
