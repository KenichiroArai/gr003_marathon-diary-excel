package kmg.gr.gr003.marathondiaryexcel.diary.application.service.impl;

import java.nio.file.Path;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import kmg.core.infrastructure.type.KmgString;
import kmg.gr.gr003.marathondiaryexcel.diary.application.logic.DiaryCheckLoadLogic;
import kmg.gr.gr003.marathondiaryexcel.diary.application.logic.DiaryCheckLogic;
import kmg.gr.gr003.marathondiaryexcel.diary.application.model.DiaryCheckFileModel;
import kmg.gr.gr003.marathondiaryexcel.diary.application.model.DiaryCheckFileSummaryModel;
import kmg.gr.gr003.marathondiaryexcel.diary.application.model.DiaryCheckIssueModel;
import kmg.gr.gr003.marathondiaryexcel.diary.application.model.DiaryCheckLoadModel;
import kmg.gr.gr003.marathondiaryexcel.diary.application.model.DiaryCheckResultModel;
import kmg.gr.gr003.marathondiaryexcel.diary.application.model.DiaryTypeErrorModel;
import kmg.gr.gr003.marathondiaryexcel.diary.application.types.DiaryCheckIssueTypes;
import kmg.gr.gr003.marathondiaryexcel.diary.presentation.dto.DiaryCheckIssueDto;
import kmg.gr.gr003.marathondiaryexcel.diary.presentation.dto.DiaryCheckIssueTypeCountDto;
import kmg.gr.gr003.marathondiaryexcel.diary.presentation.dto.DiaryCheckIssueTypeDto;
import kmg.gr.gr003.marathondiaryexcel.diary.presentation.dto.DiaryCheckResponse;
import kmg.gr.gr003.marathondiaryexcel.diary.presentation.dto.DiaryCheckYearCountDto;
import kmg.gr.gr003.marathondiaryexcel.diary.presentation.dto.DiaryCheckYearMonthCountDto;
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
     * ファイル名の年月
     *
     * @since 0.3.0
     */
    private static final Pattern YEAR_MONTH_IN_FILE_NAME = Pattern.compile("(\\d{4})年(\\d{1,2})月");

    /**
     * クエリの年月
     *
     * @since 0.3.0
     */
    private static final Pattern YEAR_MONTH_QUERY = Pattern.compile("^(\\d{4})-(\\d{2})$");

    /**
     * 年ごとの件数を返す。
     *
     * @since 0.3.0
     *
     * @param issues
     *               不備
     *
     * @return 年ごとの件数
     */
    private static List<DiaryCheckYearCountDto> countYears(final List<DiaryCheckIssueModel> issues) {

        final Map<Integer, Integer>        counts = new TreeMap<>();
        final List<DiaryCheckYearCountDto> result = new ArrayList<>();

        for (final DiaryCheckIssueModel issue : issues) {

            final int year = DiaryCheckServiceImpl.yearOf(issue.getYearMonth());

            /* 年が取れたか */
            if (year > 0) {

                // 取れた場合

                // 件数を足す
                DiaryCheckServiceImpl.addCount(counts, Integer.valueOf(year));

            }

        }

        for (final Map.Entry<Integer, Integer> entry : counts.entrySet()) {

            result.add(new DiaryCheckYearCountDto(entry.getKey().intValue(), entry.getValue().intValue()));

        }

        return result;

    }

    /**
     * 年月ごとの件数を返す。年があるときはその年の月だけにする。
     *
     * @since 0.3.0
     *
     * @param issues
     *                  不備
     * @param scopeYear
     *                  対象の年。無いときはすべて
     *
     * @return 年月ごとの件数
     */
    private static List<DiaryCheckYearMonthCountDto> countYearMonths(final List<DiaryCheckIssueModel> issues,
        final Integer scopeYear) {

        final Map<String, Integer>              counts = new TreeMap<>();
        final List<DiaryCheckYearMonthCountDto> result = new ArrayList<>();

        for (final DiaryCheckIssueModel issue : issues) {

            final String yearMonth = issue.getYearMonth();
            final int    year      = DiaryCheckServiceImpl.yearOf(yearMonth);

            /* 年月が取れない、または対象の年と違うか */
            if ((year <= 0) || !DiaryCheckServiceImpl.matchesYear(year, scopeYear)) {

                // 対象外の場合

                // 数えない
                continue;

            }

            DiaryCheckServiceImpl.addCount(counts, yearMonth);

        }

        for (final Map.Entry<String, Integer> entry : counts.entrySet()) {

            result.add(new DiaryCheckYearMonthCountDto(entry.getKey(), DiaryCheckServiceImpl.yearOf(entry.getKey()),
                entry.getValue().intValue()));

        }

        return result;

    }

    /**
     * 種類ごとの件数を返す。
     *
     * @since 0.3.0
     *
     * @param issues
     *               年・年月で絞った不備
     *
     * @return 種類ごとの件数
     */
    private static List<DiaryCheckIssueTypeCountDto> countIssueTypes(final List<DiaryCheckIssueModel> issues) {

        final List<DiaryCheckIssueTypeCountDto> result = new ArrayList<>();

        for (final DiaryCheckIssueTypes type : DiaryCheckIssueTypes.values()) {

            /* 指定無しか */
            if (type == DiaryCheckIssueTypes.NONE) {

                // 指定無しの場合

                // 集計には出さない
                continue;

            }

            final int count = DiaryCheckServiceImpl.countOfType(issues, type.getKey());

            /* 件があるか */
            if (count > 0) {

                // ある場合

                // 件数を載せる
                result.add(new DiaryCheckIssueTypeCountDto(type.getKey(), type.getDisplayName(), count));

            }

        }

        return result;

    }

    /**
     * 種類の件数を数える。
     *
     * @since 0.3.0
     *
     * @param issues
     *                  不備
     * @param issueType
     *                  種類
     *
     * @return 件数
     */
    private static int countOfType(final List<DiaryCheckIssueModel> issues, final String issueType) {

        int result = 0;

        for (final DiaryCheckIssueModel issue : issues) {

            /* 種類が同じか */
            if (KmgString.equals(issue.getIssueType(), issueType)) {

                // 同じ場合

                // 1 件足す
                result++;

            }

        }

        return result;

    }

    /**
     * 件数を 1 足す。
     *
     * @since 0.3.0
     *
     * @param counts
     *               件数
     * @param key
     *               キー
     * @param <K>
     *               キーの型
     */
    private static <K> void addCount(final Map<K, Integer> counts, final K key) {

        final Integer current = counts.get(key);

        /* まだ無いか */
        if (current == null) {

            // 無い場合

            // 1 件にする
            counts.put(key, Integer.valueOf(1));

        } else {

            // ある場合

            // 1 足す
            counts.put(key, Integer.valueOf(current.intValue() + 1));

        }

    }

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
            false, List.of(), List.of(), List.of(), List.of(), List.of(), List.of(error));
        return result;

    }

    /**
     * 年・年月で不備を絞る。
     *
     * @since 0.3.0
     *
     * @param issues
     *                  不備
     * @param year
     *                  西暦
     * @param yearMonth
     *                  年月
     *
     * @return 絞り込んだ不備
     */
    private static List<DiaryCheckIssueModel> filterByPeriod(final List<DiaryCheckIssueModel> issues, final Integer year,
        final String yearMonth) {

        final List<DiaryCheckIssueModel> result = new ArrayList<>();

        for (final DiaryCheckIssueModel issue : issues) {

            /* 対象の期間か */
            if (DiaryCheckServiceImpl.matchesPeriod(issue.getYearMonth(), year, yearMonth)) {

                // 対象の場合

                // 残す
                result.add(issue);

            }

        }

        return result;

    }

    /**
     * 年・年月でエラーを絞る。
     *
     * @since 0.3.0
     *
     * @param errors
     *                  エラー
     * @param year
     *                  西暦
     * @param yearMonth
     *                  年月
     *
     * @return 絞り込んだエラー
     */
    private static List<DiaryTypeErrorModel> filterErrors(final List<DiaryTypeErrorModel> errors, final Integer year,
        final String yearMonth) {

        final List<DiaryTypeErrorModel> result = new ArrayList<>();

        for (final DiaryTypeErrorModel error : errors) {

            /* 対象の期間か */
            if (DiaryCheckServiceImpl.matchesErrorPeriod(error.getPath(), year, yearMonth)) {

                // 対象の場合

                // 残す
                result.add(error);

            }

        }

        return result;

    }

    /**
     * 一覧の検索語で不備を絞る。
     *
     * @since 0.3.0
     *
     * @param issues
     *                  不備
     * @param keyword
     *                  検索語。空ならすべて
     *
     * @return 絞り込んだ不備
     */
    private static List<DiaryCheckIssueModel> filterByKeyword(final List<DiaryCheckIssueModel> issues,
        final String keyword) {

        final List<DiaryCheckIssueModel> result = new ArrayList<>();

        /* 検索語が無いか */
        if (KmgString.isBlank(keyword)) {

            // 無い場合

            // すべて返す
            result.addAll(issues);
            return result;

        }

        for (final DiaryCheckIssueModel issue : issues) {

            /* 検索語に当たるか */
            if (DiaryCheckServiceImpl.matchesKeyword(issue, keyword)) {

                // 当たる場合

                // 残す
                result.add(issue);

            }

        }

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
     * 今の年・年月にある不備の種類を返す。
     *
     * @since 0.3.0
     *
     * @param typeCounts
     *                      種類ごとの件数
     *
     * @return 不備の種類
     */
    private static List<DiaryCheckIssueTypeDto> issueTypes(final List<DiaryCheckIssueTypeCountDto> typeCounts) {

        final List<DiaryCheckIssueTypeDto> result = new ArrayList<>();

        for (final DiaryCheckIssueTypeCountDto typeCount : typeCounts) {

            result.add(new DiaryCheckIssueTypeDto(typeCount.getKey(), typeCount.getDisplayName()));

        }

        return result;

    }

    /**
     * 不備が検索語に当たるか。
     *
     * @since 0.3.0
     *
     * @param issue
     *                  不備
     * @param keyword
     *                  検索語
     *
     * @return 当たるなら true
     */
    private static boolean matchesKeyword(final DiaryCheckIssueModel issue, final String keyword) {

        final boolean result = DiaryCheckServiceImpl.containsText(issue.getRelativePath(), keyword)
            || DiaryCheckServiceImpl.containsText(issue.getYearMonth(), keyword)
            || DiaryCheckServiceImpl.containsText(issue.getSheetName(), keyword)
            || DiaryCheckServiceImpl.containsText(issue.getColumnLabel(), keyword)
            || DiaryCheckServiceImpl.containsText(issue.getReason(), keyword)
            || DiaryCheckServiceImpl.containsText(issue.getIssueType(), keyword)
            || DiaryCheckServiceImpl.containsText(DiaryCheckServiceImpl.displayNameOf(issue.getIssueType()), keyword);
        return result;

    }

    /**
     * 文字列に検索語が含まれるか。
     *
     * @since 0.3.0
     *
     * @param text
     *                   対象
     * @param keyword
     *                   検索語
     *
     * @return 含まれるなら true
     */
    private static boolean containsText(final String text, final String keyword) {

        final boolean result;

        /* 文字が無いか */
        if (text == null) {

            // 無い場合

            // 当たらない
            result = false;
            return result;

        }

        result = text.contains(keyword);
        return result;

    }

    /**
     * 不備の種類の表示名を返す。
     *
     * @since 0.3.0
     *
     * @param issueType
     *                  種類のキー
     *
     * @return 表示名。無いときは空文字
     */
    private static String displayNameOf(final String issueType) {

        String result = "";

        for (final DiaryCheckIssueTypes type : DiaryCheckIssueTypes.values()) {

            /* キーが同じか */
            if (KmgString.equals(type.getKey(), issueType)) {

                // 同じ場合

                // 表示名を返す
                result = type.getDisplayName();
                return result;

            }

        }

        return result;

    }

    /**
     * エラーのパスが対象の期間か。
     *
     * @since 0.3.0
     *
     * @param path
     *                  パス
     * @param year
     *                  西暦
     * @param yearMonth
     *                  年月
     *
     * @return 対象なら true
     */
    private static boolean matchesErrorPeriod(final String path, final Integer year, final String yearMonth) {

        final boolean result;
        final String  errorYearMonth = DiaryCheckServiceImpl.yearMonthOfPath(path);

        /* 年も年月も指定が無いか */
        if ((year == null) && KmgString.isBlank(yearMonth)) {

            // 指定が無い場合

            // すべて残す
            result = true;
            return result;

        }

        /* 年月が取れないか */
        if (KmgString.isBlank(errorYearMonth)) {

            // 取れない場合

            // 選んだ範囲には含めない
            result = false;
            return result;

        }

        result = DiaryCheckServiceImpl.matchesPeriod(errorYearMonth, year, yearMonth);
        return result;

    }

    /**
     * 年月が対象の期間か。年月の指定があるときは年月を優先する。
     *
     * @since 0.3.0
     *
     * @param issueYearMonth
     *                       不備の年月
     * @param year
     *                       西暦
     * @param yearMonth
     *                       年月
     *
     * @return 対象なら true
     */
    private static boolean matchesPeriod(final String issueYearMonth, final Integer year, final String yearMonth) {

        final boolean result;

        /* 年月の指定があるか */
        if (!KmgString.isBlank(yearMonth)) {

            // ある場合

            // 年月が同じかを見る
            result = KmgString.equals(issueYearMonth, yearMonth);
            return result;

        }

        result = DiaryCheckServiceImpl.matchesYear(DiaryCheckServiceImpl.yearOf(issueYearMonth), year);
        return result;

    }

    /**
     * 年が対象か。年が無いときはすべて対象とする。
     *
     * @since 0.3.0
     *
     * @param issueYear
     *                  不備の年
     * @param year
     *                  指定の年
     *
     * @return 対象なら true
     */
    private static boolean matchesYear(final int issueYear, final Integer year) {

        final boolean result;

        /* 年の指定が無いか */
        if (year == null) {

            // 無い場合

            // すべて対象
            result = true;
            return result;

        }

        result = issueYear == year.intValue();
        return result;

    }

    /**
     * クエリの年月を整える。形式が違うときは空にする。
     *
     * @since 0.3.0
     *
     * @param yearMonth
     *                  年月
     *
     * @return 年月（{@code yyyy-MM}）。使えないときは空文字
     */
    private static String normalizeYearMonth(final String yearMonth) {

        String result = "";

        /* 年月が空か */
        if (KmgString.isBlank(yearMonth)) {

            // 空の場合

            // 空文字を返す
            return result;

        }

        final Matcher matcher = DiaryCheckServiceImpl.YEAR_MONTH_QUERY.matcher(yearMonth);

        /* 形式が合うか */
        if (!matcher.matches()) {

            // 合わない場合

            // 空文字を返す
            return result;

        }

        final int month = Integer.parseInt(matcher.group(2));

        /* 月として正しいか */
        if ((month >= 1) && (month <= 12)) {

            // 正しい場合

            // 指定の年月を使う
            result = yearMonth;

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
     * 年月グラフの対象年を返す。年月があるときはその年を使う。
     *
     * @since 0.3.0
     *
     * @param year
     *                  西暦
     * @param yearMonth
     *                  年月
     *
     * @return 対象年。無いときは null
     */
    private static Integer resolveScopeYear(final Integer year, final String yearMonth) {

        final Integer result;

        /* 年月の指定があるか */
        if (!KmgString.isBlank(yearMonth)) {

            // ある場合

            // 年月の年を使う
            result = Integer.valueOf(DiaryCheckServiceImpl.yearOf(yearMonth));
            return result;

        }

        result = year;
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

        final int                        from = (page - 1) * pageSize;
        final int                        to   = Math.min(from + pageSize, issues.size());
        final List<DiaryCheckIssueModel> result;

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
     * @param load
     *                    読み込み結果
     * @param checked
     *                    判定結果
     * @param year
     *                    西暦
     * @param yearMonth
     *                    年月
     * @param issueType
     *                    不備の種類
     * @param keyword
     *                    一覧の検索語
     * @param page
     *                    ページ
     * @param pageSize
     *                    1 ページの件数
     *
     * @return レスポンス
     */
    private static DiaryCheckResponse toResponse(final DiaryCheckLoadModel load, final DiaryCheckResultModel checked,
        final Integer year, final String yearMonth, final String issueType, final String keyword, final Integer page,
        final Integer pageSize) {

        final List<DiaryCheckIssueModel> periodIssues
            = DiaryCheckServiceImpl.filterByPeriod(checked.getIssues(), year, yearMonth);
        final List<DiaryCheckIssueModel> typed        = DiaryCheckServiceImpl.filterIssues(periodIssues, issueType);
        final List<DiaryCheckIssueModel> filtered     = DiaryCheckServiceImpl.filterByKeyword(typed, keyword);
        final int                        resolvedSize = DiaryCheckServiceImpl.resolvePageSize(pageSize);
        final int                        pageCount    = DiaryCheckServiceImpl.pageCount(filtered.size(), resolvedSize);
        final int                        resolvedPage = DiaryCheckServiceImpl.resolvePage(page, pageCount);
        final List<DiaryCheckIssueModel> pageIssues
            = DiaryCheckServiceImpl.sliceIssues(filtered, resolvedPage, resolvedSize);
        final List<DiaryCheckIssueDto>   issues       = new ArrayList<>();

        for (final DiaryCheckIssueModel issue : pageIssues) {

            issues.add(new DiaryCheckIssueDto(issue.getRelativePath(), issue.getYearMonth(), issue.getSheetName(),
                issue.getRowNumber(), issue.getColumnKey(), issue.getColumnLabel(), issue.getIssueType(),
                issue.getReason(), issue.isInProgress()));

        }

        final List<DiaryTypeErrorModel> periodErrors
            = DiaryCheckServiceImpl.filterErrors(checked.getErrors(), year, yearMonth);
        final List<DiaryTypeErrorDto>   errors       = new ArrayList<>();

        for (final DiaryTypeErrorModel error : periodErrors) {

            errors.add(new DiaryTypeErrorDto(error.getPath(), error.getMessage(), error.getSheetNames()));

        }

        final Integer                              scopeYear = DiaryCheckServiceImpl.resolveScopeYear(year, yearMonth);
        final List<DiaryCheckYearCountDto>         years
            = DiaryCheckServiceImpl.countYears(checked.getIssues());
        final List<DiaryCheckYearMonthCountDto>    yearMonths
            = DiaryCheckServiceImpl.countYearMonths(checked.getIssues(), scopeYear);
        final List<DiaryCheckIssueTypeCountDto>    typeCounts
            = DiaryCheckServiceImpl.countIssueTypes(periodIssues);
        final int                                  fileCount
            = DiaryCheckServiceImpl.countFiles(load.getFiles(), typed, year, yearMonth, issueType);
        final int                                  recordCount
            = DiaryCheckServiceImpl.countRecords(checked, typed, year, yearMonth, issueType);
        final DiaryCheckResponse                   result
            = new DiaryCheckResponse(fileCount, recordCount, typed.size(), filtered.size(), resolvedPage, resolvedSize,
                pageCount, load.isFromCache(), DiaryCheckServiceImpl.issueTypes(typeCounts), years, yearMonths, typeCounts,
                issues, errors);
        return result;

    }

    /**
     * 先頭の絞り込みに合わせたファイル数を返す。
     *
     * @since 0.3.0
     *
     * @param files
     *                  読み込んだファイル
     * @param typed
     *                  年・年月・種類で絞った不備
     * @param year
     *                  西暦
     * @param yearMonth
     *                  年月
     * @param issueType
     *                  不備の種類
     *
     * @return ファイル数
     */
    private static int countFiles(final List<DiaryCheckFileModel> files, final List<DiaryCheckIssueModel> typed,
        final Integer year, final String yearMonth, final String issueType) {

        final int result;

        /* 種類の指定があるか */
        if (!KmgString.isBlank(issueType)) {

            // ある場合

            // その種類の不備があるファイルを数える
            result = DiaryCheckServiceImpl.countIssueFiles(typed);
            return result;

        }

        int count = 0;

        for (final DiaryCheckFileModel file : files) {

            final String fileYearMonth = DiaryCheckServiceImpl.yearMonthText(file.getYearMonth());

            /* 対象の期間か */
            if (DiaryCheckServiceImpl.matchesPeriod(fileYearMonth, year, yearMonth)) {

                // 対象の場合

                // 1 件足す
                count++;

            }

        }

        result = count;
        return result;

    }

    /**
     * 不備があるファイルの数を返す。
     *
     * @since 0.3.0
     *
     * @param issues
     *               不備
     *
     * @return ファイル数
     */
    private static int countIssueFiles(final List<DiaryCheckIssueModel> issues) {

        final Set<String> paths = new HashSet<>();

        for (final DiaryCheckIssueModel issue : issues) {

            paths.add(issue.getRelativePath());

        }

        final int result = paths.size();
        return result;

    }

    /**
     * 先頭の絞り込みに合わせたデータ行の数を返す。
     *
     * @since 0.3.0
     *
     * @param checked
     *                  判定結果
     * @param typed
     *                  年・年月・種類で絞った不備
     * @param year
     *                  西暦
     * @param yearMonth
     *                  年月
     * @param issueType
     *                  不備の種類
     *
     * @return データ行の数
     */
    private static int countRecords(final DiaryCheckResultModel checked, final List<DiaryCheckIssueModel> typed,
        final Integer year, final String yearMonth, final String issueType) {

        final int result;

        /* 種類の指定があるか */
        if (!KmgString.isBlank(issueType)) {

            // ある場合

            // その種類の不備がある行を数える
            result = DiaryCheckServiceImpl.countIssueRows(typed);
            return result;

        }

        /* 年も年月も指定が無いか */
        if ((year == null) && KmgString.isBlank(yearMonth)) {

            // 指定が無い場合

            // 全体の件数を返す
            result = checked.getRecordCount();
            return result;

        }

        int count = 0;

        for (final DiaryCheckFileSummaryModel file : checked.getFiles()) {

            /* 対象の期間か */
            if (DiaryCheckServiceImpl.matchesPeriod(file.getYearMonth(), year, yearMonth)) {

                // 対象の場合

                // ファイルの件数を足す
                count += file.getRecordCount();

            }

        }

        result = count;
        return result;

    }

    /**
     * 不備がある行の数を返す。
     *
     * @since 0.3.0
     *
     * @param issues
     *               不備
     *
     * @return 行の数
     */
    private static int countIssueRows(final List<DiaryCheckIssueModel> issues) {

        final Set<String> rows = new HashSet<>();

        for (final DiaryCheckIssueModel issue : issues) {

            /* 行があるか */
            if (issue.getRowNumber() > 0) {

                // ある場合

                // ファイルとシートと行で数える
                rows.add(issue.getRelativePath() + '\t' + issue.getSheetName() + '\t' + issue.getRowNumber());

            }

        }

        final int result = rows.size();
        return result;

    }

    /**
     * 年月を {@code yyyy-MM} の文字列にする。
     *
     * @since 0.3.0
     *
     * @param yearMonth
     *                  年月
     *
     * @return 年月。無いときは空文字
     */
    private static String yearMonthText(final YearMonth yearMonth) {

        final String result;

        /* 年月が無いか */
        if (yearMonth == null) {

            // 無い場合

            // 空文字を返す
            result = "";
            return result;

        }

        result = yearMonth.toString();
        return result;

    }

    /**
     * 年月から西暦を返す。
     *
     * @since 0.3.0
     *
     * @param yearMonth
     *                  年月
     *
     * @return 西暦。取れないときは 0
     */
    private static int yearOf(final String yearMonth) {

        int result = 0;

        /* 年月が短いか */
        if ((yearMonth == null) || (yearMonth.length() < 4)) {

            // 短い場合

            // 取れないとする
            return result;

        }

        try {

            // 先頭 4 文字を年にする
            result = Integer.parseInt(yearMonth.substring(0, 4));

        } catch (final NumberFormatException e) {

            // 数値ではない場合

            // 取れないとする
            result = 0;

        }

        return result;

    }

    /**
     * パスのファイル名から年月を返す。
     *
     * @since 0.3.0
     *
     * @param path
     *             パス
     *
     * @return 年月（{@code yyyy-MM}）。取れないときは空文字
     */
    private static String yearMonthOfPath(final String path) {

        String result = "";

        /* パスが空か */
        if (KmgString.isBlank(path)) {

            // 空の場合

            // 空文字を返す
            return result;

        }

        final String normalized = path.replace('\\', '/');
        final int    slash      = normalized.lastIndexOf('/');
        final String fileName;

        /* フォルダがあるか */
        if (slash < 0) {

            // 無い場合

            // パス全体をファイル名にする
            fileName = normalized;

        } else {

            // ある場合

            // 最後の区切りより後ろをファイル名にする
            fileName = normalized.substring(slash + 1);

        }

        final Matcher matcher = DiaryCheckServiceImpl.YEAR_MONTH_IN_FILE_NAME.matcher(fileName);

        /* 年月があるか */
        if (!matcher.find()) {

            // 無い場合

            // 空文字を返す
            return result;

        }

        final int year  = Integer.parseInt(matcher.group(1));
        final int month = Integer.parseInt(matcher.group(2));

        /* 月として正しいか */
        if ((month >= 1) && (month <= 12)) {

            // 正しい場合

            // yyyy-MM にする
            result = String.format("%04d-%02d", Integer.valueOf(year), Integer.valueOf(month));

        }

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
     *                    キャッシュを捨てて読み直すか
     * @param year
     *                    西暦
     * @param yearMonth
     *                    年月
     * @param issueType
     *                    不備の種類
     * @param keyword
     *                    一覧の検索語
     * @param page
     *                    ページ（1 始まり）
     * @param pageSize
     *                    1 ページの件数
     *
     * @return レスポンス
     */
    @Override
    public synchronized DiaryCheckResponse check(final boolean refresh, final Integer year, final String yearMonth,
        final String issueType, final String keyword, final Integer page, final Integer pageSize) {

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

        final String resolvedYearMonth = DiaryCheckServiceImpl.normalizeYearMonth(yearMonth);
        result = DiaryCheckServiceImpl.toResponse(load, checked, year, resolvedYearMonth, issueType, keyword, page,
            pageSize);

        final long elapsedMillis = System.currentTimeMillis() - startMillis;
        DiaryCheckServiceImpl.LOGGER.info(
            "日記チェック: 完了 files={} records={} issues={} matched={} errors={} elapsedMs={}", result.getFileCount(),
            result.getRecordCount(), result.getIssueCount(), result.getMatchedCount(), result.getErrors().size(),
            elapsedMillis);
        return result;

    }

}
