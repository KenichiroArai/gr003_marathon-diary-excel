package kmg.gr.gr003.marathondiaryexcel.diary.domain.logic.impl;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.time.LocalDate;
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

import kmg.gr.gr003.marathondiaryexcel.diary.application.model.DiaryRecordLoadModel;
import kmg.gr.gr003.marathondiaryexcel.diary.domain.logic.DiaryFormatHeaderRules;
import kmg.gr.gr003.marathondiaryexcel.diary.domain.logic.DiaryRecordRowMapLogic;
import kmg.gr.gr003.marathondiaryexcel.diary.domain.logic.DiaryTypeClassifyLogic;
import kmg.gr.gr003.marathondiaryexcel.diary.domain.repository.excel.dao.DiaryExcelDao;
import kmg.gr.gr003.marathondiaryexcel.diary.domain.repository.excel.dao.DiaryRecordExcelDao;
import kmg.gr.gr003.marathondiaryexcel.diary.repository.excel.dao.DiaryExcelDaoImpl;
import kmg.gr.gr003.marathondiaryexcel.diary.repository.excel.dao.DiaryRecordExcelDaoImpl;

/**
 * {@link DiaryRecordLoadLogicImpl} のテスト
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
public class DiaryRecordLoadLogicImplTest {

    /**
     * 行の対応付けロジックを作る。
     *
     * @since 0.2.0
     *
     * @return 行の対応付けロジック
     */
    private static DiaryRecordRowMapLogic newRowMapLogic() {

        final DiaryRecordRowMapLogic result
            = new DiaryRecordRowMapLogic(new DiaryTypeClassifyLogic(), new DiaryFormatHeaderRules());
        return result;

    }

    /**
     * 日記 Excel を作る。日シート「1」に内容だけの行を 1 行置く。
     *
     * @since 0.2.0
     *
     * @param file
     *                    保存先
     * @param content
     *                    内容
     * @param listHeaders
     *                    「リスト」シートの見出し（無いときは空）
     * @param listValues
     *                    「リスト」シートの 1 列目の値
     *
     * @throws Exception
     *                   保存に失敗した場合
     */
    private static void writeDiary(final Path file, final String content, final List<String> listHeaders,
        final List<String> listValues) throws Exception {

        Files.createDirectories(file.getParent());

        try (XSSFWorkbook workbook = new XSSFWorkbook()) {

            final XSSFSheet day = workbook.createSheet("1");
            day.createRow(0).createCell(0).setCellValue("内容");
            day.createRow(1).createCell(0).setCellValue(content);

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
     * @since 0.2.0
     */
    public DiaryRecordLoadLogicImplTest() {

        // 処理なし
    }

    /**
     * extractYearMonth のテスト - 正常系と準正常系
     *
     * @since 0.2.0
     */
    @Test
    public void testExtractYearMonth_normalAndSemi() {

        /* 検証の実施 */
        Assertions.assertEquals(YearMonth.of(2026, 1),
            DiaryRecordLoadLogicImpl.extractYearMonth("マラソン日記_2026年1月.xlsx"));
        Assertions.assertNull(DiaryRecordLoadLogicImpl.extractYearMonth("マラソン日記_2026年00月.xlsx"));
        Assertions.assertNull(DiaryRecordLoadLogicImpl.extractYearMonth("マラソン日記_2026年13月.xlsx"));
        Assertions.assertNull(DiaryRecordLoadLogicImpl.extractYearMonth("マラソン日記_メモ.xlsx"));

    }

    /**
     * listYearMonths のテスト - 正常系:年月の重複を除き昇順にする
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
    public void testListYearMonths_normal(@TempDir final Path tempDir) throws Exception {

        /* 期待値の定義 */
        final List<YearMonth> expected = List.of(YearMonth.of(2025, 12), YearMonth.of(2026, 1));

        /* 準備 */
        Files.createDirectories(tempDir.resolve("2026年"));
        Files.createDirectories(tempDir.resolve("2025年"));
        Files.writeString(tempDir.resolve("2026年/マラソン日記_2026年01月.xlsx"), "x");
        Files.writeString(tempDir.resolve("2026年/マラソン日記_2026年01月.xlsm"), "x");
        Files.writeString(tempDir.resolve("2025年/マラソン日記_2025年12月.xlsx"), "x");
        Files.writeString(tempDir.resolve("マラソン日記_メモ.xlsx"), "x");

        final DiaryRecordLoadLogicImpl testTarget
            = new DiaryRecordLoadLogicImpl(new DiaryExcelDaoImpl(new DiaryTypeClassifyLogic()),
                Mockito.mock(DiaryRecordExcelDao.class), DiaryRecordLoadLogicImplTest.newRowMapLogic());

        /* テスト対象の実行 */
        final List<YearMonth> testResult = testTarget.listYearMonths(tempDir);

        /* 検証の実施 */
        Assertions.assertEquals(expected, testResult);

    }

    /**
     * load のテスト - 異常系:更新日時が取れないファイルと読めないファイルはエラーにする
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
        final DiaryRecordLoadLogicImpl testTarget
            = new DiaryRecordLoadLogicImpl(excelDao, recordDao, DiaryRecordLoadLogicImplTest.newRowMapLogic());

        /* テスト対象の実行 */
        final DiaryRecordLoadModel testResult = testTarget.load(tempDir, YearMonth.of(2026, 1), YearMonth.of(2026, 1));

        /* 検証の実施 */
        Assertions.assertEquals(2, testResult.getFileCount(), "年月の無いファイルは対象外");
        Assertions.assertEquals(2, testResult.getErrors().size());
        Assertions.assertEquals("マラソン日記_2026年01月.xlsm", testResult.getErrors().get(0).getPath());
        Assertions.assertEquals("IllegalStateException", testResult.getErrors().get(0).getMessage());
        Assertions.assertEquals("マラソン日記_2026年01月.xlsx", testResult.getErrors().get(1).getPath());
        Assertions.assertEquals(List.of(), testResult.getRecords());

    }

    /**
     * load のテスト - 異常系:ファイル一覧が取れないときはエラーだけ返す
     *
     * @since 0.2.0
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
        final DiaryRecordLoadLogicImpl testTarget = new DiaryRecordLoadLogicImpl(excelDao,
            Mockito.mock(DiaryRecordExcelDao.class), DiaryRecordLoadLogicImplTest.newRowMapLogic());

        /* テスト対象の実行 */
        final DiaryRecordLoadModel noMessage = testTarget.load(root, YearMonth.of(2026, 1), YearMonth.of(2026, 1));
        final DiaryRecordLoadModel message   = testTarget.load(root, YearMonth.of(2026, 1), YearMonth.of(2026, 1));

        /* 検証の実施 */
        Assertions.assertEquals(0, noMessage.getFileCount());
        Assertions.assertEquals("IOException", noMessage.getErrors().get(0).getMessage(), "メッセージが無いときはクラス名");
        Assertions.assertEquals(root.toString(), noMessage.getErrors().get(0).getPath());
        Assertions.assertEquals("走査失敗", message.getErrors().get(0).getMessage());

    }

    /**
     * load のテスト - 正常系:範囲のファイルを読み、キャッシュし、選択肢を新しいファイルの並びでまとめる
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
    public void testLoad_normalRangeCacheAndMerge(@TempDir final Path tempDir) throws Exception {

        /* 準備 */
        final Path december = tempDir.resolve("2025年/マラソン日記_2025年12月.xlsx");
        final Path january  = tempDir.resolve("2026年/マラソン日記_2026年01月.xlsx");
        final Path broken   = tempDir.resolve("2026年/マラソン日記_2026年01月.xlsm");
        final Path february = tempDir.resolve("2026年/マラソン日記_2026年02月.xlsx");
        DiaryRecordLoadLogicImplTest.writeDiary(december, "作業Z", List.of("カテゴリ"), List.of("カテゴリB", "カテゴリA"));
        DiaryRecordLoadLogicImplTest.writeDiary(january, "作業X", List.of("カテゴリ", "チケット状態"), List.of("カテゴリA", "カテゴリC"));
        DiaryRecordLoadLogicImplTest.writeDiary(february, "作業W", List.of(), List.of());
        Files.writeString(broken, "Excel ではない");
        Files.writeString(tempDir.resolve("2025年/マラソン日記_2025年11月.xlsx"), "範囲より前のため読まない");

        final DiaryRecordExcelDao      recordDao  = Mockito
            .spy(new DiaryRecordExcelDaoImpl(new DiaryTypeClassifyLogic()));
        final DiaryRecordLoadLogicImpl testTarget = new DiaryRecordLoadLogicImpl(
            new DiaryExcelDaoImpl(new DiaryTypeClassifyLogic()), recordDao,
            DiaryRecordLoadLogicImplTest.newRowMapLogic());
        final YearMonth                from       = YearMonth.of(2025, 12);
        final YearMonth                to         = YearMonth.of(2026, 1);

        /* テスト対象の実行 */
        final DiaryRecordLoadModel testResult = testTarget.load(tempDir, from, to);
        final DiaryRecordLoadModel cached     = testTarget.load(tempDir, from, to);
        Files.setLastModifiedTime(january, FileTime.fromMillis(Files.getLastModifiedTime(january).toMillis() + 5000L));
        testTarget.load(tempDir, from, to);

        /* 検証の実施 */
        Assertions.assertEquals(3, testResult.getFileCount(), "範囲外の 11 月と 2 月は読まない");
        Assertions.assertEquals(2, testResult.getRecords().size());
        Assertions.assertEquals(LocalDate.of(2025, 12, 1), testResult.getRecords().get(0).getDate());
        Assertions.assertEquals(LocalDate.of(2026, 1, 1), testResult.getRecords().get(1).getDate());
        Assertions.assertEquals(1, testResult.getErrors().size());
        Assertions.assertEquals("2026年/マラソン日記_2026年01月.xlsm", testResult.getErrors().get(0).getPath());
        Assertions.assertEquals(2, testResult.getChoiceLists().size());
        Assertions.assertEquals("カテゴリ", testResult.getChoiceLists().get(0).getHeader());
        Assertions.assertEquals(List.of("カテゴリA", "カテゴリC", "カテゴリB"), testResult.getChoiceLists().get(0).getValues());
        Assertions.assertEquals("チケット状態", testResult.getChoiceLists().get(1).getHeader());
        Assertions.assertEquals(List.of(), testResult.getChoiceLists().get(1).getValues());
        Assertions.assertEquals(2, cached.getRecords().size());
        Mockito.verify(recordDao, Mockito.times(1)).readRecordFile(december);
        Mockito.verify(recordDao, Mockito.times(1)).readRecordFile(broken);
        Mockito.verify(recordDao, Mockito.times(2)).readRecordFile(january);

    }

}
