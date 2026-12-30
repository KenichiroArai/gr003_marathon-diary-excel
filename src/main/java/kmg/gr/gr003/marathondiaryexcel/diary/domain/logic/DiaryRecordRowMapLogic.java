package kmg.gr.gr003.marathondiaryexcel.diary.domain.logic;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.stereotype.Component;

import kmg.gr.gr003.marathondiaryexcel.diary.application.model.DiaryRecordModel;
import kmg.gr.gr003.marathondiaryexcel.diary.application.types.DiaryRecordColumnTypes;
import kmg.gr.gr003.marathondiaryexcel.diary.domain.dto.DiaryRecordCellDto;
import kmg.gr.gr003.marathondiaryexcel.diary.domain.dto.DiaryRecordRowDto;
import kmg.gr.gr003.marathondiaryexcel.diary.domain.dto.DiaryRecordSheetDto;

/**
 * 日シートの値を、見出し名で列に対応付けて日記の行にするロジック
 * <p>
 * 日付はファイル名の年月とシート名の日から作る。時刻・時間は Excel のシリアル値（1 日 = 1.0）を分にする。
 * </p>
 *
 * @author KenichiroArai
 *
 * @since 0.2.0
 *
 * @version 0.2.0
 */
@Component
public class DiaryRecordRowMapLogic {

    /**
     * 1 日の分
     *
     * @since 0.2.0
     */
    private static final double MINUTES_PER_DAY = 1440d;

    /**
     * 1 時間の分
     *
     * @since 0.2.0
     */
    private static final long MINUTES_PER_HOUR = 60L;

    /**
     * 日として読むシート名の数字の最大桁数
     *
     * @since 0.2.0
     */
    private static final int MAX_DAY_DIGITS = 2;

    /**
     * 文字列の時刻（H:mm または H:mm:ss）
     *
     * @since 0.2.0
     */
    private static final Pattern TIME_TEXT = Pattern.compile("^([0-9]{1,3}):([0-9]{2})(:[0-9]{2})?$"); //$NON-NLS-1$

    /**
     * 数字以外
     *
     * @since 0.2.0
     */
    private static final Pattern NON_DIGITS = Pattern.compile("[^0-9]"); //$NON-NLS-1$

    /**
     * セルを返す。列が無いときは空のセルとする。
     *
     * @since 0.2.0
     *
     * @param row
     *              行
     * @param index
     *              列の位置。無いときは {@code null}
     *
     * @return セル
     */
    private static DiaryRecordCellDto cellAt(final DiaryRecordRowDto row, final Integer index) {

        final DiaryRecordCellDto result;

        /* 列があるか */
        if ((index == null) || (index.intValue() >= row.getCells().size())) {

            // 無い場合

            // 空のセルにする
            result = new DiaryRecordCellDto(null, null);

        } else {

            // ある場合

            // その位置のセルを使う
            result = row.getCells().get(index);

        }

        return result;

    }

    /**
     * 日記のデータ行か判定する。判定に使う列のいずれかが空でなければデータ行とする。
     *
     * @since 0.2.0
     *
     * @param row
     *                行
     * @param indexes
     *                列ごとの位置
     *
     * @return データ行なら true
     */
    private static boolean isDataRow(final DiaryRecordRowDto row, final Map<DiaryRecordColumnTypes, Integer> indexes) {

        boolean result = false;

        for (final DiaryRecordColumnTypes column : DiaryRecordColumnTypes.values()) {

            /* 判定に使う列か */
            if (!column.isDataRowIndicator()) {

                // 使わない場合

                // 次の列へ
                continue;

            }

            final DiaryRecordCellDto cell = DiaryRecordRowMapLogic.cellAt(row, indexes.get(column));
            result = result || !cell.isBlank();

        }

        return result;

    }

    /**
     * セルを整数にする。
     *
     * @since 0.2.0
     *
     * @param cell
     *             セル
     *
     * @return 整数。空や数字でないときは {@code null}
     */
    private static Long toLong(final DiaryRecordCellDto cell) {

        Long result = null;

        /* 数値か */
        if (cell.getNumericValue() != null) {

            // 数値の場合

            // 四捨五入する
            result = Math.round(cell.getNumericValue());
            return result;

        }

        /* 文字列が無いか */
        if (cell.getTextValue() == null) {

            // 無い場合

            // 空とする
            return result;

        }

        try {

            result = Long.valueOf(cell.getTextValue());

        } catch (@SuppressWarnings("unused") final NumberFormatException e) {

            // 数字でない場合

            // 空とする
            result = null;

        }

        return result;

    }

