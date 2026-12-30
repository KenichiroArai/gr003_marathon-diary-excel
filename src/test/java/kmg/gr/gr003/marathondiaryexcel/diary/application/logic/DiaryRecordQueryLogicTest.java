package kmg.gr.gr003.marathondiaryexcel.diary.application.logic;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;
import org.mockito.Mockito;

import kmg.gr.gr003.marathondiaryexcel.diary.application.model.DiaryRecordChoiceListModel;
import kmg.gr.gr003.marathondiaryexcel.diary.application.model.DiaryRecordLoadModel;
import kmg.gr.gr003.marathondiaryexcel.diary.application.model.DiaryRecordModel;
import kmg.gr.gr003.marathondiaryexcel.diary.application.model.DiaryRecordQueryModel;
import kmg.gr.gr003.marathondiaryexcel.diary.application.model.DiaryTypeErrorModel;
import kmg.gr.gr003.marathondiaryexcel.diary.application.types.DiaryRecordColumnTypes;
import kmg.gr.gr003.marathondiaryexcel.diary.presentation.dto.DiaryRecordSearchRequest;
import kmg.gr.gr003.marathondiaryexcel.diary.presentation.dto.DiaryTypeErrorDto;
import kmg.gr.gr003.marathondiaryexcel.diary.presentation.model.DiaryPropertiesModel;
import kmg.gr.gr003.marathondiaryexcel.diary.presentation.model.DiaryRecordPropertiesModel;

