package kmg.gr.gr003.marathondiaryexcel.diary.application.types;

import java.util.HashMap;
import java.util.Map;

import kmg.core.infrastructure.cmn.KmgCmnTypes;

/**
 * 日記チェックの不備の種類
 *
 * @author KenichiroArai
 *
 * @since 0.3.0
 *
 * @version 0.3.0
 */
@SuppressWarnings("nls")
public enum DiaryCheckIssueTypes implements KmgCmnTypes<String> {

    /* 定義：開始 */

    /**
     * 指定無し
     *
     * @since 0.3.0
     */
    NONE("指定無し", "None", "指定無し"),

    /**
     * 番号が無い
     *
     * @since 0.3.0
     */
    NUMBER_MISSING("番号が無い", "NumberMissing", "番号が無い"),

    /**
     * 最初の番号が 1 ではない
     *
     * @since 0.3.0
     */
    NUMBER_NOT_FROM_ONE("最初の番号が 1 ではない", "NumberNotFromOne", "最初の番号が 1 ではない"),

    /**
     * 番号が連番ではない
     *
     * @since 0.3.0
     */
    NUMBER_NOT_SEQUENTIAL("番号が連番ではない", "NumberNotSequential", "番号がひとつ前の番号 + 1 ではない"),

    /**
     * 開始が無い
     *
     * @since 0.3.0
     */
    START_MISSING("開始が無い", "StartMissing", "開始が無い"),

    /**
     * 開始が解釈後の終了より後
     *
     * @since 0.3.0
     */
    START_AFTER_END("開始が終了より後", "StartAfterEnd", "開始が解釈後の終了より後"),

    /**
     * 開始がひとつ前の行より前
     *
     * @since 0.3.0
     */
    START_BEFORE_PREVIOUS("開始がひとつ前より前", "StartBeforePrevious", "同じ日シートで、開始がひとつ前の終了または開始より前"),

    /**
     * 終了が無い
     *
     * @since 0.3.0
     */
    END_MISSING("終了が無い", "EndMissing", "作業中以外で終了が無い"),

    /**
     * 終了が開始より前
     *
     * @since 0.3.0
     */
    END_BEFORE_START("終了が開始より前", "EndBeforeStart", "解釈後の終了が開始より前"),

    /**
     * 時間が一致しない
     *
     * @since 0.3.0
     */
    DURATION_MISMATCH("時間が一致しない", "DurationMismatch", "時間が解釈後の終了から開始を引いた長さと一致しない"),

    /**
     * チケット番号が無い
     *
     * @since 0.3.0
     */
    TICKET_NUMBER_MISSING("チケット番号が無い", "TicketNumberMissing", "作業中以外でチケット番号が無い"),

    /**
     * カテゴリが無い
     *
     * @since 0.3.0
     */
    CATEGORY_MISSING("カテゴリが無い", "CategoryMissing", "作業中以外でカテゴリが無い"),

    /**
     * カテゴリがリストに無い
     *
     * @since 0.3.0
     */
    CATEGORY_NOT_IN_LIST("カテゴリがリストに無い", "CategoryNotInList", "カテゴリがそのファイルの「リスト」シートに無い"),

    /**
     * 連番が無い
     *
     * @since 0.3.0
     */
    SEQUENCE_MISSING("連番が無い", "SequenceMissing", "連番が無い"),

    /**
     * 連番が出現順と一致しない
     *
     * @since 0.3.0
     */
    SEQUENCE_MISMATCH("連番が一致しない", "SequenceMismatch", "連番がその日シートの同じカテゴリの出現順と一致しない"),

    /**
     * 内容が無い
     *
     * @since 0.3.0
     */
    CONTENT_MISSING("内容が無い", "ContentMissing", "作業中以外で内容が無い"),

    /**
     * チケット状態が済みではない
     *
     * @since 0.3.0
     */
    TICKET_STATUS_NOT_DONE("チケット状態が済みではない", "TicketStatusNotDone", "チケット状態が済みではない"),

    /* 定義：終了 */
    ;

    /**
     * 種類のマップ
     *
     * @since 0.3.0
     */
    private static final Map<String, DiaryCheckIssueTypes> VALUES_MAP = new HashMap<>();

    static {

        /* 種類のマップにプット */
        for (final DiaryCheckIssueTypes type : DiaryCheckIssueTypes.values()) {

            DiaryCheckIssueTypes.VALUES_MAP.put(type.get(), type);

        }

    }

    /**
     * デフォルトの種類を返す
     *
     * @since 0.3.0
     *
     * @return デフォルト値
     */
    public static DiaryCheckIssueTypes getDefault() {

        final DiaryCheckIssueTypes result = NONE;
        return result;

    }

    /**
     * キーに該当する種類を返す
     *
     * @since 0.3.0
     *
     * @param key
     *            キー
     *
     * @return 種類。無いときは NONE
     */
    public static DiaryCheckIssueTypes getEnum(final String key) {

        final DiaryCheckIssueTypes result;
        final DiaryCheckIssueTypes found = DiaryCheckIssueTypes.VALUES_MAP.get(key);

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
     * @since 0.3.0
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
     * @since 0.3.0
     */
    private final String displayName;

    /**
     * キー
     *
     * @since 0.3.0
     */
    private final String key;

    /**
     * 詳細
     *
     * @since 0.3.0
     */
    private final String detail;

    /**
     * コンストラクタ
     *
     * @since 0.3.0
     *
     * @param displayName
     *                    表示名
     * @param key
     *                    キー
     * @param detail
     *                    詳細
     */
    DiaryCheckIssueTypes(final String displayName, final String key, final String detail) {

        this.displayName = displayName;
        this.key = key;
        this.detail = detail;

    }

    /**
     * キーを返す
     *
     * @since 0.3.0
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
     * @since 0.3.0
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
     * @since 0.3.0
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
     * @since 0.3.0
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
     * @since 0.3.0
     *
     * @return キー
     */
    @Override
    public String toString() {

        final String result = this.key;
        return result;

    }

}