    /**
     * セルを分にする。
     *
     * @since 0.2.0
     *
     * @param cell
     *             セル
     *
     * @return 分。空や時刻でないときは {@code null}
     */
    private static Long toMinutes(final DiaryRecordCellDto cell) {

        Long result = null;

        /* 数値か */
        if (cell.getNumericValue() != null) {

            // 数値の場合

            // シリアル値を分にする
            result = Math.round(cell.getNumericValue().doubleValue() * DiaryRecordRowMapLogic.MINUTES_PER_DAY);
            return result;

        }

        /* 文字列が無いか */
        if (cell.getTextValue() == null) {

            // 無い場合

            // 空とする
            return result;

        }

        final Matcher matcher = DiaryRecordRowMapLogic.TIME_TEXT.matcher(cell.getTextValue());

        /* 時刻の形か */
        if (matcher.matches()) {

            // 時刻の場合

            // 時と分から分にする
            final long hours   = Long.parseLong(matcher.group(1));
            final long minutes = Long.parseLong(matcher.group(2));
            result = (hours * DiaryRecordRowMapLogic.MINUTES_PER_HOUR) + minutes;

        }

        return result;

    }

    /**
     * 行の値を日記の行にする。
     *
     * @since 0.2.0
     *
     * @param relativePath
     *                     ルートからの相対パス
     * @param sheetName
     *                     シート名
     * @param date
     *                     日付
     * @param row
     *                     行
     * @param indexes
     *                     列ごとの位置
     *
     * @return 日記の行
     */
    private static DiaryRecordModel toRecord(final String relativePath, final String sheetName, final LocalDate date,
        final DiaryRecordRowDto row, final Map<DiaryRecordColumnTypes, Integer> indexes) {

        final DiaryRecordModel result = new DiaryRecordModel(date, relativePath, sheetName, row.getRowNumber(),
            DiaryRecordRowMapLogic
                .toLong(DiaryRecordRowMapLogic.cellAt(row, indexes.get(DiaryRecordColumnTypes.NUMBER))),
            DiaryRecordRowMapLogic
                .toMinutes(DiaryRecordRowMapLogic.cellAt(row, indexes.get(DiaryRecordColumnTypes.START))),
            DiaryRecordRowMapLogic
                .toMinutes(DiaryRecordRowMapLogic.cellAt(row, indexes.get(DiaryRecordColumnTypes.END))),
            DiaryRecordRowMapLogic
                .toMinutes(DiaryRecordRowMapLogic.cellAt(row, indexes.get(DiaryRecordColumnTypes.DURATION))),
            DiaryRecordRowMapLogic
                .toText(DiaryRecordRowMapLogic.cellAt(row, indexes.get(DiaryRecordColumnTypes.TICKET_NUMBER))),
            DiaryRecordRowMapLogic
                .toText(DiaryRecordRowMapLogic.cellAt(row, indexes.get(DiaryRecordColumnTypes.CATEGORY))),
            DiaryRecordRowMapLogic
                .toLong(DiaryRecordRowMapLogic.cellAt(row, indexes.get(DiaryRecordColumnTypes.SEQUENCE))),
            DiaryRecordRowMapLogic
                .toText(DiaryRecordRowMapLogic.cellAt(row, indexes.get(DiaryRecordColumnTypes.CONTENT))),
            DiaryRecordRowMapLogic
                .toText(DiaryRecordRowMapLogic.cellAt(row, indexes.get(DiaryRecordColumnTypes.TICKET_STATUS))));
        return result;

    }

    /**
     * セルを文字列にする。数値は整数なら小数点以下を付けない。
     *
     * @since 0.2.0
     *
     * @param cell
     *             セル
     *
     * @return 文字列。空のときは {@code null}
     */
    private static String toText(final DiaryRecordCellDto cell) {

        final String result;

        /* 数値か */
        if (cell.getNumericValue() != null) {

            // 数値の場合

            // 末尾の 0 を除いて文字列にする
            result = BigDecimal.valueOf(cell.getNumericValue()).stripTrailingZeros().toPlainString();

        } else {

            // 数値でない場合

            // 文字列をそのまま使う
            result = cell.getTextValue();

        }

        return result;

    }

