package kmg.gr.gr003.marathondiaryexcel.diary.application.service.impl;

import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;
import org.mockito.Mockito;

import kmg.gr.gr003.marathondiaryexcel.diary.application.logic.DiaryCheckLoadLogic;
import kmg.gr.gr003.marathondiaryexcel.diary.application.logic.DiaryCheckLogic;
import kmg.gr.gr003.marathondiaryexcel.diary.application.model.DiaryCheckIssueModel;
import kmg.gr.gr003.marathondiaryexcel.diary.application.model.DiaryCheckLoadModel;
import kmg.gr.gr003.marathondiaryexcel.diary.application.model.DiaryCheckResultModel;
import kmg.gr.gr003.marathondiaryexcel.diary.application.model.DiaryTypeErrorModel;
import kmg.gr.gr003.marathondiaryexcel.diary.presentation.dto.DiaryCheckResponse;
import kmg.gr.gr003.marathondiaryexcel.diary.presentation.model.DiaryPropertiesModel;

/**
 * {@link DiaryCheckServiceImpl} のテスト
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
public class DiaryCheckServiceImplTest {

    /**
     * 不備を作る。
     *
     * @since 0.3.0
     *
     * @param issueType
     *                  種類
     * @param row
     *                  行
     *
     * @return 不備
     */
    private static DiaryCheckIssueModel issue(final String issueType, final int row) {

        final DiaryCheckIssueModel result
            = new DiaryCheckIssueModel("2026年/a.xlsx", "1", row, "TicketStatus", "チケット状態", issueType, "理由", false);
        return result;

    }

    /**
     * デフォルトコンストラクタ
     *
     * @since 0.3.0
     */
    public DiaryCheckServiceImplTest() {

        // 処理なし
    }

    /**
     * check のテスト - 正常系
     *
     * @since 0.3.0
     */
    @Test
    public void testCheck_normal() {

        /* 期待値の定義 */
        final int expectedIssueCount = 1;

        /* 準備 */
        final DiaryPropertiesModel properties = Mockito.mock(DiaryPropertiesModel.class);
        final DiaryCheckLoadLogic  loadLogic  = Mockito.mock(DiaryCheckLoadLogic.class);
        final DiaryCheckLogic      checkLogic = Mockito.mock(DiaryCheckLogic.class);
        final Path                 rootDir    = Path.of("D:/path/to/diary");
        Mockito.when(properties.getRootDir()).thenReturn(rootDir);
        final DiaryCheckLoadModel load = new DiaryCheckLoadModel(List.of(), List.of(), true);
        Mockito.when(loadLogic.load(rootDir)).thenReturn(load);
        final DiaryCheckIssueModel issue = DiaryCheckServiceImplTest.issue("TicketStatusNotDone", 2);
        Mockito.when(checkLogic.check(load)).thenReturn(new DiaryCheckResultModel(2, List.of(issue),
            List.of(new DiaryTypeErrorModel("b.xlsx", "読めない"))));
        final DiaryCheckServiceImpl testTarget = new DiaryCheckServiceImpl(properties, loadLogic, checkLogic);

        /* テスト対象の実行 */
        final DiaryCheckResponse actual = testTarget.check(false, null, null, null);

        /* 検証の実施 */
        Assertions.assertEquals(0, actual.getFileCount());
        Assertions.assertEquals(2, actual.getRecordCount());
        Assertions.assertEquals(expectedIssueCount, actual.getIssueCount());
        Assertions.assertEquals(1, actual.getMatchedCount());
        Assertions.assertEquals(1, actual.getPage());
        Assertions.assertEquals(100, actual.getPageSize());
        Assertions.assertEquals(1, actual.getPageCount());
        Assertions.assertTrue(actual.isFromCache());
        Assertions.assertEquals("TicketStatusNotDone", actual.getIssues().get(0).getIssueType());
        Assertions.assertEquals(1, actual.getErrors().size());
        Assertions.assertFalse(actual.getIssueTypes().isEmpty());
        Mockito.verify(loadLogic, Mockito.never()).clearCache();

    }

    /**
     * check のテスト - 正常系:再読込
     *
     * @since 0.3.0
     */
    @Test
    public void testCheck_normalRefresh() {

        /* 準備 */
        final DiaryPropertiesModel properties = Mockito.mock(DiaryPropertiesModel.class);
        final DiaryCheckLoadLogic  loadLogic  = Mockito.mock(DiaryCheckLoadLogic.class);
        final DiaryCheckLogic      checkLogic = Mockito.mock(DiaryCheckLogic.class);
        final Path                 rootDir    = Path.of("D:/path/to/diary");
        Mockito.when(properties.getRootDir()).thenReturn(rootDir);
        final DiaryCheckLoadModel load = new DiaryCheckLoadModel(List.of(), List.of(), false);
        Mockito.when(loadLogic.load(rootDir)).thenReturn(load);
        Mockito.when(checkLogic.check(load)).thenReturn(new DiaryCheckResultModel(0, List.of(), List.of()));
        final DiaryCheckServiceImpl testTarget = new DiaryCheckServiceImpl(properties, loadLogic, checkLogic);

        /* テスト対象の実行 */
        final DiaryCheckResponse actual = testTarget.check(true, "", Integer.valueOf(1), Integer.valueOf(10));

        /* 検証の実施 */
        Assertions.assertFalse(actual.isFromCache());
        Assertions.assertEquals(0, actual.getMatchedCount());
        Assertions.assertEquals(1, actual.getPageCount());
        Mockito.verify(loadLogic).clearCache();

    }

    /**
     * check のテスト - 正常系:ファイルがキャッシュなら判定をやり直さない
     *
     * @since 0.3.0
     */
    @Test
    public void testCheck_normalReuseCachedResult() {

        /* 準備 */
        final DiaryPropertiesModel properties = Mockito.mock(DiaryPropertiesModel.class);
        final DiaryCheckLoadLogic  loadLogic  = Mockito.mock(DiaryCheckLoadLogic.class);
        final DiaryCheckLogic      checkLogic = Mockito.mock(DiaryCheckLogic.class);
        final Path                 rootDir    = Path.of("D:/path/to/diary");
        Mockito.when(properties.getRootDir()).thenReturn(rootDir);
        final DiaryCheckLoadModel first  = new DiaryCheckLoadModel(List.of(), List.of(), false);
        final DiaryCheckLoadModel cached = new DiaryCheckLoadModel(List.of(), List.of(), true);
        Mockito.when(loadLogic.load(rootDir)).thenReturn(first, cached);
        Mockito.when(checkLogic.check(first)).thenReturn(new DiaryCheckResultModel(1,
            List.of(DiaryCheckServiceImplTest.issue("StartMissing", 2)), List.of()));
        final DiaryCheckServiceImpl testTarget = new DiaryCheckServiceImpl(properties, loadLogic, checkLogic);

        /* テスト対象の実行 */
        testTarget.check(false, null, null, null);
        final DiaryCheckResponse actual = testTarget.check(false, "StartMissing", Integer.valueOf(1), null);

        /* 検証の実施 */
        Assertions.assertTrue(actual.isFromCache());
        Assertions.assertEquals(1, actual.getMatchedCount());
        Mockito.verify(checkLogic, Mockito.times(1)).check(ArgumentMatchers.any());

    }

    /**
     * check のテスト - 準正常系:絞り込みとページ
     *
     * @since 0.3.0
     */
    @Test
    public void testCheck_semiFilterAndPage() {

        /* 準備 */
        final DiaryPropertiesModel properties = Mockito.mock(DiaryPropertiesModel.class);
        final DiaryCheckLoadLogic  loadLogic  = Mockito.mock(DiaryCheckLoadLogic.class);
        final DiaryCheckLogic      checkLogic = Mockito.mock(DiaryCheckLogic.class);
        final Path                 rootDir    = Path.of("D:/path/to/diary");
        Mockito.when(properties.getRootDir()).thenReturn(rootDir);
        final DiaryCheckLoadModel load = new DiaryCheckLoadModel(List.of(), List.of(), false);
        Mockito.when(loadLogic.load(rootDir)).thenReturn(load);
        Mockito.when(checkLogic.check(load)).thenReturn(new DiaryCheckResultModel(3,
            List.of(DiaryCheckServiceImplTest.issue("StartMissing", 2),
                DiaryCheckServiceImplTest.issue("TicketStatusNotDone", 3),
                DiaryCheckServiceImplTest.issue("StartMissing", 4)),
            List.of()));
        final DiaryCheckServiceImpl testTarget = new DiaryCheckServiceImpl(properties, loadLogic, checkLogic);

        /* テスト対象の実行 */
        final DiaryCheckResponse actual
            = testTarget.check(false, "StartMissing", Integer.valueOf(9), Integer.valueOf(1));
        final DiaryCheckResponse smallPage = testTarget.check(false, "StartMissing", Integer.valueOf(0),
            Integer.valueOf(0));
        final DiaryCheckResponse capped = testTarget.check(false, "None", Integer.valueOf(1), Integer.valueOf(800));
        final DiaryCheckResponse missing = testTarget.check(false, "ContentMissing", Integer.valueOf(1),
            Integer.valueOf(10));

        /* 検証の実施 */
        Assertions.assertEquals(3, actual.getIssueCount());
        Assertions.assertEquals(2, actual.getMatchedCount());
        Assertions.assertEquals(2, actual.getPage());
        Assertions.assertEquals(1, actual.getPageSize());
        Assertions.assertEquals(2, actual.getPageCount());
        Assertions.assertEquals(4, actual.getIssues().get(0).getRowNumber());
        Assertions.assertEquals(1, smallPage.getPage());
        Assertions.assertEquals(100, smallPage.getPageSize());
        Assertions.assertEquals(0, capped.getMatchedCount());
        Assertions.assertEquals(500, capped.getPageSize());
        Assertions.assertTrue(missing.getIssues().isEmpty());
        Assertions.assertEquals(1, missing.getPageCount());

    }

    /**
     * check のテスト - 準正常系:ルート未設定
     *
     * @since 0.3.0
     */
    @Test
    public void testCheck_semiRootMissing() {

        /* 準備 */
        final DiaryPropertiesModel properties = Mockito.mock(DiaryPropertiesModel.class);
        final DiaryCheckLoadLogic  loadLogic  = Mockito.mock(DiaryCheckLoadLogic.class);
        final DiaryCheckLogic      checkLogic = Mockito.mock(DiaryCheckLogic.class);
        Mockito.when(properties.getRootDir()).thenReturn(null);
        final DiaryCheckServiceImpl testTarget = new DiaryCheckServiceImpl(properties, loadLogic, checkLogic);

        /* テスト対象の実行 */
        final DiaryCheckResponse actual = testTarget.check(false, null, null, null);

        /* 検証の実施 */
        Assertions.assertEquals(1, actual.getErrors().size());
        Assertions.assertEquals("MARATHON_DIARY_ROOT_DIR が未設定です", actual.getErrors().get(0).getMessage());
        Mockito.verify(loadLogic, Mockito.never()).load(ArgumentMatchers.any());

    }

}
