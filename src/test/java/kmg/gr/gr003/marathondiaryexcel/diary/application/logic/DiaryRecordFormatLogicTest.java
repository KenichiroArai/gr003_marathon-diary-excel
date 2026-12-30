package kmg.gr.gr003.marathondiaryexcel.diary.application.logic;

import java.time.LocalDate;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import kmg.gr.gr003.marathondiaryexcel.diary.application.model.DiaryRecordModel;
import kmg.gr.gr003.marathondiaryexcel.diary.application.types.DiaryColumnDataTypes;
import kmg.gr.gr003.marathondiaryexcel.diary.application.types.DiaryRecordColumnTypes;

/**
 * {@link DiaryRecordFormatLogic} のテスト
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
public class DiaryRecordFormatLogicTest {

    /**
     * デフォルトコンストラクタ
     *
     * @since 0.2.0
     */
    public DiaryRecordFormatLogicTest() {

        // 処理なし
    }

    /**
     * formatMinutes のテスト - 正常系:H:mm にする
     *
     * @since 0.2.0
     */
    @Test
    public void testFormatMinutes_normal() {

        /* 準備 */
        final DiaryRecordFormatLogic testTarget = new DiaryRecordFormatLogic();

        /* 検証の実施 */
        Assertions.assertEquals("", testTarget.formatMinutes(null));
        Assertions.assertEquals("0:05", testTarget.formatMinutes(Long.valueOf(5L)));
        Assertions.assertEquals("25:30", testTarget.formatMinutes(Long.valueOf(1530L)));
        Assertions.assertEquals("-1:15", testTarget.formatMinutes(Long.valueOf(-75L)));

    }

    /**
     * formatNumber のテスト - 正常系:データ型ごと
     *
     * @since 0.2.0
     */
    @Test
    public void testFormatNumber_normalEachType() {

        /* 準備 */
        final DiaryRecordFormatLogic testTarget = new DiaryRecordFormatLogic();
        final long                   epochDay   = LocalDate.of(2026, 1, 2).toEpochDay();

        /* 検証の実施 */
        Assertions.assertEquals("2026-01-02", testTarget.formatNumber(DiaryColumnDataTypes.DATE, epochDay));
        Assertions.assertEquals("9:00", testTarget.formatNumber(DiaryColumnDataTypes.TIME, 540L));
        Assertions.assertEquals("1:00", testTarget.formatNumber(DiaryColumnDataTypes.DURATION, 60L));
        Assertions.assertEquals("12", testTarget.formatNumber(DiaryColumnDataTypes.INTEGER, 12L));

    }

    /**
     * formatValue のテスト - 正常系:値がある行と空の行
     *
     * @since 0.2.0
     */
    @Test
    public void testFormatValue_normal() {

        /* 準備 */
        final DiaryRecordFormatLogic testTarget = new DiaryRecordFormatLogic();
        final DiaryRecordModel       filled     = new DiaryRecordModel(LocalDate.of(2026, 1, 2), "a.xlsx", "2", 2,
            Long.valueOf(7L), Long.valueOf(540L), null, Long.valueOf(30L), null, "カテゴリA", null, "作業X", null);

        /* 検証の実施 */
        Assertions.assertEquals("2026-01-02", testTarget.formatValue(filled, DiaryRecordColumnTypes.DATE));
        Assertions.assertEquals("7", testTarget.formatValue(filled, DiaryRecordColumnTypes.NUMBER));
        Assertions.assertEquals("9:00", testTarget.formatValue(filled, DiaryRecordColumnTypes.START));
        Assertions.assertEquals("", testTarget.formatValue(filled, DiaryRecordColumnTypes.END));
        Assertions.assertEquals("0:30", testTarget.formatValue(filled, DiaryRecordColumnTypes.DURATION));
        Assertions.assertEquals("", testTarget.formatValue(filled, DiaryRecordColumnTypes.TICKET_NUMBER));
        Assertions.assertEquals("カテゴリA", testTarget.formatValue(filled, DiaryRecordColumnTypes.CATEGORY));
        Assertions.assertEquals("", testTarget.formatValue(filled, DiaryRecordColumnTypes.SEQUENCE));
        Assertions.assertEquals("作業X", testTarget.formatValue(filled, DiaryRecordColumnTypes.CONTENT));
        Assertions.assertEquals("", testTarget.formatValue(filled, DiaryRecordColumnTypes.NONE));

    }

}
