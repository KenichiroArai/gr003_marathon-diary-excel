package kmg.gr.gr003.marathondiaryexcel.diary.domain.logic.impl;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.time.YearMonth;
import java.util.List;

import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.ArgumentMatchers;
import org.mockito.Mockito;

import kmg.gr.gr003.marathondiaryexcel.diary.application.model.DiaryCheckLoadModel;
import kmg.gr.gr003.marathondiaryexcel.diary.domain.logic.DiaryFormatHeaderRules;
import kmg.gr.gr003.marathondiaryexcel.diary.domain.logic.DiaryRecordRowMapLogic;
import kmg.gr.gr003.marathondiaryexcel.diary.domain.logic.DiaryTypeClassifyLogic;
import kmg.gr.gr003.marathondiaryexcel.diary.domain.repository.excel.dao.DiaryExcelDao;
import kmg.gr.gr003.marathondiaryexcel.diary.domain.repository.excel.dao.DiaryRecordExcelDao;
import kmg.gr.gr003.marathondiaryexcel.diary.repository.excel.dao.DiaryExcelDaoImpl;
import kmg.gr.gr003.marathondiaryexcel.diary.repository.excel.dao.DiaryRecordExcelDaoImpl;

/**
 * {@link DiaryCheckLoadLogicImpl} のテスト
 * <p>
 * Excel は一時フォルダに架空の値で作る。
 * </p>
 *
 * @author KenichiroArai
 *
 * @since 0.3.0
 *
 * @version 0.3.0
 */
@SuppressWarnings({
    "nls", "static-method"
})
public class DiaryCheckLoadLogicImplTest {

    /**
     * 行の対応付けロジックを作る。
     *
     * @since 0.3.0
     *
     * @return 行の対応付けロジック
     */
    private static DiaryRecordRowMapLogic newRowMapLogic() {

        final DiaryRecordRowMapLogic result
            = new DiaryRecordRowMapLogic(new DiaryTypeClassifyLogic(), new DiaryFormatHeaderRules());
        return result;

    }

    /**
     * 日記 Excel を作る。
     *
     * @since 0.3.0
     *
     * @param file
     *                    保存先
     * @param sheets
     *                    日シート名
     * @param listHeaders
     *                    「リスト」シートの見出し
     * @param listValues
     *                    「リスト」シートの 1 列目の値
     *
     * @throws Exception
     *                   保存に失敗した場合
     */
    private static void writeDiary(final Path file, final List<String> sheets, final List<String> listHeaders,
        final List<String> listValues) throws Exception {

        Files.createDirectories(file.getParent());

        try (XSSFWorkbook workbook = new XSSFWorkbook()) {

            for (final String sheetName : sheets) {

                final XSSFSheet day    = workbook.createSheet(sheetName);
                final XSSFRow   header = day.createRow(0);
                header.createCell(0).setCellValue("番号");
                header.createCell(1).setCellValue("開始");
                header.createCell(2).setCellValue("内容");
                final XSSFRow row = day.createRow(1);
                row.createCell(0).setCellValue(1);
                row.createCell(1).setCellValue("9:00");
                row.createCell(2).setCellValue("作業X　テスト内容");

            }

            if (!listHeaders.isEmpty()) {

                final XSSFSheet list   = workbook.createSheet("リスト");
                final XSSFRow   header = list.createRow(0);

                for (int i = 0; i < listHeaders.size(); i++) {

                    header.createCell(i).setCellValue(listHeaders.get(i));

                }

                for (int i = 0; i < listValues.size(); i++) {

                    list.createRow(i + 1).createCell(0).setCellValue(listValues.get(i));

                }

            }

            try (OutputStream out = Files.newOutputStream(file)) {

                workbook.write(out);

            }

        }

    }

    /**
     * デフォルトコンストラクタ
     *
     * @since 0.3.0
     */
    public DiaryCheckLoadLogicImplTest() {

        // 処理なし
    }

    /**
     * load のテスト - 異常系:更新日時が取れないファイルと読めないファイルはエラーにする
     *
     * @since 0.3.0
     *
     * @param tempDir
     *                一時ディレクトリ
     *
     * @throws Exception
     *                   失敗
     */
    @Test
    public void testLoad_errorFileFailed(@TempDir final Path tempDir) throws Exception {

        /* 準備 */
        final Path missing = tempDir.resolve("マラソン日記_2026年01月.xlsx");
        final Path failing = tempDir.resolve("マラソン日記_2026年01月.xlsm");
        final Path noMonth = tempDir.resolve("マラソン日記_メモ.xlsx");
        Files.writeString(failing, "x");

        final DiaryExcelDao       excelDao  = Mockito.mock(DiaryExcelDao.class);
        final DiaryRecordExcelDao recordDao = Mockito.mock(DiaryRecordExcelDao.class);
        Mockito.when(excelDao.listExcelFiles(tempDir)).thenReturn(List.of(missing, failing, noMonth));
        Mockito.when(recordDao.readRecordFile(ArgumentMatchers.any())).thenThrow(new IllegalStateException());
        final DiaryCheckLoadLogicImpl testTarget
            = new DiaryCheckLoadLogicImpl(excelDao, recordDao, DiaryCheckLoadLogicImplTest.newRowMapLogic());

        /* テスト対象の実行 */
        final DiaryCheckLoadModel testResult = testTarget.load(tempDir);

        /* 検証の実施 */
        Assertions.assertEquals(2, testResult.getFileCount(), "年月の無いファイルは対象外");
        Assertions.assertEquals(2, testResult.getErrors().size());
        Assertions.assertFalse(testResult.isFromCache());

    }

