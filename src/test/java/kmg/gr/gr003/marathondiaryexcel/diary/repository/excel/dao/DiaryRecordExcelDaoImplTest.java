package kmg.gr.gr003.marathondiaryexcel.diary.repository.excel.dao;

import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.apache.poi.ss.usermodel.FormulaError;
import org.apache.poi.xssf.usermodel.XSSFCell;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.openxmlformats.schemas.spreadsheetml.x2006.main.STCellType;

import kmg.gr.gr003.marathondiaryexcel.diary.domain.dto.DiaryRecordCellDto;
import kmg.gr.gr003.marathondiaryexcel.diary.domain.dto.DiaryRecordChoiceListDto;
import kmg.gr.gr003.marathondiaryexcel.diary.domain.dto.DiaryRecordFileDto;
import kmg.gr.gr003.marathondiaryexcel.diary.domain.dto.DiaryRecordRowDto;
import kmg.gr.gr003.marathondiaryexcel.diary.domain.dto.DiaryRecordSheetDto;
import kmg.gr.gr003.marathondiaryexcel.diary.domain.logic.DiaryTypeClassifyLogic;

/**
 * {@link DiaryRecordExcelDaoImpl} のテスト
 * <p>
 * Excel は一時フォルダに架空の値で作る。
 * </p>
 *
 * @author KenichiroArai
 *
 * @since 0.2.0
 *
 * @version 0.2.0
 */
@SuppressWarnings({
    "nls", "static-method"
})
public class DiaryRecordExcelDaoImplTest {

    /**
     * デフォルトコンストラクタ
     *
     * @since 0.2.0
     */
    public DiaryRecordExcelDaoImplTest() {

        // 処理なし
    }

    /**
     * 日シートを作る。
     *
     * @since 0.2.0
     *
     * @param workbook
     *                 ブック
     */
    private static void createDaySheet(final XSSFWorkbook workbook) {

        final XSSFSheet sheet  = workbook.createSheet("1");
        final XSSFRow   header = sheet.createRow(0);
        header.createCell(0).setCellValue("番号");
        header.createCell(1).setCellValue("開始");
        // 2 列目は見出しのセルを作らない
        header.createCell(3).setCellFormula("SUM(D:D)");
        header.createCell(4).setCellValue("内容");
        header.createCell(5).setCellValue(" ");

        // 数値・文字列・真偽値・数式（数値）・エラー
        final XSSFRow row1 = sheet.createRow(1);
        row1.createCell(0).setCellValue(1);
        row1.createCell(1).setCellValue("9:00");
        row1.createCell(2).setCellValue(true);
        final XSSFCell formulaNumber = row1.createCell(3);
        formulaNumber.setCellFormula("1/24");
        formulaNumber.setCellValue(1d / 24d);
        row1.createCell(4).setCellErrorValue(FormulaError.DIV0.getCode());

        // 2 行目は作らない（行が無い）

        // 空白だけの文字列と数式（文字列）
        final XSSFRow row3 = sheet.createRow(3);
        row3.createCell(0).setCellValue("  ");
        final XSSFCell formulaText = row3.createCell(4);
        formulaText.setCellFormula("\"作業X\"");
        formulaText.getCTCell().setT(STCellType.STR);
        formulaText.getCTCell().setV(" 作業X ");

        // 全て空の行
        final XSSFRow row4 = sheet.createRow(4);
        row4.createCell(0).setBlank();

    }

    /**
     * 「リスト」シートを作る。
     *
     * @since 0.2.0
     *
     * @param workbook
     *                 ブック
     */
    private static void createListSheet(final XSSFWorkbook workbook) {

        final XSSFSheet sheet  = workbook.createSheet(" リスト ");
        final XSSFRow   header = sheet.createRow(0);
        header.createCell(0).setCellValue("カテゴリ");
        header.createCell(1).setCellValue("");
        header.createCell(2).setCellValue("チケット状態");

        final XSSFRow row1 = sheet.createRow(1);
        row1.createCell(0).setCellValue("カテゴリA");
        row1.createCell(1).setCellValue("無視");
        row1.createCell(2).setCellValue(1);

        // 2 行目は作らない（行が無い）

        final XSSFRow row3 = sheet.createRow(3);
        row3.createCell(0).setCellValue("カテゴリA");
        row3.createCell(2).setCellValue(2.5);

        final XSSFRow row4 = sheet.createRow(4);
        row4.createCell(0).setCellValue("カテゴリB");

    }

    /**
     * ブックを保存する。
     *
     * @since 0.2.0
     *
     * @param workbook
     *                 ブック
     * @param file
     *                 保存先
     *
     * @throws Exception
     *                   保存に失敗した場合
     */
    private static void save(final XSSFWorkbook workbook, final Path file) throws Exception {

        try (OutputStream out = Files.newOutputStream(file)) {

            workbook.write(out);

        }

    }

