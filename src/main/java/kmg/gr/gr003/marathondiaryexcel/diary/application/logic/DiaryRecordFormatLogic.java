package kmg.gr.gr003.marathondiaryexcel.diary.application.logic;

import java.time.LocalDate;

import org.springframework.stereotype.Component;

import kmg.core.infrastructure.type.KmgString;
import kmg.gr.gr003.marathondiaryexcel.diary.application.model.DiaryRecordModel;
import kmg.gr.gr003.marathondiaryexcel.diary.application.types.DiaryColumnDataTypes;
import kmg.gr.gr003.marathondiaryexcel.diary.application.types.DiaryRecordColumnTypes;

/**
 * 日記の値を表示用の文字列にするロジック
 * <p>
 * 日付は {@code yyyy-MM-dd}、時刻と時間は {@code H:mm}、整数はそのままの数字とする。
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
public class DiaryRecordFormatLogic {

    /**
     * 1 時間の分
     *
     * @since 0.2.0
     */
    private static final long MINUTES_PER_HOUR = 60L;

    /**
     * デフォルトコンストラクタ
     *
     * @since 0.2.0
     */
    public DiaryRecordFormatLogic() {

        // 処理なし
    }

    /**
     * 分を {@code H:mm} にする。
     *
     * @since 0.2.0
     *
     * @param minutes
     *                分
     *
     * @return 表示用の文字列。{@code null} のときは空文字
     */
    public String formatMinutes(final Long minutes) {

        final String result;

        /* 値が無いか */
        if (minutes == null) {

            // 無い場合

            // 空文字にする
            result = KmgString.EMPTY;
            return result;

        }

        final long   value    = minutes;
        final long   absolute = Math.abs(value);
        final long   hours    = absolute / DiaryRecordFormatLogic.MINUTES_PER_HOUR;
        final long   rest     = absolute % DiaryRecordFormatLogic.MINUTES_PER_HOUR;
        final String sign     = value < 0 ? "-" : KmgString.EMPTY;                                              //$NON-NLS-1$
        final String restText = rest < 10 ? KmgString.concat("0", String.valueOf(rest)) : String.valueOf(rest); //$NON-NLS-1$
        result = KmgString.concat(sign, String.valueOf(hours), ":", restText); //$NON-NLS-1$
        return result;

    }

    /**
     * 空かもしれない数値を表示用の文字列にする。
     *
     * @since 0.2.0
     *
     * @param dataType
     *                 データ型
     * @param value
     *                 数値
     *
     * @return 表示用の文字列。空のときは空文字
     */
    private String formatNullableNumber(final DiaryColumnDataTypes dataType, final Long value) {

        final String result;

        /* 値が無いか */
        if (value == null) {

            // 無い場合

            // 空文字にする
            result = KmgString.EMPTY;

        } else {

            // ある場合

            // データ型に合わせて文字列にする
            result = this.formatNumber(dataType, value);

        }

        return result;

    }

    /**
     * 空かもしれない文字列を表示用にする。
     *
     * @since 0.2.0
     *
     * @param value
     *              文字列
     *
     * @return 文字列。空のときは空文字
     */
    private String formatNullableText(final String value) {

        final String result;

        /* 値が無いか */
        if (value == null) {

            // 無い場合

            // 空文字にする
            result = KmgString.EMPTY;

        } else {

            // ある場合

            // そのまま使う
            result = value;

        }

        return result;

    }

    /**
     * データ型に合わせて数値を表示用の文字列にする。
     *
     * @since 0.2.0
     *
     * @param dataType
     *                 データ型
     * @param value
     *                 数値（日付はエポック日、時刻と時間は分）
     *
     * @return 表示用の文字列
     */
    public String formatNumber(final DiaryColumnDataTypes dataType, final long value) {

        final String result = switch (dataType) {

            case DATE -> LocalDate.ofEpochDay(value).toString();

            case TIME, DURATION -> this.formatMinutes(value);

            case NONE, INTEGER, CATEGORY, TEXT -> String.valueOf(value);

        };
        return result;

    }

    /**
     * 行の列の値を表示用の文字列にする。
     *
     * @since 0.2.0
     *
     * @param record
     *               日記の行
     * @param column
     *               列
     *
     * @return 表示用の文字列。空のときは空文字
     */
    public String formatValue(final DiaryRecordModel record, final DiaryRecordColumnTypes column) {

        final String result = switch (column.getDataType()) {

            case DATE, TIME, DURATION, INTEGER ->
                this.formatNullableNumber(column.getDataType(), record.getNumericValue(column));

            case CATEGORY, TEXT -> this.formatNullableText(record.getTextValue(column));

            case NONE -> KmgString.EMPTY;

        };
        return result;

    }

}