    /**
     * load のテスト - 異常系:ファイル一覧が取れないときはエラーだけ返す
     *
     * @since 0.3.0
     *
     * @throws Exception
     *                   失敗
     */
    @Test
    public void testLoad_errorListFailed() throws Exception {

        /* 準備 */
        final Path          root     = Path.of("D:/path/to/マラソン日記");
        final DiaryExcelDao excelDao = Mockito.mock(DiaryExcelDao.class);
        Mockito.when(excelDao.listExcelFiles(root)).thenThrow(new IOException()).thenThrow(new IOException("走査失敗"));
        final DiaryCheckLoadLogicImpl testTarget = new DiaryCheckLoadLogicImpl(excelDao,
            Mockito.mock(DiaryRecordExcelDao.class), DiaryCheckLoadLogicImplTest.newRowMapLogic());

        /* テスト対象の実行 */
        final DiaryCheckLoadModel noMessage = testTarget.load(root);
        final DiaryCheckLoadModel message   = testTarget.load(root);

        /* 検証の実施 */
        Assertions.assertEquals(0, noMessage.getFileCount());
        Assertions.assertEquals("IOException", noMessage.getErrors().get(0).getMessage(), "メッセージが無いときはクラス名");
        Assertions.assertEquals("走査失敗", message.getErrors().get(0).getMessage());

    }

    /**
     * load のテスト - 正常系:全期間を読み、キャッシュし、カテゴリ列と最大日を持つ
     *
     * @since 0.3.0
     *
     * @param tempDir
     *                一時ディレクトリ
     *
     * @throws Exception
     *                   失敗
     */
    @Test
    public void testLoad_normalAllFilesCache(@TempDir final Path tempDir) throws Exception {

        /* 準備 */
        final Path january  = tempDir.resolve("2026年/マラソン日記_2026年01月.xlsx");
        final Path february = tempDir.resolve("2026年/マラソン日記_2026年02月.xlsx");
        final Path broken   = tempDir.resolve("2026年/マラソン日記_2026年01月.xlsm");
        DiaryCheckLoadLogicImplTest.writeDiary(january, List.of("2", "1", "メモ", "32"), List.of("カテゴリ"),
            List.of("カテゴリA"));
        DiaryCheckLoadLogicImplTest.writeDiary(february, List.of("1"), List.of("チケット状態"), List.of("済み"));
        Files.writeString(broken, "Excel ではない");
        Files.writeString(tempDir.resolve("マラソン日記_メモ.xlsx"), "年月なし");

        final DiaryRecordExcelDao     recordDao  = Mockito.spy(new DiaryRecordExcelDaoImpl(new DiaryTypeClassifyLogic()));
        final DiaryCheckLoadLogicImpl testTarget = new DiaryCheckLoadLogicImpl(
            new DiaryExcelDaoImpl(new DiaryTypeClassifyLogic()), recordDao, DiaryCheckLoadLogicImplTest.newRowMapLogic());

        /* テスト対象の実行 */
        final DiaryCheckLoadModel first  = testTarget.load(tempDir);
        final DiaryCheckLoadModel cached = testTarget.load(tempDir);
        Files.setLastModifiedTime(january, FileTime.fromMillis(Files.getLastModifiedTime(january).toMillis() + 5000L));
        final DiaryCheckLoadModel changed = testTarget.load(tempDir);
        testTarget.clearCache();
        final DiaryCheckLoadModel afterClear = testTarget.load(tempDir);

        /* 検証の実施 */
        Assertions.assertEquals(3, first.getFileCount(), "年月の無いファイルは読まない");
        Assertions.assertFalse(first.isFromCache());
        Assertions.assertEquals(1, first.getErrors().size());
        Assertions.assertEquals(YearMonth.of(2026, 1), first.getFiles().get(1).getYearMonth());
        Assertions.assertEquals(2, first.getFiles().get(1).getMaxDay());
        Assertions.assertTrue(first.getFiles().get(1).isCategoryColumnPresent());
        Assertions.assertEquals(List.of("カテゴリA"), first.getFiles().get(1).getCategories());
        Assertions.assertFalse(first.getFiles().get(2).isCategoryColumnPresent());
        Assertions.assertTrue(cached.isFromCache());
        Assertions.assertFalse(changed.isFromCache());
        Assertions.assertFalse(afterClear.isFromCache());
        Mockito.verify(recordDao, Mockito.times(3)).readRecordFile(january);

    }

}
