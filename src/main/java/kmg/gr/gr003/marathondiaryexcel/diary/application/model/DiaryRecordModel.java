package kmg.gr.gr003.marathondiaryexcel.diary.application.model;

import java.time.LocalDate;

import kmg.gr.gr003.marathondiaryexcel.diary.application.types.DiaryRecordColumnTypes;

/**
 * 日記の 1 行（日シートの 1 データ行）
 * <p>
 * 時刻と時間は分で持つ。空のセルは {@code null} とする。
 * </p>
 *
 * @author KenichiroArai
 *
 * @since 0.2.0
 *
 * @version 0.2.0
 */
public class DiaryRecordModel {

    /**
     * 日付
     *
     * @since 0.2.0
     */
    private final LocalDate date;

    /**
     * ルートからの相対パス
     *
     * @since 0.2.0
     */
    private final String relativePath;

    /**
     * シート名
     *
     * @since 0.2.0
     */
    private final String sheetName;

    /**
     * Excel の行番号（1 始まり）
     *
     * @since 0.2.0
     */
    private final int rowNumber;

    /**
     * 番号
     *
     * @since 0.2.0
     */
    private final Long number;

    /**
     * 開始（0 時からの分）
     *
     * @since 0.2.0
     */
    private final Long startMinutes;

    /**
     * 終了（0 時からの分）
     *
     * @since 0.2.0
     */
    private final Long endMinutes;

    /**
     * 時間（分）
     *
     * @since 0.2.0
     */
    private final Long durationMinutes;

    /**
     * チケット番号
     *
     * @since 0.2.0
     */
    private final String ticketNumber;

    /**
     * カテゴリ
     *
     * @since 0.2.0
     */
    private final String category;

    /**
     * 連番
     *
     * @since 0.2.0
     */
    private final Long sequence;

    /**
     * 内容
     *
     * @since 0.2.0
     */
    private final String content;

    /**
     * チケット状態
     *
     * @since 0.2.0
     */
    private final String ticketStatus;

    /**
     * コンストラクタ
     *
     * @since 0.2.0
     *
     * @param date
     *                        日付
     * @param relativePath
     *                        ルートからの相対パス
     * @param sheetName
     *                        シート名
     * @param rowNumber
     *                        Excel の行番号（1 始まり）
     * @param number
     *                        番号
     * @param startMinutes
     *                        開始（分）
     * @param endMinutes
     *                        終了（分）
     * @param durationMinutes
     *                        時間（分）
     * @param ticketNumber
     *                        チケット番号
     * @param category
     *                        カテゴリ
     * @param sequence
     *                        連番
     * @param content
     *                        内容
     * @param ticketStatus
     *                        チケット状態
     */
    public DiaryRecordModel(final LocalDate date, final String relativePath, final String sheetName,
        final int rowNumber, final Long number, final Long startMinutes, final Long endMinutes,
        final Long durationMinutes, final String ticketNumber, final String category, final Long sequence,
        final String content, final String ticketStatus) {

        this.date = date;
        this.relativePath = relativePath;
        this.sheetName = sheetName;
        this.rowNumber = rowNumber;
        this.number = number;
        this.startMinutes = startMinutes;
        this.endMinutes = endMinutes;
        this.durationMinutes = durationMinutes;
        this.ticketNumber = ticketNumber;
        this.category = category;
        this.sequence = sequence;
        this.content = content;
        this.ticketStatus = ticketStatus;

    }

    /**
     * 日付を返す。
     *
     * @since 0.2.0
     *
     * @return 日付
     */
    public LocalDate getDate() {

        final LocalDate result = this.date;
        return result;

    }

    /**
     * 時間（分）を返す。
     *
     * @since 0.2.0
     *
     * @return 時間（分）。空のときは {@code null}
     */
    public Long getDurationMinutes() {

        final Long result = this.durationMinutes;
        return result;

    }

    /**
     * 数値として扱う列の値を返す。
     * <p>
     * 日付はエポック日、時刻と時間は分、整数はそのままの値とする。文字列の列は {@code null} を返す。
     * </p>
     *
     * @since 0.2.0
     *
     * @param column
     *               列
     *
     * @return 値。空や数値でない列のときは {@code null}
     */
    public Long getNumericValue(final DiaryRecordColumnTypes column) {

        final Long result = switch (column) {

            case DATE -> this.date.toEpochDay();

            case NUMBER -> this.number;

            case START -> this.startMinutes;

            case END -> this.endMinutes;

            case DURATION -> this.durationMinutes;

            case SEQUENCE -> this.sequence;

            case NONE, TICKET_NUMBER, CATEGORY, CONTENT, TICKET_STATUS -> null;

        };
        return result;

    }

    /**
     * ルートからの相対パスを返す。
     *
     * @since 0.2.0
     *
     * @return 相対パス
     */
    public String getRelativePath() {

        final String result = this.relativePath;
        return result;

    }

    /**
     * Excel の行番号を返す。
     *
     * @since 0.2.0
     *
     * @return 行番号（1 始まり）
     */
    public int getRowNumber() {

        final int result = this.rowNumber;
        return result;

    }

    /**
     * シート名を返す。
     *
     * @since 0.2.0
     *
     * @return シート名
     */
    public String getSheetName() {

        final String result = this.sheetName;
        return result;

    }

    /**
     * 文字列として扱う列の値を返す。
     *
     * @since 0.2.0
     *
     * @param column
     *               列
     *
     * @return 値。空や文字列でない列のときは {@code null}
     */
    public String getTextValue(final DiaryRecordColumnTypes column) {

        final String result = switch (column) {

            case TICKET_NUMBER -> this.ticketNumber;

            case CATEGORY -> this.category;

            case CONTENT -> this.content;

            case TICKET_STATUS -> this.ticketStatus;

            case NONE, DATE, NUMBER, START, END, DURATION, SEQUENCE -> null;

        };
        return result;

    }

}
