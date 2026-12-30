package kmg.gr.gr003.marathondiaryexcel.diary.repository.excel.dao;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import org.apache.poi.openxml4j.util.ZipSecureFile;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.springframework.stereotype.Repository;

import kmg.core.infrastructure.type.KmgString;
import kmg.gr.gr003.marathondiaryexcel.diary.domain.dto.DiaryRecordCellDto;
import kmg.gr.gr003.marathondiaryexcel.diary.domain.dto.DiaryRecordChoiceListDto;
import kmg.gr.gr003.marathondiaryexcel.diary.domain.dto.DiaryRecordFileDto;
import kmg.gr.gr003.marathondiaryexcel.diary.domain.dto.DiaryRecordRowDto;
import kmg.gr.gr003.marathondiaryexcel.diary.domain.dto.DiaryRecordSheetDto;
import kmg.gr.gr003.marathondiaryexcel.diary.domain.logic.DiaryTypeClassifyLogic;
import kmg.gr.gr003.marathondiaryexcel.diary.domain.repository.excel.dao.DiaryRecordExcelDao;
import kmg.gr.gr003.marathondiaryexcel.diary.domain.types.DiaryFileNameTypes;

/**
 * 日記一覧・分析用に日記 Excel の値を読む DAO の実装
 * <p>
 * 列の意味は解釈せず、見出しとセルの値をそのまま返す。列の対応付けは domain が行う。
 * </p>
 *
 * @author KenichiroArai
 *
 * @since 0.2.0
 *
 * @version 0.2.0
 */
@Repository
public class DiaryRecordExcelDaoImpl implements DiaryRecordExcelDao {

    /**
     * Zip bomb 判定の下限比率。正当な日記 Excel でも styles.xml が高圧縮になるため緩める
     *
     * @since 0.2.0
     */
    private static final double MIN_INFLATE_RATIO = 0.001d;

    static {

        ZipSecureFile.setMinInflateRatio(DiaryRecordExcelDaoImpl.MIN_INFLATE_RATIO);

    }

    /**
     * 数値を文字列にする。整数なら小数点以下を付けない。
     *
     * @since 0.2.0
     *
     * @param value
     *              数値
     *
     * @return 文字列
     */
    private static String formatNumber(final double value) {

        final BigDecimal decimal = BigDecimal.valueOf(value).stripTrailingZeros();
        final String     result  = decimal.toPlainString();
        return result;

    }

    /**
     * 見出しセルの文字列を読む。数式や空のセルは空文字とする。
     *
     * @since 0.2.0
     *
     * @param cell
     *                      セル
     * @param dataFormatter
     *                      書式
     *
     * @return 見出し
     */
    private static String readHeaderText(final Cell cell, final DataFormatter dataFormatter) {

        final String result;

        /* 見出しとして読めないセルか */
        if ((cell == null) || (cell.getCellType() == CellType.FORMULA)) {

            // 無い、または数式の場合

            // 空文字にする（合計の数式などを見出しにしない）
            result = ""; //$NON-NLS-1$
            return result;

        }

        result = dataFormatter.formatCellValue(cell).strip();
        return result;

    }

    /**
     * 1 行目の見出しを読む。末尾の空の見出しは除く。
     *
     * @since 0.2.0
     *
     * @param headerRow
     *                  1 行目
     *
     * @return 見出し（列の並び）
     */
    private static List<String> readHeaders(final Row headerRow) {

        final List<String> result = new ArrayList<>();

        /* 行が無いか */
        if (headerRow == null) {

            // 無い場合

            // 空を返す
            return result;

        }

        final DataFormatter dataFormatter = new DataFormatter();
        final short         lastCell      = headerRow.getLastCellNum();
        int                 lastLabeled   = -1;

        for (int colIndex = 0; colIndex < lastCell; colIndex++) {

            final String label = DiaryRecordExcelDaoImpl.readHeaderText(headerRow.getCell(colIndex), dataFormatter);
            result.add(label);

            /* 見出しがあるか */
            if (KmgString.isNotEmpty(label)) {

                // ある場合

                // 最後の見出しの位置を覚える
                lastLabeled = colIndex;

            }

        }

        final List<String> trimmed = new ArrayList<>(result.subList(0, lastLabeled + 1));
        result.clear();
        result.addAll(trimmed);
        return result;

    }