/**
 * {@link DiaryRecordQueryLogic} のテスト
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
public class DiaryRecordQueryLogicTest {

    /**
     * ルートディレクトリ（架空）
     *
     * @since 0.2.0
     */
    private static final String ROOT_DIR = "D:\\path\\to\\マラソン日記";

    /**
     * 空の条件
     *
     * @since 0.2.0
     */
    private static final DiaryRecordSearchRequest EMPTY_REQUEST
        = new DiaryRecordSearchRequest(null, null, null, null, null, null, null, null, null, null, null, null);

    /**
     * テスト対象を作る。
     *
     * @since 0.2.0
     *
     * @param rootDir
     *                    ルートディレクトリ
     * @param loadLogic
     *                    読み込みロジック
     * @param filterLogic
     *                    絞り込みロジック
     *
     * @return テスト対象
     */
    private static DiaryRecordQueryLogic create(final String rootDir, final DiaryRecordLoadLogic loadLogic,
        final DiaryRecordFilterLogic filterLogic) {

        final DiaryRecordQueryLogic result = new DiaryRecordQueryLogic(new DiaryPropertiesModel(rootDir, 1), loadLogic,
            filterLogic, new DiaryRecordRequestLogic(new DiaryRecordPropertiesModel(1, 12, 50, 200, 10, 6, 8, "　")));
        return result;

    }

    /**
     * デフォルトコンストラクタ
     *
     * @since 0.2.0
     */
    public DiaryRecordQueryLogicTest() {

        // 処理なし
    }

    /**
     * findListValues のテスト - 正常系
     *
     * @since 0.2.0
     */
    @Test
    public void testFindListValues_normal() {

        /* 準備 */
        final List<DiaryRecordChoiceListModel> choiceLists
            = List.of(new DiaryRecordChoiceListModel("カテゴリ", List.of("カテゴリA", "カテゴリB")),
                new DiaryRecordChoiceListModel("チケット状態", List.of("状態X")));

        /* テスト対象の実行・検証の実施 */
        Assertions.assertEquals(List.of("カテゴリA", "カテゴリB"),
            DiaryRecordQueryLogic.findListValues(choiceLists, DiaryRecordColumnTypes.CATEGORY));
        Assertions.assertEquals(List.of(),
            DiaryRecordQueryLogic.findListValues(choiceLists, DiaryRecordColumnTypes.CONTENT));

    }

    /**
     * query のテスト - 異常系:ルートディレクトリの走査に失敗
     *
     * @throws IOException
     *                     入出力に失敗した場合
     *
     * @since 0.2.0
     */
    @Test
    public void testQuery_errorListFailed() throws IOException {

        /* 準備 */
        final DiaryRecordLoadLogic loadLogic = Mockito.mock(DiaryRecordLoadLogic.class);
        Mockito.when(loadLogic.listYearMonths(ArgumentMatchers.any())).thenThrow(new IOException("走査に失敗"))
            .thenThrow(new IOException());
        final DiaryRecordQueryLogic testTarget = DiaryRecordQueryLogicTest.create(DiaryRecordQueryLogicTest.ROOT_DIR,
            loadLogic, Mockito.mock(DiaryRecordFilterLogic.class));

        /* テスト対象の実行 */
        final DiaryRecordQueryModel withMessage    = testTarget.query(DiaryRecordQueryLogicTest.EMPTY_REQUEST);
        final DiaryRecordQueryModel withoutMessage = testTarget.query(DiaryRecordQueryLogicTest.EMPTY_REQUEST);

        /* 検証の実施 */
        Assertions.assertEquals(Path.of(DiaryRecordQueryLogicTest.ROOT_DIR).toString(),
            withMessage.getErrors().get(0).getPath());
        Assertions.assertEquals("走査に失敗", withMessage.getErrors().get(0).getMessage());
        Assertions.assertEquals("IOException", withoutMessage.getErrors().get(0).getMessage());
        Assertions.assertFalse(withMessage.getRange().isPresent());

    }

    /**
     * query のテスト - 異常系:ルートディレクトリが未設定
     *
     * @since 0.2.0
     */
    @Test
    public void testQuery_errorRootDirNotSet() {

        /* 準備 */
        final DiaryRecordLoadLogic  loadLogic  = Mockito.mock(DiaryRecordLoadLogic.class);
        final DiaryRecordQueryLogic testTarget = DiaryRecordQueryLogicTest.create(null, loadLogic,
            Mockito.mock(DiaryRecordFilterLogic.class));

        /* テスト対象の実行 */
        final DiaryRecordQueryModel testResult = testTarget.query(DiaryRecordQueryLogicTest.EMPTY_REQUEST);

        /* 検証の実施 */
        Assertions.assertEquals("MARATHON_DIARY_ROOT_DIR が未設定です", testResult.getErrors().get(0).getMessage());
        Mockito.verifyNoInteractions(loadLogic);

    }

    /**
     * query のテスト - 正常系
     *
     * @throws IOException
     *                     入出力に失敗した場合
     *
     * @since 0.2.0
     */
    @Test
    public void testQuery_normal() throws IOException {

        /* 準備 */
        final DiaryRecordLoadLogic             loadLogic   = Mockito.mock(DiaryRecordLoadLogic.class);
        final DiaryRecordFilterLogic           filterLogic = Mockito.mock(DiaryRecordFilterLogic.class);
        final DiaryRecordModel                 record      = new DiaryRecordModel(LocalDate.of(2026, 1, 1), "a.xlsx",
            "1", 2, null, null, null, null, null, null, null, "作業X", null);
        final List<DiaryRecordChoiceListModel> choiceLists = List
            .of(new DiaryRecordChoiceListModel("カテゴリ", List.of("カテゴリA")));
        final List<DiaryTypeErrorModel>        errors      = List.of(new DiaryTypeErrorModel("b.xlsx", "読めない"));
        Mockito.when(loadLogic.listYearMonths(ArgumentMatchers.any()))
            .thenReturn(List.of(YearMonth.of(2025, 12), YearMonth.of(2026, 1)));
        Mockito
            .when(loadLogic.load(ArgumentMatchers.any(), ArgumentMatchers.eq(YearMonth.of(2025, 12)),
                ArgumentMatchers.eq(YearMonth.of(2026, 1))))
            .thenReturn(new DiaryRecordLoadModel(2, List.of(record, record), choiceLists, errors));
        Mockito.when(filterLogic.filter(ArgumentMatchers.anyList(), ArgumentMatchers.any()))
            .thenReturn(List.of(record));
        final DiaryRecordQueryLogic    testTarget = DiaryRecordQueryLogicTest.create(DiaryRecordQueryLogicTest.ROOT_DIR,
            loadLogic, filterLogic);
        final DiaryRecordSearchRequest request    = new DiaryRecordSearchRequest("2025-12", null, null, null, null,
            null, null, null, null, null, null, null);

        /* テスト対象の実行 */
        final DiaryRecordQueryModel testResult = testTarget.query(request);

        /* 検証の実施 */
        Assertions.assertEquals(YearMonth.of(2025, 12), testResult.getRange().getFrom());
        Assertions.assertEquals(YearMonth.of(2026, 1), testResult.getRange().getTo());
        Assertions.assertEquals(2, testResult.getYearMonths().size());
        Assertions.assertEquals(2, testResult.getFileCount());
        Assertions.assertEquals(2, testResult.getLoadedRecords().size());
        Assertions.assertEquals(List.of(record), testResult.getMatchedRecords());
        Assertions.assertEquals(choiceLists, testResult.getChoiceLists());
        Assertions.assertEquals(errors, testResult.getErrors());

    }

    /**
     * query のテスト - 準正常系:ファイルが無い
     *
     * @throws IOException
     *                     入出力に失敗した場合
     *
     * @since 0.2.0
     */
    @Test
    public void testQuery_semiNoFiles() throws IOException {

        /* 準備 */
        final DiaryRecordLoadLogic loadLogic = Mockito.mock(DiaryRecordLoadLogic.class);
        Mockito.when(loadLogic.listYearMonths(ArgumentMatchers.any())).thenReturn(List.of());
        final DiaryRecordQueryLogic testTarget = DiaryRecordQueryLogicTest.create(DiaryRecordQueryLogicTest.ROOT_DIR,
            loadLogic, Mockito.mock(DiaryRecordFilterLogic.class));

        /* テスト対象の実行 */
        final DiaryRecordQueryModel testResult = testTarget.query(DiaryRecordQueryLogicTest.EMPTY_REQUEST);

        /* 検証の実施 */
        Assertions.assertFalse(testResult.getRange().isPresent());
        Assertions.assertEquals(0, testResult.getFileCount());
        Assertions.assertEquals(List.of(), testResult.getErrors());
        Mockito.verify(loadLogic, Mockito.never()).load(ArgumentMatchers.any(), ArgumentMatchers.any(),
            ArgumentMatchers.any());

    }

    /**
     * toErrorDtos のテスト - 正常系
     *
     * @since 0.2.0
     */
    @Test
    public void testToErrorDtos_normal() {

        /* テスト対象の実行 */
        final List<DiaryTypeErrorDto> testResult
            = DiaryRecordQueryLogic.toErrorDtos(List.of(new DiaryTypeErrorModel("a.xlsx", "読めない", List.of("1"))));

        /* 検証の実施 */
        Assertions.assertEquals(1, testResult.size());
        Assertions.assertEquals("a.xlsx", testResult.get(0).getPath());
        Assertions.assertEquals("読めない", testResult.get(0).getMessage());
        Assertions.assertEquals(List.of("1"), testResult.get(0).getSheetNames());

    }

    /**
     * toYearMonthText のテスト - 正常系
     *
     * @since 0.2.0
     */
    @Test
    public void testToYearMonthText_normal() {

        /* テスト対象の実行・検証の実施 */
        Assertions.assertEquals("", DiaryRecordQueryLogic.toYearMonthText(null));
        Assertions.assertEquals("2026-01", DiaryRecordQueryLogic.toYearMonthText(YearMonth.of(2026, 1)));

    }

}