    /**
     * 分類ロジック（シート名の正規化）
     *
     * @since 0.2.0
     */
    private final DiaryTypeClassifyLogic classifyLogic;

    /**
     * ヘッダのルール（旧見出しの読み替え）
     *
     * @since 0.2.0
     */
    private final DiaryFormatHeaderRules headerRules;

    /**
     * コンストラクタ
     *
     * @since 0.2.0
     *
     * @param classifyLogic
     *                      分類ロジック
     * @param headerRules
     *                      ヘッダのルール
     */
    public DiaryRecordRowMapLogic(final DiaryTypeClassifyLogic classifyLogic,
        final DiaryFormatHeaderRules headerRules) {

        this.classifyLogic = classifyLogic;
        this.headerRules = headerRules;

    }

    /**
     * 見出しから、列ごとの位置を求める。同じ見出しが複数あるときは左の列を使う。
     *
     * @since 0.2.0
     *
     * @param headers
     *                見出し
     *
     * @return 列ごとの位置。見出しが無い列は含まない
     */
    public Map<DiaryRecordColumnTypes, Integer> resolveColumnIndexes(final List<String> headers) {

        final Map<DiaryRecordColumnTypes, Integer> result = new EnumMap<>(DiaryRecordColumnTypes.class);

        for (int i = headers.size() - 1; i >= 0; i--) {

            final String normalized = this.headerRules.normalizeLabel(headers.get(i));

            for (final DiaryRecordColumnTypes column : DiaryRecordColumnTypes.values()) {

                /* 見出しから読む列で、見出し名が一致するか */
                if (column.isFromHeader() && normalized.equals(column.getLabel())) {

                    // 一致する場合

                    // 位置を覚える（右から見るため、最後に左の列が残る）
                    result.put(column, i);

                }

            }

        }

        return result;

    }

    /**
     * シート名から日を求める。
     *
     * @since 0.2.0
     *
     * @param yearMonth
     *                  年月
     * @param sheetName
     *                  シート名
     *
     * @return 日付。日として読めない、またはその月に無い日のときは {@code null}
     */
    public LocalDate resolveDate(final YearMonth yearMonth, final String sheetName) {

        LocalDate result = null;

        final String normalized = this.classifyLogic.normalizeSheetName(sheetName);
        final String digits     = DiaryRecordRowMapLogic.NON_DIGITS.matcher(normalized).replaceAll(""); //$NON-NLS-1$

        /* 日として読める桁数か */
        if (digits.isEmpty() || (digits.length() > DiaryRecordRowMapLogic.MAX_DAY_DIGITS)) {

            // 読めない場合

            // 日付なしとする
            return result;

        }

        final int day = Integer.parseInt(digits);

        /* その月にある日か */
        if (yearMonth.isValidDay(day)) {

            // ある場合

            // 日付にする
            result = yearMonth.atDay(day);

        }

        return result;

    }

    /**
     * 日シートの値を日記の行にする。
     *
     * @since 0.2.0
     *
     * @param relativePath
     *                     ルートからの相対パス
     * @param yearMonth
     *                     ファイル名の年月
     * @param sheet
     *                     日シートの値
     *
     * @return 日記の行。日付が作れないシートは空
     */
    public List<DiaryRecordModel> toRecords(final String relativePath, final YearMonth yearMonth,
        final DiaryRecordSheetDto sheet) {

        final List<DiaryRecordModel> result = new ArrayList<>();
        final LocalDate              date   = this.resolveDate(yearMonth, sheet.getSheetName());

        /* 日付が作れないか */
        if (date == null) {

            // 作れない場合

            // 行にしない
            return result;

        }

        final Map<DiaryRecordColumnTypes, Integer> indexes = this.resolveColumnIndexes(sheet.getHeaders());

        for (final DiaryRecordRowDto row : sheet.getRows()) {

            /* 日記のデータ行か */
            if (!DiaryRecordRowMapLogic.isDataRow(row, indexes)) {

                // データ行でない場合

                // 飛ばす
                continue;

            }

            result.add(DiaryRecordRowMapLogic.toRecord(relativePath, sheet.getSheetName(), date, row, indexes));

        }

        return result;

    }

}
