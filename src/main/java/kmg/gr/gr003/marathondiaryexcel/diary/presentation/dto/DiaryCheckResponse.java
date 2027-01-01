package kmg.gr.gr003.marathondiaryexcel.diary.presentation.dto;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 日記チェックのレスポンス
 *
 * @author KenichiroArai
 *
 * @since 0.3.0
 *
 * @version 0.3.0
 */
public class DiaryCheckResponse {

    /**
     * 読み込んだファイル数
     *
     * @since 0.3.0
     */
    private final int fileCount;

    /**
     * 認識したデータ行の数
     *
     * @since 0.3.0
     */
    private final int recordCount;

    /**
     * 不備の件数（絞り込み前）
     *
     * @since 0.3.0
     */
    private final int issueCount;

    /**
     * 絞り込み後の不備の件数
     *
     * @since 0.3.0
     */
    private final int matchedCount;

    /**
     * 今のページ（1 始まり）
     *
     * @since 0.3.0
     */
    private final int page;

    /**
     * 1 ページの件数
     *
     * @since 0.3.0
     */
    private final int pageSize;

    /**
     * ページ数
     *
     * @since 0.3.0
     */
    private final int pageCount;

    /**
     * すべての対象ファイルをキャッシュから読んだか
     *
     * @since 0.3.0
     */
    private final boolean fromCache;

    /**
     * 不備の種類
     *
     * @since 0.3.0
     */
    private final List<DiaryCheckIssueTypeDto> issueTypes;

    /**
     * 年ごとの不備の件数
     *
     * @since 0.3.0
     */
    private final List<DiaryCheckYearCountDto> years;

    /**
     * 年月ごとの不備の件数
     *
     * @since 0.3.0
     */
    private final List<DiaryCheckYearMonthCountDto> yearMonths;

    /**
     * 種類ごとの不備の件数
     *
     * @since 0.3.0
     */
    private final List<DiaryCheckIssueTypeCountDto> issueTypeCounts;

    /**
     * 不備
     *
     * @since 0.3.0
     */
    private final List<DiaryCheckIssueDto> issues;

    /**
     * エラー
     *
     * @since 0.3.0
     */
    private final List<DiaryTypeErrorDto> errors;

    /**
     * コンストラクタ
     *
     * @since 0.3.0
     *
     * @param fileCount
     *                    読み込んだファイル数
     * @param recordCount
     *                    認識したデータ行の数
     * @param issueCount
     *                    不備の件数（絞り込み前）
     * @param matchedCount
     *                    絞り込み後の不備の件数
     * @param page
     *                    今のページ（1 始まり）
     * @param pageSize
     *                    1 ページの件数
     * @param pageCount
     *                    ページ数
     * @param fromCache
     *                    すべての対象ファイルをキャッシュから読んだか
     * @param issueTypes
     *                    不備の種類
     * @param years
     *                    年ごとの不備の件数
     * @param yearMonths
     *                    年月ごとの不備の件数
     * @param issueTypeCounts
     *                    種類ごとの不備の件数
     * @param issues
     *                    今のページの不備
     * @param errors
     *                    エラー
     */
    public DiaryCheckResponse(final int fileCount, final int recordCount, final int issueCount, final int matchedCount,
        final int page, final int pageSize, final int pageCount, final boolean fromCache,
        final List<DiaryCheckIssueTypeDto> issueTypes, final List<DiaryCheckYearCountDto> years,
        final List<DiaryCheckYearMonthCountDto> yearMonths, final List<DiaryCheckIssueTypeCountDto> issueTypeCounts,
        final List<DiaryCheckIssueDto> issues, final List<DiaryTypeErrorDto> errors) {

        this.fileCount = fileCount;
        this.recordCount = recordCount;
        this.issueCount = issueCount;
        this.matchedCount = matchedCount;
        this.page = page;
        this.pageSize = pageSize;
        this.pageCount = pageCount;
        this.fromCache = fromCache;
        this.issueTypes = new ArrayList<>(issueTypes);
        this.years = new ArrayList<>(years);
        this.yearMonths = new ArrayList<>(yearMonths);
        this.issueTypeCounts = new ArrayList<>(issueTypeCounts);
        this.issues = new ArrayList<>(issues);
        this.errors = new ArrayList<>(errors);

    }

