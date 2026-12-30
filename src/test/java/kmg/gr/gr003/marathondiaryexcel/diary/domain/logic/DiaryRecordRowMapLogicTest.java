package kmg.gr.gr003.marathondiaryexcel.diary.domain.logic;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import kmg.gr.gr003.marathondiaryexcel.diary.application.model.DiaryRecordModel;
import kmg.gr.gr003.marathondiaryexcel.diary.application.types.DiaryRecordColumnTypes;
import kmg.gr.gr003.marathondiaryexcel.diary.domain.dto.DiaryRecordCellDto;
import kmg.gr.gr003.marathondiaryexcel.diary.domain.dto.DiaryRecordRowDto;
import kmg.gr.gr003.marathondiaryexcel.diary.domain.dto.DiaryRecordSheetDto;

/**
 * {@link DiaryRecordRowMapLogic} のテスト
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
public class DiaryRecordRowMapLogicTest {

    /**
     * 対象の年月
     *
     * @since 0.2.0
     */
    private static final YearMonth YEAR_MONTH = YearMonth.of(2026, 2);

    /**
     * デフォルトコンストラクタ
     *
     * @since 0.2.0
     */
    public DiaryRecordRowMapLogicTest() {

        // 処理なし
    }

    /**
     * 数値のセルを作る。
     *
     * @since 0.2.0
     *
     * @param value
     *              数値
     *
     * @return セル
     */
    private static DiaryRecordCellDto num(final double value) {

        final DiaryRecordCellDto result = new DiaryRecordCellDto(Double.valueOf(value), null);
        return result;

    }

    /**
     * 文字列のセルを作る。
     *
     * @since 0.2.0
     *
     * @param value
     *              文字列。空のセルは {@code null}
     *
     * @return セル
     */
    private static DiaryRecordCellDto text(final String value) {

        final DiaryRecordCellDto result = new DiaryRecordCellDto(null, value);
        return result;

    }

    /**
     * テスト対象を作る。
     *
     * @since 0.2.0
     *
     * @return テスト対象
     */
    private static DiaryRecordRowMapLogic newTarget() {

        final DiaryRecordRowMapLogic result = new DiaryRecordRowMapLogic(new DiaryTypeClassifyLogic(),
            new DiaryFormatHeaderRules());
        return result;

    }

    /**
     * resolveColumnIndexes のテスト - 正常系:旧見出しの読み替えと同じ見出しの左優先
     *
     * @since 0.2.0
     */
    @Test
    public void testResolveColumnIndexes_normal() {

        /* 準備 */
        final DiaryRecordRowMapLogic testTarget = DiaryRecordRowMapLogicTest.newTarget();

        /* テスト対象の実行 */
        final Map<DiaryRecordColumnTypes, Integer> testResult = testTarget
            .resolveColumnIndexes(List.of("番号", "初め", "", "日付", "内容", "内容"));

        /* 検証の実施 */
        Assertions.assertEquals(Integer.valueOf(0), testResult.get(DiaryRecordColumnTypes.NUMBER));
        Assertions.assertEquals(Integer.valueOf(1), testResult.get(DiaryRecordColumnTypes.START));
        Assertions.assertEquals(Integer.valueOf(4), testResult.get(DiaryRecordColumnTypes.CONTENT));
        Assertions.assertNull(testResult.get(DiaryRecordColumnTypes.DATE), "日付は見出しから読まない");
        Assertions.assertNull(testResult.get(DiaryRecordColumnTypes.END));

    }

    /**
     * resolveDate のテスト - 正常系と準正常系:シート名の日
     *
     * @since 0.2.0
     */
    @Test
    public void testResolveDate_normalAndSemi() {

        /* 準備 */
        final DiaryRecordRowMapLogic testTarget = DiaryRecordRowMapLogicTest.newTarget();
        final YearMonth              yearMonth  = DiaryRecordRowMapLogicTest.YEAR_MONTH;

        /* 検証の実施 */
        Assertions.assertEquals(LocalDate.of(2026, 2, 1), testTarget.resolveDate(yearMonth, "1"));
        Assertions.assertEquals(LocalDate.of(2026, 2, 3), testTarget.resolveDate(yearMonth, "3日"));
        Assertions.assertEquals(LocalDate.of(2026, 2, 28), testTarget.resolveDate(yearMonth, "第２８日"));
        Assertions.assertNull(testTarget.resolveDate(yearMonth, "30"), "その月に無い日");
        Assertions.assertNull(testTarget.resolveDate(yearMonth, "日"), "数字が無い");
        Assertions.assertNull(testTarget.resolveDate(yearMonth, "123"), "桁が多い");

    }

    /**
     * toRecords のテスト - 正常系:列の値を型ごとに読み、データ行だけを行にする
     *
     * @since 0.2.0
     */
    @Test
    public void testToRecords_normal() {

        /* 準備 */
        final DiaryRecordRowMapLogic testTarget = DiaryRecordRowMapLogicTest.newTarget();
        final List<String>           headers    = List.of("番号", "開始", "終了", "時間", "チケット番号", "カテゴリ", "連番", "内容",
            "チケット状態");
        final DiaryRecordRowDto      numeric    = new DiaryRecordRowDto(2,
            List.of(DiaryRecordRowMapLogicTest.num(1), DiaryRecordRowMapLogicTest.num(0.375),
                DiaryRecordRowMapLogicTest.num(0.4375), DiaryRecordRowMapLogicTest.num(0.0625),
                DiaryRecordRowMapLogicTest.num(1234), DiaryRecordRowMapLogicTest.text("カテゴリA"),
                DiaryRecordRowMapLogicTest.num(2), DiaryRecordRowMapLogicTest.text("作業X　テスト内容"),
                DiaryRecordRowMapLogicTest.text("完了")));
        final DiaryRecordRowDto      textual    = new DiaryRecordRowDto(3,
            List.of(DiaryRecordRowMapLogicTest.text("12"), DiaryRecordRowMapLogicTest.text("9:30"),
                DiaryRecordRowMapLogicTest.text("10:45:10"), DiaryRecordRowMapLogicTest.text("約1時間"),
                DiaryRecordRowMapLogicTest.text("#0001"), DiaryRecordRowMapLogicTest.text(null),
                DiaryRecordRowMapLogicTest.text("x"), DiaryRecordRowMapLogicTest.text(null)));
        final DiaryRecordRowDto      notData    = new DiaryRecordRowDto(4,
            List.of(DiaryRecordRowMapLogicTest.text(null), DiaryRecordRowMapLogicTest.text(null),
                DiaryRecordRowMapLogicTest.text(null), DiaryRecordRowMapLogicTest.num(0)));
        final DiaryRecordRowDto      onlyText   = new DiaryRecordRowDto(5,
            List.of(DiaryRecordRowMapLogicTest.text(null), DiaryRecordRowMapLogicTest.text(null),
                DiaryRecordRowMapLogicTest.text(null), DiaryRecordRowMapLogicTest.text(null),
                DiaryRecordRowMapLogicTest.text(null), DiaryRecordRowMapLogicTest.text(null),
                DiaryRecordRowMapLogicTest.text(null), DiaryRecordRowMapLogicTest.text("作業Y")));
        final DiaryRecordSheetDto    sheet      = new DiaryRecordSheetDto("2", headers,
            List.of(numeric, textual, notData, onlyText));

        /* テスト対象の実行 */
        final List<DiaryRecordModel> testResult = testTarget.toRecords("2026年/a.xlsx",
            DiaryRecordRowMapLogicTest.YEAR_MONTH, sheet);

        /* 検証の準備 */
        final DiaryRecordModel first  = testResult.get(0);
        final DiaryRecordModel second = testResult.get(1);

        /* 検証の実施 */
        Assertions.assertEquals(3, testResult.size(), "番号・開始・終了・内容が空の行は除く");
        Assertions.assertNull(testResult.get(2).getNumericValue(DiaryRecordColumnTypes.NUMBER));
        Assertions.assertNull(testResult.get(2).getNumericValue(DiaryRecordColumnTypes.START));
        Assertions.assertEquals("作業Y", testResult.get(2).getTextValue(DiaryRecordColumnTypes.CONTENT));
        Assertions.assertEquals(LocalDate.of(2026, 2, 2), first.getDate());
        Assertions.assertEquals("2026年/a.xlsx", first.getRelativePath());
        Assertions.assertEquals("2", first.getSheetName());
        Assertions.assertEquals(2, first.getRowNumber());
        Assertions.assertEquals(Long.valueOf(1L), first.getNumericValue(DiaryRecordColumnTypes.NUMBER));
        Assertions.assertEquals(Long.valueOf(540L), first.getNumericValue(DiaryRecordColumnTypes.START));
        Assertions.assertEquals(Long.valueOf(630L), first.getNumericValue(DiaryRecordColumnTypes.END));
        Assertions.assertEquals(Long.valueOf(90L), first.getDurationMinutes());
        Assertions.assertEquals("1234", first.getTextValue(DiaryRecordColumnTypes.TICKET_NUMBER));
        Assertions.assertEquals("カテゴリA", first.getTextValue(DiaryRecordColumnTypes.CATEGORY));
        Assertions.assertEquals(Long.valueOf(2L), first.getNumericValue(DiaryRecordColumnTypes.SEQUENCE));
        Assertions.assertEquals("作業X　テスト内容", first.getTextValue(DiaryRecordColumnTypes.CONTENT));
        Assertions.assertEquals("完了", first.getTextValue(DiaryRecordColumnTypes.TICKET_STATUS));
        Assertions.assertEquals(Long.valueOf(12L), second.getNumericValue(DiaryRecordColumnTypes.NUMBER));
        Assertions.assertEquals(Long.valueOf(570L), second.getNumericValue(DiaryRecordColumnTypes.START));
        Assertions.assertEquals(Long.valueOf(645L), second.getNumericValue(DiaryRecordColumnTypes.END));
        Assertions.assertNull(second.getDurationMinutes(), "時刻の形でない文字列は空");
        Assertions.assertNull(second.getTextValue(DiaryRecordColumnTypes.CATEGORY));
        Assertions.assertNull(second.getNumericValue(DiaryRecordColumnTypes.SEQUENCE), "数字でない文字列は空");
        Assertions.assertNull(second.getTextValue(DiaryRecordColumnTypes.TICKET_STATUS), "セルが足りない列は空");

    }

    /**
     * toRecords のテスト - 準正常系:日付が作れないシートは行にしない
     *
     * @since 0.2.0
     */
    @Test
    public void testToRecords_semiInvalidDay() {

        /* 準備 */
        final DiaryRecordRowMapLogic testTarget = DiaryRecordRowMapLogicTest.newTarget();
        final DiaryRecordSheetDto    sheet      = new DiaryRecordSheetDto("31", List.of("番号"),
            List.of(new DiaryRecordRowDto(2, List.of(DiaryRecordRowMapLogicTest.num(1)))));

        /* テスト対象の実行 */
        final List<DiaryRecordModel> testResult = testTarget.toRecords("a.xlsx", DiaryRecordRowMapLogicTest.YEAR_MONTH,
            sheet);

        /* 検証の実施 */
        Assertions.assertEquals(List.of(), testResult);

    }

}