    /**
     * 日シートの 1 行を読む。
     *
     * @since 0.2.0
     *
     * @param row
     *                    行
     * @param columnCount
     *                    読む列数
     *
     * @return 行。空の行のときは {@code null}
     */
    private static DiaryRecordRowDto readRow(final Row row, final int columnCount) {

        DiaryRecordRowDto result = null;

        /* 行が無いか */
        if (row == null) {

            // 無い場合

            // 空の行として扱う
            return result;

        }

        final List<DiaryRecordCellDto> cells    = new ArrayList<>();
        boolean                        hasValue = false;

        for (int colIndex = 0; colIndex < columnCount; colIndex++) {

            final DiaryRecordCellDto cell = DiaryRecordExcelDaoImpl.toCellDto(row.getCell(colIndex));
            cells.add(cell);
            hasValue = hasValue || !cell.isBlank();

        }

        /* 空の行か */
        if (!hasValue) {

            // 空の場合

            // 行として扱わない
            return result;

        }

        result = new DiaryRecordRowDto(row.getRowNum() + 1, cells);
        return result;

    }

    /**
     * セルの値を DTO にする。数式セルは計算結果（キャッシュ値）を使う。
     *
     * @since 0.2.0
     *
     * @param cell
     *             セル
     *
     * @return セルの値
     */
    private static DiaryRecordCellDto toCellDto(final Cell cell) {

        final DiaryRecordCellDto result;

        /* セルが無いか */
        if (cell == null) {

            // 無い場合

            // 空のセルにする
            result = new DiaryRecordCellDto(null, null);
            return result;

        }

        CellType type = cell.getCellType();

        /* 数式か */
        if (type == CellType.FORMULA) {

            // 数式の場合

            // 計算結果の型を使う
            type = cell.getCachedFormulaResultType();

        }

        result = switch (type) {

            case NUMERIC -> new DiaryRecordCellDto(cell.getNumericCellValue(), null);

            case STRING -> DiaryRecordExcelDaoImpl.toTextCellDto(cell.getStringCellValue());

            case BOOLEAN -> new DiaryRecordCellDto(null, String.valueOf(cell.getBooleanCellValue()));

            // $CASES-OMITTED$
            default -> new DiaryRecordCellDto(null, null);

        };
        return result;

    }

    /**
     * 文字列のセルを DTO にする。空白だけの文字列は空のセルとする。
     *
     * @since 0.2.0
     *
     * @param text
     *             文字列
     *
     * @return セルの値
     */
    private static DiaryRecordCellDto toTextCellDto(final String text) {

        final DiaryRecordCellDto result;

        /* 空白だけか */
        if (KmgString.isBlank(text)) {

            // 空白だけの場合

            // 空のセルにする
            result = new DiaryRecordCellDto(null, null);

        } else {

            // 値がある場合

            // 前後の空白を除いて持つ
            result = new DiaryRecordCellDto(null, text.strip());

        }

        return result;

    }

    /**
     * セルの値を選択肢の文字列にする。
     *
     * @since 0.2.0
     *
     * @param cell
     *             セルの値
     *
     * @return 文字列。空のときは {@code null}
     */
    private static String toChoiceText(final DiaryRecordCellDto cell) {

        final String result;

        /* 数値か */
        if (cell.getNumericValue() != null) {

            // 数値の場合

            // 文字列にする
            result = DiaryRecordExcelDaoImpl.formatNumber(cell.getNumericValue());

        } else {

            // 数値でない場合

            // 文字列（空なら null）を使う
            result = cell.getTextValue();

        }

        return result;

    }

    /**
     * 分類ロジック（日シート判定・シート名の正規化）
     *
     * @since 0.2.0
     */
    private final DiaryTypeClassifyLogic classifyLogic;

    /**
     * コンストラクタ
     *
     * @since 0.2.0
     *
     * @param classifyLogic
     *                      分類ロジック
     */
    public DiaryRecordExcelDaoImpl(final DiaryTypeClassifyLogic classifyLogic) {

        this.classifyLogic = classifyLogic;

    }

    /**
     * 「リスト」シートか判定する。
     *
     * @since 0.2.0
     *
     * @param sheetName
     *                  シート名
     *
     * @return 「リスト」シートなら true
     */
    private boolean isListSheet(final String sheetName) {

        final String  normalized = this.classifyLogic.normalizeSheetName(sheetName);
        final boolean result     = KmgString.equals(normalized, DiaryFileNameTypes.LIST_SHEET.getFileName());
        return result;

    }

