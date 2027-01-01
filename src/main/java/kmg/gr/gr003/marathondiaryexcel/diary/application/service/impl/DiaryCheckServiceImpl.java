package kmg.gr.gr003.marathondiaryexcel.diary.application.service.impl;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import kmg.core.infrastructure.type.KmgString;
import kmg.gr.gr003.marathondiaryexcel.diary.application.logic.DiaryCheckLoadLogic;
import kmg.gr.gr003.marathondiaryexcel.diary.application.logic.DiaryCheckLogic;
import kmg.gr.gr003.marathondiaryexcel.diary.application.model.DiaryCheckIssueModel;
import kmg.gr.gr003.marathondiaryexcel.diary.application.model.DiaryCheckLoadModel;
import kmg.gr.gr003.marathondiaryexcel.diary.application.model.DiaryCheckResultModel;
import kmg.gr.gr003.marathondiaryexcel.diary.application.model.DiaryTypeErrorModel;
import kmg.gr.gr003.marathondiaryexcel.diary.application.types.DiaryCheckIssueTypes;
import kmg.gr.gr003.marathondiaryexcel.diary.presentation.dto.DiaryCheckIssueDto;
import kmg.gr.gr003.marathondiaryexcel.diary.presentation.dto.DiaryCheckIssueTypeDto;
import kmg.gr.gr003.marathondiaryexcel.diary.presentation.dto.DiaryCheckResponse;
import kmg.gr.gr003.marathondiaryexcel.diary.presentation.dto.DiaryTypeErrorDto;
import kmg.gr.gr003.marathondiaryexcel.diary.presentation.model.DiaryPropertiesModel;
import kmg.gr.gr003.marathondiaryexcel.diary.presentation.service.DiaryCheckService;

/**
 * 日記チェックサービスの実装
 * <p>
 * ログには件数と経過時間だけを出し、行の値は出さない。不備はページ単位で返す。
 * </p>
 *
 * @author KenichiroArai
 *
 * @since 0.3.0
 *
 * @version 0.3.0
 */
@Service
@SuppressWarnings("nls")
public class DiaryCheckServiceImpl implements DiaryCheckService {

    /**
     * 既定の 1 ページの件数
     *
     * @since 0.3.0
     */
    private static final int DEFAULT_PAGE_SIZE = 100;

    /**
     * 1 ページの最大件数
     *
     * @since 0.3.0
     */
    private static final int MAX_PAGE_SIZE = 500;

    /**
     * ロガー
     *
     * @since 0.3.0
     */
    private static final Logger LOGGER = LoggerFactory.getLogger(DiaryCheckServiceImpl.class);

    /**
     * ルート未設定の空の結果を返す。
     *
     * @since 0.3.0
     *
     * @return レスポンス
     */
    private static DiaryCheckResponse emptyRootError() {

        final DiaryTypeErrorDto  error  = new DiaryTypeErrorDto("", "MARATHON_DIARY_ROOT_DIR が未設定です");
        final DiaryCheckResponse result = new DiaryCheckResponse(0, 0, 0, 0, 1, DiaryCheckServiceImpl.DEFAULT_PAGE_SIZE, 1,
            false, DiaryCheckServiceImpl.issueTypes(), List.of(), List.of(error));
        return result;

    }

    /**
     * 不備の種類で絞り込む。
     *
     * @since 0.3.0
     *
     * @param issues
     *                  不備
     * @param issueType
     *                  種類。空ならすべて
     *
     * @return 絞り込んだ不備
     */
    private static List<DiaryCheckIssueModel> filterIssues(final List<DiaryCheckIssueModel> issues,
        final String issueType) {

        final List<DiaryCheckIssueModel> result = new ArrayList<>();

        /* 種類の指定が無いか */
        if (KmgString.isBlank(issueType)) {

            // 無い場合

            // すべて返す
            result.addAll(issues);
            return result;

        }

        for (final DiaryCheckIssueModel issue : issues) {

            /* 種類が同じか */
            if (KmgString.equals(issue.getIssueType(), issueType)) {

                // 同じ場合

                // 残す
                result.add(issue);

            }

        }

        return result;

    }