    /**
     * readRecordFile のテスト - 正常系:日シートと「リスト」シートを読み、月シートは読まない
     *
     * @since 0.2.0
     *
     * @param tempDir
     *                一時ディレクトリ
     *
     * @throws Exception
     *                   失敗
     */
    @Test
    public void testReadRecordFile_normal(@TempDir final Path tempDir) throws Exception {

        /* 準備 */
        final Path file = tempDir.resolve("マラソン日記_2026年01月.xlsx");

        try (XSSFWorkbook workbook = new XSSFWorkbook()) {

            workbook.createSheet("1月");
            DiaryRecordExcelDaoImplTest.createDaySheet(workbook);
            DiaryRecordExcelDaoImplTest.createListSheet(workbook);
            DiaryRecordExcelDaoImplTest.save(workbook, file);

        }

        final DiaryRecordExcelDaoImpl testTarget = new DiaryRecordExcelDaoImpl(new DiaryTypeClassifyLogic());

        /* テスト対象の実行 */
        final DiaryRecordFileDto testResult = testTarget.readRecordFile(file);

        /* 検証の準備 */
        final DiaryRecordSheetDto      daySheet = testResult.getDaySheets().get(0);
        final List<DiaryRecordRowDto>  rows     = daySheet.getRows();
        final List<DiaryRecordCellDto> row1     = rows.get(0).getCells();
        final List<DiaryRecordCellDto> row3     = rows.get(1).getCells();
        final DiaryRecordChoiceListDto category = testResult.getChoiceLists().get(0);
        final DiaryRecordChoiceListDto status   = testResult.getChoiceLists().get(1);

        /* 検証の実施 */
        Assertions.assertEquals(1, testResult.getDaySheets().size(), "日シートだけ読む");
        Assertions.assertEquals("1", daySheet.getSheetName());
        Assertions.assertEquals(List.of("番号", "開始", "", "", "内容"), daySheet.getHeaders(), "数式と空の見出しは空文字、末尾の空白は除く");
        Assertions.assertEquals(2, rows.size(), "空の行と無い行は除く");
        Assertions.assertEquals(2, rows.get(0).getRowNumber());
        Assertions.assertEquals(Double.valueOf(1d), row1.get(0).getNumericValue());
        Assertions.assertEquals("9:00", row1.get(1).getTextValue());
        Assertions.assertEquals("true", row1.get(2).getTextValue());
        Assertions.assertEquals(1d / 24d, row1.get(3).getNumericValue().doubleValue(), 1e-9);
        Assertions.assertTrue(row1.get(4).isBlank(), "エラーのセルは空");
        Assertions.assertEquals(4, rows.get(1).getRowNumber());
        Assertions.assertTrue(row3.get(0).isBlank(), "空白だけの文字列は空");
        Assertions.assertTrue(row3.get(1).isBlank(), "無いセルは空");
        Assertions.assertEquals("作業X", row3.get(4).getTextValue(), "数式の文字列の結果は前後の空白を除く");
        Assertions.assertEquals(2, testResult.getChoiceLists().size(), "見出しの無い列は読まない");
        Assertions.assertEquals("カテゴリ", category.getHeader());
        Assertions.assertEquals(List.of("カテゴリA", "カテゴリB"), category.getValues(), "重複を除き出現順");
        Assertions.assertEquals("チケット状態", status.getHeader());
        Assertions.assertEquals(List.of("1", "2.5"), status.toModel().getValues(), "数値は整数なら小数点を付けない");

    }

    /**
     * readRecordFile のテスト - 準正常系:見出しの行が無い日シートは列なし
     *
     * @since 0.2.0
     *
     * @param tempDir
     *                一時ディレクトリ
     *
     * @throws Exception
     *                   失敗
     */
    @Test
    public void testReadRecordFile_semiNoHeaderRow(@TempDir final Path tempDir) throws Exception {

        /* 準備 */
        final Path file = tempDir.resolve("マラソン日記_2026年02月.xlsx");

        try (XSSFWorkbook workbook = new XSSFWorkbook()) {

            final XSSFSheet sheet = workbook.createSheet("2日");
            sheet.createRow(1).createCell(0).setCellValue("値");
            DiaryRecordExcelDaoImplTest.save(workbook, file);

        }

        final DiaryRecordExcelDaoImpl testTarget = new DiaryRecordExcelDaoImpl(new DiaryTypeClassifyLogic());

        /* テスト対象の実行 */
        final DiaryRecordFileDto testResult = testTarget.readRecordFile(file);

        /* 検証の実施 */
        Assertions.assertEquals(List.of(), testResult.getDaySheets().get(0).getHeaders());
        Assertions.assertEquals(List.of(), testResult.getDaySheets().get(0).getRows(), "列が無いので行は空");
        Assertions.assertEquals(List.of(), testResult.getChoiceLists());

    }

}