    /**
     * 「リスト」シートを、1 行目の見出しごとの選択肢の一覧として読む。
     *
     * @since 0.2.0
     *
     * @param sheet
     *              「リスト」シート
     *
     * @return 列ごとの値。見出しの無い列は読まない
     */
    private List<DiaryRecordChoiceListDto> readChoiceLists(final Sheet sheet) {

        final List<DiaryRecordChoiceListDto> result  = new ArrayList<>();
        final List<String>                   headers = DiaryRecordExcelDaoImpl.readHeaders(sheet.getRow(0));
        final int                            lastRow = sheet.getLastRowNum();

        for (int colIndex = 0; colIndex < headers.size(); colIndex++) {

            final String header = headers.get(colIndex);

            /* 見出しが無いか */
            if (KmgString.isEmpty(header)) {

                // 無い場合

                // 読まない
                continue;

            }

            final Set<String> values = new LinkedHashSet<>();

            for (int rowIndex = 1; rowIndex <= lastRow; rowIndex++) {

                final Row                row   = sheet.getRow(rowIndex);
                final Cell               cell  = row == null ? null : row.getCell(colIndex);
                final DiaryRecordCellDto value = DiaryRecordExcelDaoImpl.toCellDto(cell);
                final String             text  = DiaryRecordExcelDaoImpl.toChoiceText(value);

                /* 値があるか */
                if (text != null) {

                    // ある場合

                    // 重複を除いて出現順に加える
                    values.add(text);

                }

            }

            result.add(new DiaryRecordChoiceListDto(header, new ArrayList<>(values)));

        }

        return result;

    }

    /**
     * 日シートの見出しと空でない行を読む。
     *
     * @since 0.2.0
     *
     * @param sheet
     *              日シート
     *
     * @return 日シートの値
     */
    private DiaryRecordSheetDto readDaySheet(final Sheet sheet) {

        final List<String>            headers = DiaryRecordExcelDaoImpl.readHeaders(sheet.getRow(0));
        final List<DiaryRecordRowDto> rows    = new ArrayList<>();
        final int                     lastRow = sheet.getLastRowNum();

        for (int rowIndex = 1; rowIndex <= lastRow; rowIndex++) {

            final DiaryRecordRowDto row = DiaryRecordExcelDaoImpl.readRow(sheet.getRow(rowIndex), headers.size());

            /* 空の行か */
            if (row == null) {

                // 空の場合

                // 飛ばす
                continue;

            }

            rows.add(row);

        }

        final DiaryRecordSheetDto result = new DiaryRecordSheetDto(sheet.getSheetName(), headers, rows);
        return result;

    }

    /**
     * 日シートの見出しと空でない行、「リスト」シートの列ごとの値を読む。原本は書き換えない。
     *
     * @since 0.2.0
     *
     * @param file
     *             Excel ファイル
     *
     * @return 値
     *
     * @throws IOException
     *                     読み込みに失敗した場合
     */
    @Override
    public DiaryRecordFileDto readRecordFile(final Path file) throws IOException {

        final DiaryRecordFileDto             result;
        final List<DiaryRecordSheetDto>      daySheets   = new ArrayList<>();
        final List<DiaryRecordChoiceListDto> choiceLists = new ArrayList<>();

        try (InputStream inputStream = Files.newInputStream(file);
            Workbook workbook = WorkbookFactory.create(inputStream)) {

            final int sheetCount = workbook.getNumberOfSheets();

            for (int i = 0; i < sheetCount; i++) {

                final Sheet   sheet = workbook.getSheetAt(i);
                final String  name  = sheet.getSheetName();
                final boolean day   = this.classifyLogic.isDaySheet(name);

                /* 日シートか */
                if (day) {

                    // 日シートの場合

                    // 見出しと行を読む
                    daySheets.add(this.readDaySheet(sheet));
                    continue;

                }

                /* 「リスト」シートか */
                if (this.isListSheet(name)) {

                    // 「リスト」シートの場合

                    // 列ごとの選択肢を読む
                    choiceLists.addAll(this.readChoiceLists(sheet));

                }

            }

        }

        result = new DiaryRecordFileDto(daySheets, choiceLists);
        return result;

    }

}