    /**
     * 不備の種類の一覧を返す。
     *
     * @since 0.3.0
     *
     * @return 不備の種類（NONE 以外）
     */
    private static List<DiaryCheckIssueTypeDto> issueTypes() {

        final List<DiaryCheckIssueTypeDto> result = new ArrayList<>();

        for (final DiaryCheckIssueTypes type : DiaryCheckIssueTypes.values()) {

            /* 指定無しか */
            if (type == DiaryCheckIssueTypes.NONE) {

                // 指定無しの場合

                // 画面の絞り込みには出さない
                continue;

            }

            result.add(new DiaryCheckIssueTypeDto(type.getKey(), type.getDisplayName()));

        }

        return result;

    }

    /**
     * ページ数を返す。
     *
     * @since 0.3.0
     *
     * @param matchedCount
     *                     絞り込み後の件数
     * @param pageSize
     *                     1 ページの件数
     *
     * @return ページ数
     */
    private static int pageCount(final int matchedCount, final int pageSize) {

        int result = 1;

        /* 件があるか */
        if (matchedCount > 0) {

            // ある場合

            // 切り上げる
            result = ((matchedCount - 1) / pageSize) + 1;

        }

        return result;

    }

    /**
     * ページを範囲に収める。
     *
     * @since 0.3.0
     *
     * @param page
     *                  指定のページ
     * @param pageCount
     *                  ページ数
     *
     * @return 収めたページ
     */
    private static int resolvePage(final Integer page, final int pageCount) {

        final int result;

        /* 指定が無いか、1 より小さいか */
        if ((page == null) || (page.intValue() < 1)) {

            // 無い、または小さい場合

            // 先頭にする
            result = 1;

        } else {

            // ある場合

            // ページ数に収める
            result = Math.min(page.intValue(), pageCount);

        }

        return result;

    }

    /**
     * 1 ページの件数を範囲に収める。
     *
     * @since 0.3.0
     *
     * @param pageSize
     *                 指定の件数
     *
     * @return 収めた件数
     */
    private static int resolvePageSize(final Integer pageSize) {

        final int result;

        /* 指定が無いか、1 より小さいか */
        if ((pageSize == null) || (pageSize.intValue() < 1)) {

            // 無い、または小さい場合

            // 既定にする
            result = DiaryCheckServiceImpl.DEFAULT_PAGE_SIZE;

        } else {

            // ある場合

            // 最大に収める
            result = Math.min(pageSize.intValue(), DiaryCheckServiceImpl.MAX_PAGE_SIZE);

        }

        return result;

    }

    /**
     * 今のページの不備を切り出す。
     *
     * @since 0.3.0
     *
     * @param issues
     *                 絞り込み後の不備
     * @param page
     *                 ページ
     * @param pageSize
     *                 1 ページの件数
     *
     * @return 今のページの不備
     */
    private static List<DiaryCheckIssueModel> sliceIssues(final List<DiaryCheckIssueModel> issues, final int page,
        final int pageSize) {

        final int                         from   = (page - 1) * pageSize;
        final int                         to     = Math.min(from + pageSize, issues.size());
        final List<DiaryCheckIssueModel>  result;

        /* 範囲が空か */
        if (from >= issues.size()) {

            // 空の場合

            // 空を返す
            result = List.of();
            return result;

        }

        result = issues.subList(from, to);
        return result;

    }

    /**
     * 判定結果をレスポンスへ変換する。
     *
     * @since 0.3.0
     *
     * @param fileCount
     *                    ファイル数
     * @param fromCache
     *                    キャッシュから読んだか
     * @param checked
     *                    判定結果
     * @param issueType
     *                    不備の種類
     * @param page
     *                    ページ
     * @param pageSize
     *                    1 ページの件数
     *
     * @return レスポンス
     */
    private static DiaryCheckResponse toResponse(final int fileCount, final boolean fromCache,
        final DiaryCheckResultModel checked, final String issueType, final Integer page, final Integer pageSize) {

        final List<DiaryCheckIssueModel> filtered     = DiaryCheckServiceImpl.filterIssues(checked.getIssues(), issueType);
        final int                        resolvedSize = DiaryCheckServiceImpl.resolvePageSize(pageSize);
        final int                        pageCount    = DiaryCheckServiceImpl.pageCount(filtered.size(), resolvedSize);
        final int                        resolvedPage = DiaryCheckServiceImpl.resolvePage(page, pageCount);
        final List<DiaryCheckIssueModel> pageIssues
            = DiaryCheckServiceImpl.sliceIssues(filtered, resolvedPage, resolvedSize);
        final List<DiaryCheckIssueDto>   issues       = new ArrayList<>();

        for (final DiaryCheckIssueModel issue : pageIssues) {

            issues.add(new DiaryCheckIssueDto(issue.getRelativePath(), issue.getSheetName(), issue.getRowNumber(),
                issue.getColumnKey(), issue.getColumnLabel(), issue.getIssueType(), issue.getReason(),
                issue.isInProgress()));

        }

        final List<DiaryTypeErrorDto> errors = new ArrayList<>();

        for (final DiaryTypeErrorModel error : checked.getErrors()) {

            errors.add(new DiaryTypeErrorDto(error.getPath(), error.getMessage(), error.getSheetNames()));

        }

        final DiaryCheckResponse result = new DiaryCheckResponse(fileCount, checked.getRecordCount(),
            checked.getIssues().size(), filtered.size(), resolvedPage, resolvedSize, pageCount, fromCache,
            DiaryCheckServiceImpl.issueTypes(), issues, errors);
        return result;

    }