    /**
     * エラーを返す。
     *
     * @since 0.3.0
     *
     * @return エラー
     */
    public List<DiaryTypeErrorDto> getErrors() {

        final List<DiaryTypeErrorDto> result = Collections.unmodifiableList(this.errors);
        return result;

    }

    /**
     * 読み込んだファイル数を返す。
     *
     * @since 0.3.0
     *
     * @return ファイル数
     */
    public int getFileCount() {

        final int result = this.fileCount;
        return result;

    }

    /**
     * 不備の件数を返す。
     *
     * @since 0.3.0
     *
     * @return 不備の件数（絞り込み前）
     */
    public int getIssueCount() {

        final int result = this.issueCount;
        return result;

    }

    /**
     * 絞り込み後の不備の件数を返す。
     *
     * @since 0.3.0
     *
     * @return 絞り込み後の不備の件数
     */
    public int getMatchedCount() {

        final int result = this.matchedCount;
        return result;

    }

    /**
     * 今のページを返す。
     *
     * @since 0.3.0
     *
     * @return ページ（1 始まり）
     */
    public int getPage() {

        final int result = this.page;
        return result;

    }

    /**
     * ページ数を返す。
     *
     * @since 0.3.0
     *
     * @return ページ数
     */
    public int getPageCount() {

        final int result = this.pageCount;
        return result;

    }

    /**
     * 1 ページの件数を返す。
     *
     * @since 0.3.0
     *
     * @return 1 ページの件数
     */
    public int getPageSize() {

        final int result = this.pageSize;
        return result;

    }

    /**
     * 不備を返す。
     *
     * @since 0.3.0
     *
     * @return 不備
     */
    public List<DiaryCheckIssueDto> getIssues() {

        final List<DiaryCheckIssueDto> result = Collections.unmodifiableList(this.issues);
        return result;

    }

    /**
     * 不備の種類を返す。
     *
     * @since 0.3.0
     *
     * @return 不備の種類
     */
    public List<DiaryCheckIssueTypeDto> getIssueTypes() {

        final List<DiaryCheckIssueTypeDto> result = Collections.unmodifiableList(this.issueTypes);
        return result;

    }

    /**
     * 種類ごとの不備の件数を返す。
     *
     * @since 0.3.0
     *
     * @return 種類ごとの件数
     */
    public List<DiaryCheckIssueTypeCountDto> getIssueTypeCounts() {

        final List<DiaryCheckIssueTypeCountDto> result = Collections.unmodifiableList(this.issueTypeCounts);
        return result;

    }

    /**
     * 年ごとの不備の件数を返す。
     *
     * @since 0.3.0
     *
     * @return 年ごとの件数
     */
    public List<DiaryCheckYearCountDto> getYears() {

        final List<DiaryCheckYearCountDto> result = Collections.unmodifiableList(this.years);
        return result;

    }

    /**
     * 年月ごとの不備の件数を返す。
     *
     * @since 0.3.0
     *
     * @return 年月ごとの件数
     */
    public List<DiaryCheckYearMonthCountDto> getYearMonths() {

        final List<DiaryCheckYearMonthCountDto> result = Collections.unmodifiableList(this.yearMonths);
        return result;

    }

    /**
     * 認識したデータ行の数を返す。
     *
     * @since 0.3.0
     *
     * @return データ行の数
     */
    public int getRecordCount() {

        final int result = this.recordCount;
        return result;

    }

    /**
     * すべての対象ファイルをキャッシュから読んだかを返す。
     *
     * @since 0.3.0
     *
     * @return すべてキャッシュから読んだなら true
     */
    public boolean isFromCache() {

        final boolean result = this.fromCache;
        return result;

    }

}