    /**
     * 設定
     *
     * @since 0.3.0
     */
    private final DiaryPropertiesModel properties;

    /**
     * 読み込みロジック
     *
     * @since 0.3.0
     */
    private final DiaryCheckLoadLogic loadLogic;

    /**
     * 判定ロジック
     *
     * @since 0.3.0
     */
    private final DiaryCheckLogic checkLogic;

    /**
     * 最後の判定結果。ファイルがすべてキャッシュのときは判定をやり直さない
     *
     * @since 0.3.0
     */
    private DiaryCheckResultModel cachedResult;

    /**
     * コンストラクタ
     *
     * @since 0.3.0
     *
     * @param properties
     *                    設定
     * @param loadLogic
     *                    読み込みロジック
     * @param checkLogic
     *                    判定ロジック
     */
    public DiaryCheckServiceImpl(final DiaryPropertiesModel properties, final DiaryCheckLoadLogic loadLogic,
        final DiaryCheckLogic checkLogic) {

        this.properties = properties;
        this.loadLogic = loadLogic;
        this.checkLogic = checkLogic;

    }

    /**
     * 全期間の日記 Excel の不足と不整合を返す。
     *
     * @since 0.3.0
     *
     * @param refresh
     *                  キャッシュを捨てて読み直すか
     * @param issueType
     *                  不備の種類。空ならすべて
     * @param page
     *                  ページ（1 始まり）
     * @param pageSize
     *                  1 ページの件数
     *
     * @return レスポンス
     */
    @Override
    public synchronized DiaryCheckResponse check(final boolean refresh, final String issueType, final Integer page,
        final Integer pageSize) {

        final DiaryCheckResponse result;
        final Path               rootDir = this.properties.getRootDir();

        /* ルートが未設定か */
        if (rootDir == null) {

            // 未設定の場合

            // エラーだけ返す
            result = DiaryCheckServiceImpl.emptyRootError();
            return result;

        }

        /* 再取得か */
        if (refresh) {

            // 再取得の場合

            // キャッシュを捨てる
            this.loadLogic.clearCache();
            this.cachedResult = null;

        }

        DiaryCheckServiceImpl.LOGGER.info("日記チェック: 開始");
        final long startMillis = System.currentTimeMillis();

        final DiaryCheckLoadModel   load = this.loadLogic.load(rootDir);
        final DiaryCheckResultModel checked;

        /* ファイルがすべてキャッシュで、判定結果もあるか */
        if (load.isFromCache() && (this.cachedResult != null)) {

            // ある場合

            // 判定をやり直さない
            checked = this.cachedResult;

        } else {

            // 読み直した、または判定が無い場合

            // 判定して控える
            checked = this.checkLogic.check(load);
            this.cachedResult = checked;

        }

        result = DiaryCheckServiceImpl.toResponse(load.getFileCount(), load.isFromCache(), checked, issueType, page,
            pageSize);

        final long elapsedMillis = System.currentTimeMillis() - startMillis;
        DiaryCheckServiceImpl.LOGGER.info(
            "日記チェック: 完了 files={} records={} issues={} matched={} errors={} elapsedMs={}", result.getFileCount(),
            result.getRecordCount(), result.getIssueCount(), result.getMatchedCount(), result.getErrors().size(),
            elapsedMillis);
        return result;

    }

}
