package kmg.gr.gr003.marathondiaryexcel.diary.domain.logic.impl;

import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Component;

import kmg.core.infrastructure.type.KmgString;
import kmg.gr.gr003.marathondiaryexcel.diary.application.logic.DiaryCheckLogic;
import kmg.gr.gr003.marathondiaryexcel.diary.application.model.DiaryCheckFileModel;
import kmg.gr.gr003.marathondiaryexcel.diary.application.model.DiaryCheckFileSummaryModel;
import kmg.gr.gr003.marathondiaryexcel.diary.application.model.DiaryCheckIssueModel;
import kmg.gr.gr003.marathondiaryexcel.diary.application.model.DiaryCheckLoadModel;
import kmg.gr.gr003.marathondiaryexcel.diary.application.model.DiaryCheckResultModel;
import kmg.gr.gr003.marathondiaryexcel.diary.application.model.DiaryRecordModel;
import kmg.gr.gr003.marathondiaryexcel.diary.application.model.DiaryTypeErrorModel;
import kmg.gr.gr003.marathondiaryexcel.diary.application.types.DiaryCheckIssueTypes;
import kmg.gr.gr003.marathondiaryexcel.diary.application.types.DiaryRecordColumnTypes;

/**
 * 日記チェックの判定ロジックの実装
 *
 * @author KenichiroArai
 *
 * @since 0.3.0
 *
 * @version 0.3.0
 */
@Component
@SuppressWarnings("nls")
public class DiaryCheckLogicImpl implements DiaryCheckLogic {

    /**
     * 1 日の分（24:00）
     *
     * @since 0.3.0
     */
    private static final long MINUTES_PER_DAY = 1440L;

    /**
     * 完了を表すチケット状態
     *
     * @since 0.3.0
     */
    private static final String TICKET_STATUS_DONE = "済み";

    /**
     * 終了を解釈する。開始が 0:00 より後で終了が 0:00 なら 24:00 とする。
     *
     * @since 0.3.0
     *
     * @param startMinutes
     *                     開始（分）
     * @param endMinutes
     *                     終了（分）
     *
     * @return 解釈後の終了。終了が無いときは {@code null}
     */
    static Long interpretEnd(final Long startMinutes, final Long endMinutes) {

        Long result = endMinutes;

        /* 終了が無いか */
        if (endMinutes == null) {

            // 無い場合

            // 解釈しない
            return result;

        }

        /* すでに 24:00 か */
        if (endMinutes.longValue() == DiaryCheckLogicImpl.MINUTES_PER_DAY) {

            // 24:00 の場合

            // そのまま使う
            return result;

        }

        /* 終了が 0:00 以外か */
        if (endMinutes.longValue() != 0L) {

            // 0:00 以外の場合

            // そのまま使う
            return result;

        }

        /* 開始が 0:00 より後か */
        if ((startMinutes != null) && (startMinutes.longValue() > 0L)) {

            // 後の場合

            // その日の終わりとする
            result = Long.valueOf(DiaryCheckLogicImpl.MINUTES_PER_DAY);

        }

        return result;

    }

    /**
     * 文字列が空か。
     *
     * @since 0.3.0
     *
     * @param text
     *             文字列
     *
     * @return 空なら true
     */
    private static boolean isBlank(final String text) {

        final boolean result = KmgString.isBlank(text);
        return result;

    }

    /**
     * 相対パスのファイル名から年月を返す。
     *
     * @since 0.3.0
     *
     * @param relativePath
     *                     相対パス
     *
     * @return 年月（{@code yyyy-MM}）。取れないときは空文字
     */
    private static String yearMonthText(final String relativePath) {

        String result = "";

        /* パスが空か */
        if (KmgString.isBlank(relativePath)) {

            // 空の場合

            // 空文字を返す
            return result;

        }

        final String normalized = relativePath.replace('\\', '/');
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

        final YearMonth yearMonth = DiaryRecordLoadLogicImpl.extractYearMonth(fileName);

        /* 年月が取れたか */
        if (yearMonth != null) {

            // 取れた場合

            // yyyy-MM にする
            result = yearMonth.toString();

        }

        return result;

    }

    /**
     * ファイルの年月を返す。ファイルが無いときはパスから取る。
     *
     * @since 0.3.0
     *
     * @param file
     *                     ファイル
     * @param relativePath
     *                     相対パス
     *
     * @return 年月（{@code yyyy-MM}）
     */
    private static String resolveYearMonth(final DiaryCheckFileModel file, final String relativePath) {

        final String result;

        /* ファイルがあり、年月があるか */
        if ((file != null) && (file.getYearMonth() != null)) {

            // ある場合

            // ファイルの年月を使う
            result = file.getYearMonth().toString();
            return result;

        }

        result = DiaryCheckLogicImpl.yearMonthText(relativePath);
        return result;

    }

    /**
     * 読み込んだ日記を判定する。
     *
     * @since 0.3.0
     *
     * @param load
     *             読み込み結果
     *
     * @return 判定結果
     */
    @Override
    public DiaryCheckResultModel check(final DiaryCheckLoadModel load) {

        final List<DiaryCheckIssueModel> issues  = new ArrayList<>();
        final List<DiaryTypeErrorModel>  errors  = new ArrayList<>(load.getErrors());
        final List<DiaryRecordModel>     records = this.collectRecords(load);
        final DiaryCheckResultModel      result;

        records.sort(Comparator.comparing(DiaryRecordModel::getDate).thenComparingInt(DiaryRecordModel::getRowNumber));

        final Map<String, Integer> sequenceCounts = new HashMap<>();

        for (int i = 0; i < records.size(); i++) {

            final boolean             inProgress = i == (records.size() - 1);
            final DiaryRecordModel    record     = records.get(i);
            final DiaryRecordModel    previous   = this.findPreviousOnSameDay(records, i);
            final DiaryCheckFileModel file       = this.findFile(load, record.getRelativePath());
            this.checkRecord(issues, record, previous, file, i, records, sequenceCounts, inProgress);

        }

        for (final DiaryCheckFileModel file : load.getFiles()) {

            /* カテゴリ列が無いか（読めたファイルだけ） */
            if ((file.getErrorMessage() == null) && !file.isCategoryColumnPresent()) {

                // 無い場合

                // ファイルのエラーにする
                errors.add(new DiaryTypeErrorModel(file.getRelativePath(), "リストにカテゴリ列がありません"));

            }

        }

        final List<DiaryCheckFileSummaryModel> files = DiaryCheckLogicImpl.summarizeFiles(load, records);
        result = new DiaryCheckResultModel(records.size(), files, issues, errors);
        return result;

    }

    /**
     * ファイルごとのデータ行の数をまとめる。
     *
     * @since 0.3.0
     *
     * @param load
     *                読み込み結果
     * @param records
     *                認識したデータ行
     *
     * @return ファイルごとの件数
     */
    private static List<DiaryCheckFileSummaryModel> summarizeFiles(final DiaryCheckLoadModel load,
        final List<DiaryRecordModel> records) {

        final Map<String, Integer>                   counts = new HashMap<>();
        final List<DiaryCheckFileSummaryModel>       result = new ArrayList<>();

        for (final DiaryRecordModel record : records) {

            DiaryCheckLogicImpl.addCount(counts, record.getRelativePath());

        }

        for (final DiaryCheckFileModel file : load.getFiles()) {

            final String  yearMonth = DiaryCheckLogicImpl.resolveYearMonth(file, file.getRelativePath());
            final Integer counted   = counts.get(file.getRelativePath());
            final int     recordCount;

            /* このファイルのデータ行があるか */
            if (counted == null) {

                // 無い場合

                // 0 件にする
                recordCount = 0;

            } else {

                // ある場合

                // 数えた件数を使う
                recordCount = counted.intValue();

            }

            result.add(new DiaryCheckFileSummaryModel(file.getRelativePath(), yearMonth, recordCount));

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
     */
    private static void addCount(final Map<String, Integer> counts, final String key) {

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
     * 不備を追加する。
     *
     * @since 0.3.0
     *
     * @param issues
     *                     不備の一覧
     * @param record
     *                     日記の行
     * @param column
     *                     列
     * @param yearMonth
     *                     ファイル名の年月
     * @param issueType
     *                     不備の種類
     * @param inProgress
     *                     作業中か
     */
    private void addIssue(final List<DiaryCheckIssueModel> issues, final DiaryRecordModel record, final String yearMonth,
        final DiaryRecordColumnTypes column, final DiaryCheckIssueTypes issueType, final boolean inProgress) {

        issues.add(new DiaryCheckIssueModel(record.getRelativePath(), yearMonth, record.getSheetName(),
            record.getRowNumber(), column.getKey(), column.getLabel(), issueType.getKey(), issueType.getDetail(),
            inProgress));

    }

    /**
     * カテゴリを判定する。
     *
     * @since 0.3.0
     *
     * @param issues
     *                     不備の一覧
     * @param record
     *                     日記の行
     * @param file
     *                     ファイル
     * @param yearMonth
     *                     ファイル名の年月
     * @param inProgress
     *                     作業中か
     */
    private void checkCategory(final List<DiaryCheckIssueModel> issues, final DiaryRecordModel record,
        final DiaryCheckFileModel file, final String yearMonth, final boolean inProgress) {

        final String category = record.getTextValue(DiaryRecordColumnTypes.CATEGORY);

        /* カテゴリが空か */
        if (DiaryCheckLogicImpl.isBlank(category)) {

            // 空の場合

            /* 作業中以外か */
            if (!inProgress) {

                // 作業中以外の場合

                // 必須の不備にする
                this.addIssue(issues, record, yearMonth, DiaryRecordColumnTypes.CATEGORY,
                    DiaryCheckIssueTypes.CATEGORY_MISSING, inProgress);

            }

            return;

        }

        /* ファイルが無い、またはカテゴリ列が無いか */
        if ((file == null) || !file.isCategoryColumnPresent()) {

            // 突き合わせできない場合

            // リスト外の判定はしない
            return;

        }

        boolean found = false;

        for (final String listed : file.getCategories()) {

            /* リストの値と一致するか */
            if (KmgString.equals(category, listed)) {

                // 一致する場合

                // リストにある
                found = true;
                break;

            }

        }

        /* リストに無いか */
        if (!found) {

            // 無い場合

            // リスト外の不備にする
            this.addIssue(issues, record, yearMonth, DiaryRecordColumnTypes.CATEGORY,
                DiaryCheckIssueTypes.CATEGORY_NOT_IN_LIST, inProgress);

        }

    }

    /**
     * 内容を判定する。
     *
     * @since 0.3.0
     *
     * @param issues
     *                     不備の一覧
     * @param record
     *                     日記の行
     * @param yearMonth
     *                     ファイル名の年月
     * @param inProgress
     *                     作業中か
     */
    private void checkContent(final List<DiaryCheckIssueModel> issues, final DiaryRecordModel record,
        final String yearMonth, final boolean inProgress) {

        /* 作業中か */
        if (inProgress) {

            // 作業中の場合

            // 内容は任意
            return;

        }

        /* 内容が空か */
        if (DiaryCheckLogicImpl.isBlank(record.getTextValue(DiaryRecordColumnTypes.CONTENT))) {

            // 空の場合

            // 不備にする
            this.addIssue(issues, record, yearMonth, DiaryRecordColumnTypes.CONTENT,
                DiaryCheckIssueTypes.CONTENT_MISSING, inProgress);

        }

    }

    /**
     * 時間を判定する。
     *
     * @since 0.3.0
     *
     * @param issues
     *                     不備の一覧
     * @param record
     *                     日記の行
     * @param yearMonth
     *                     ファイル名の年月
     * @param inProgress
     *                     作業中か
     */
    private void checkDuration(final List<DiaryCheckIssueModel> issues, final DiaryRecordModel record,
        final String yearMonth, final boolean inProgress) {

        final Long startMinutes    = record.getNumericValue(DiaryRecordColumnTypes.START);
        final Long endMinutes      = record.getNumericValue(DiaryRecordColumnTypes.END);
        final Long durationMinutes = record.getNumericValue(DiaryRecordColumnTypes.DURATION);

        /* 終了が無いか */
        if (endMinutes == null) {

            // 無い場合

            this.checkDurationWithoutEnd(issues, record, yearMonth, durationMinutes, inProgress);
            return;

        }

        /* 開始が無いか */
        if (startMinutes == null) {

            // 無い場合

            // 時間の一致は見ない
            return;

        }

        final Long interpretedEnd = DiaryCheckLogicImpl.interpretEnd(startMinutes, endMinutes);
        final long expected       = interpretedEnd.longValue() - startMinutes.longValue();

        /* 時間が空か、期待値と違うか */
        if ((durationMinutes == null) || (durationMinutes.longValue() != expected)) {

            // 一致しない場合

            // 不備にする
            this.addIssue(issues, record, yearMonth, DiaryRecordColumnTypes.DURATION,
                DiaryCheckIssueTypes.DURATION_MISMATCH, inProgress);

        }

    }

    /**
     * 終了が空のときの時間を判定する。
     *
     * @since 0.3.0
     *
     * @param issues
     *                          不備の一覧
     * @param record
     *                          日記の行
     * @param yearMonth
     *                          ファイル名の年月
     * @param durationMinutes
     *                          時間（分）
     * @param inProgress
     *                          作業中か
     */
    private void checkDurationWithoutEnd(final List<DiaryCheckIssueModel> issues, final DiaryRecordModel record,
        final String yearMonth, final Long durationMinutes, final boolean inProgress) {

        /* 作業中以外か */
        if (!inProgress) {

            // 作業中以外の場合

            // 終了欠落で扱う
            return;

        }

        /* 時間が空か 0 か */
        if ((durationMinutes == null) || (durationMinutes.longValue() == 0L)) {

            // 許す場合

            // 不備にしない
            return;

        }

        // 作業中で終了が空なのに時間が 0 以外の場合

        // 不備にする
        this.addIssue(issues, record, yearMonth, DiaryRecordColumnTypes.DURATION, DiaryCheckIssueTypes.DURATION_MISMATCH,
            inProgress);

    }

    /**
     * 終了を判定する。
     *
     * @since 0.3.0
     *
     * @param issues
     *                     不備の一覧
     * @param record
     *                     日記の行
     * @param yearMonth
     *                     ファイル名の年月
     * @param inProgress
     *                     作業中か
     */
    private void checkEnd(final List<DiaryCheckIssueModel> issues, final DiaryRecordModel record, final String yearMonth,
        final boolean inProgress) {

        final Long startMinutes = record.getNumericValue(DiaryRecordColumnTypes.START);
        final Long endMinutes   = record.getNumericValue(DiaryRecordColumnTypes.END);

        /* 終了が無いか */
        if (endMinutes == null) {

            // 無い場合

            /* 作業中以外か */
            if (!inProgress) {

                // 作業中以外の場合

                // 必須の不備にする
                this.addIssue(issues, record, yearMonth, DiaryRecordColumnTypes.END, DiaryCheckIssueTypes.END_MISSING,
                    inProgress);

            }

            return;

        }

        /* 開始が無いか */
        if (startMinutes == null) {

            // 無い場合

            // 開始側で判定する
            return;

        }

        final Long interpretedEnd = DiaryCheckLogicImpl.interpretEnd(startMinutes, endMinutes);

        /* 解釈後の終了が開始より前か */
        if (interpretedEnd.longValue() < startMinutes.longValue()) {

            // 前の場合

            // 不備にする
            this.addIssue(issues, record, yearMonth, DiaryRecordColumnTypes.END, DiaryCheckIssueTypes.END_BEFORE_START,
                inProgress);

        }

    }

    /**
     * 番号を判定する。
     *
     * @since 0.3.0
     *
     * @param issues
     *                     不備の一覧
     * @param record
     *                     日記の行
     * @param previous
     *                     時系列でひとつ前の行。先頭のときは {@code null}
     * @param yearMonth
     *                     ファイル名の年月
     * @param index
     *                     時系列の位置
     * @param inProgress
     *                     作業中か
     */
    private void checkNumber(final List<DiaryCheckIssueModel> issues, final DiaryRecordModel record,
        final DiaryRecordModel previous, final String yearMonth, final int index, final boolean inProgress) {

        final Long number = record.getNumericValue(DiaryRecordColumnTypes.NUMBER);

        /* 番号が無いか */
        if (number == null) {

            // 無い場合

            // 必須の不備にする
            this.addIssue(issues, record, yearMonth, DiaryRecordColumnTypes.NUMBER, DiaryCheckIssueTypes.NUMBER_MISSING,
                inProgress);
            return;

        }

        /* 先頭か */
        if (index == 0) {

            // 先頭の場合

            /* 1 ではないか */
            if (number.longValue() != 1L) {

                // 1 ではない場合

                // 不備にする
                this.addIssue(issues, record, yearMonth, DiaryRecordColumnTypes.NUMBER,
                    DiaryCheckIssueTypes.NUMBER_NOT_FROM_ONE, inProgress);

            }

            return;

        }

        this.checkNumberSequence(issues, record, previous, yearMonth, number, inProgress);

    }

    /**
     * 番号がひとつ前の番号 + 1 かを判定する。
     *
     * @since 0.3.0
     *
     * @param issues
     *                     不備の一覧
     * @param record
     *                     日記の行
     * @param previous
     *                     時系列でひとつ前の行
     * @param yearMonth
     *                     ファイル名の年月
     * @param number
     *                     今の番号
     * @param inProgress
     *                     作業中か
     */
    private void checkNumberSequence(final List<DiaryCheckIssueModel> issues, final DiaryRecordModel record,
        final DiaryRecordModel previous, final String yearMonth, final Long number, final boolean inProgress) {

        final Long previousNumber = previous.getNumericValue(DiaryRecordColumnTypes.NUMBER);

        /* ひとつ前の番号が無いか */
        if (previousNumber == null) {

            // 無い場合

            // 連番の判定はしない
            return;

        }

        /* ひとつ前 + 1 ではないか */
        if (number.longValue() != (previousNumber.longValue() + 1L)) {

            // 違う場合

            // 不備にする
            this.addIssue(issues, record, yearMonth, DiaryRecordColumnTypes.NUMBER,
                DiaryCheckIssueTypes.NUMBER_NOT_SEQUENTIAL, inProgress);

        }

    }

    /**
     * 1 行を判定する。
     *
     * @since 0.3.0
     *
     * @param issues
     *                     不備の一覧
     * @param record
     *                     日記の行
     * @param previousSameDay
     *                     同じ日シートのひとつ前
     * @param file
     *                     ファイル
     * @param index
     *                     時系列の位置
     * @param records
     *                     認識した全行
     * @param sequenceCounts
     *                     日シートとカテゴリごとの出現回数
     * @param inProgress
     *                     作業中か
     */
    private void checkRecord(final List<DiaryCheckIssueModel> issues, final DiaryRecordModel record,
        final DiaryRecordModel previousSameDay, final DiaryCheckFileModel file, final int index,
        final List<DiaryRecordModel> records, final Map<String, Integer> sequenceCounts, final boolean inProgress) {

        final DiaryRecordModel previousOverall;

        /* 先頭か */
        if (index == 0) {

            // 先頭の場合

            // 全体のひとつ前は無い
            previousOverall = null;

        } else {

            // 先頭以外の場合

            // 時系列のひとつ前を使う
            previousOverall = records.get(index - 1);

        }

        final String yearMonth = DiaryCheckLogicImpl.resolveYearMonth(file, record.getRelativePath());
        this.checkNumber(issues, record, previousOverall, yearMonth, index, inProgress);
        this.checkStart(issues, record, previousSameDay, yearMonth, inProgress);
        this.checkEnd(issues, record, yearMonth, inProgress);
        this.checkDuration(issues, record, yearMonth, inProgress);
        this.checkTicketNumber(issues, record, yearMonth, inProgress);
        this.checkCategory(issues, record, file, yearMonth, inProgress);
        this.checkSequence(issues, record, sequenceCounts, yearMonth, inProgress);
        this.checkContent(issues, record, yearMonth, inProgress);
        this.checkTicketStatus(issues, record, yearMonth, inProgress);

    }

    /**
     * 連番を判定する。
     *
     * @since 0.3.0
     *
     * @param issues
     *                     不備の一覧
     * @param record
     *                     日記の行
     * @param sequenceCounts
     *                     日シートとカテゴリごとの出現回数
     * @param yearMonth
     *                     ファイル名の年月
     * @param inProgress
     *                     作業中か
     */
    private void checkSequence(final List<DiaryCheckIssueModel> issues, final DiaryRecordModel record,
        final Map<String, Integer> sequenceCounts, final String yearMonth, final boolean inProgress) {

        final Long sequence = record.getNumericValue(DiaryRecordColumnTypes.SEQUENCE);
        final long expected = this.nextSequence(sequenceCounts, record);

        /* 連番が無いか */
        if (sequence == null) {

            // 無い場合

            // 必須の不備にする
            this.addIssue(issues, record, yearMonth, DiaryRecordColumnTypes.SEQUENCE,
                DiaryCheckIssueTypes.SEQUENCE_MISSING, inProgress);
            return;

        }

        /* 出現順と違うか */
        if (sequence.longValue() != expected) {

            // 違う場合

            // 不備にする
            this.addIssue(issues, record, yearMonth, DiaryRecordColumnTypes.SEQUENCE,
                DiaryCheckIssueTypes.SEQUENCE_MISMATCH, inProgress);

        }

    }

    /**
     * 開始を判定する。
     *
     * @since 0.3.0
     *
     * @param issues
     *                          不備の一覧
     * @param record
     *                          日記の行
     * @param previousSameDay
     *                          同じ日シートのひとつ前
     * @param yearMonth
     *                          ファイル名の年月
     * @param inProgress
     *                          作業中か
     */
    private void checkStart(final List<DiaryCheckIssueModel> issues, final DiaryRecordModel record,
        final DiaryRecordModel previousSameDay, final String yearMonth, final boolean inProgress) {

        final Long startMinutes = record.getNumericValue(DiaryRecordColumnTypes.START);
        final Long endMinutes   = record.getNumericValue(DiaryRecordColumnTypes.END);

        /* 開始が無いか */
        if (startMinutes == null) {

            // 無い場合

            // 必須の不備にする
            this.addIssue(issues, record, yearMonth, DiaryRecordColumnTypes.START, DiaryCheckIssueTypes.START_MISSING,
                inProgress);
            return;

        }

        /* 終了があるか */
        if (endMinutes != null) {

            final Long interpretedEnd = DiaryCheckLogicImpl.interpretEnd(startMinutes, endMinutes);

            /* 開始が解釈後の終了より後か */
            if (startMinutes.longValue() > interpretedEnd.longValue()) {

                // 後の場合

                // 不備にする
                this.addIssue(issues, record, yearMonth, DiaryRecordColumnTypes.START,
                    DiaryCheckIssueTypes.START_AFTER_END, inProgress);

            }

        }

        this.checkStartAgainstPrevious(issues, record, previousSameDay, yearMonth, startMinutes, inProgress);

    }

    /**
     * 同じ日シートのひとつ前と比べて開始を判定する。
     *
     * @since 0.3.0
     *
     * @param issues
     *                          不備の一覧
     * @param record
     *                          日記の行
     * @param previousSameDay
     *                          同じ日シートのひとつ前
     * @param yearMonth
     *                          ファイル名の年月
     * @param startMinutes
     *                          開始（分）
     * @param inProgress
     *                          作業中か
     */
    private void checkStartAgainstPrevious(final List<DiaryCheckIssueModel> issues, final DiaryRecordModel record,
        final DiaryRecordModel previousSameDay, final String yearMonth, final Long startMinutes,
        final boolean inProgress) {

        /* 同じ日のひとつ前が無いか */
        if (previousSameDay == null) {

            // 無い場合

            // 比較しない
            return;

        }

        final Long previousStart = previousSameDay.getNumericValue(DiaryRecordColumnTypes.START);
        final Long previousEnd   = previousSameDay.getNumericValue(DiaryRecordColumnTypes.END);
        final Long boundary;

        /* ひとつ前の終了が空か */
        if (previousEnd == null) {

            // 空の場合

            // ひとつ前の開始以降とする
            boundary = previousStart;

        } else {

            // 終了がある場合

            // 解釈後の終了以降とする
            boundary = DiaryCheckLogicImpl.interpretEnd(previousStart, previousEnd);

        }

        /* 境界が無い、または開始が境界以降か */
        if ((boundary == null) || (startMinutes.longValue() >= boundary.longValue())) {

            // 問題ない場合

            // 不備にしない
            return;

        }

        // 開始がひとつ前より前の場合

        // 不備にする
        this.addIssue(issues, record, yearMonth, DiaryRecordColumnTypes.START,
            DiaryCheckIssueTypes.START_BEFORE_PREVIOUS, inProgress);

    }

    /**
     * チケット番号を判定する。
     *
     * @since 0.3.0
     *
     * @param issues
     *                     不備の一覧
     * @param record
     *                     日記の行
     * @param yearMonth
     *                     ファイル名の年月
     * @param inProgress
     *                     作業中か
     */
    private void checkTicketNumber(final List<DiaryCheckIssueModel> issues, final DiaryRecordModel record,
        final String yearMonth, final boolean inProgress) {

        /* 作業中か */
        if (inProgress) {

            // 作業中の場合

            // チケット番号は任意
            return;

        }

        /* チケット番号が空か */
        if (DiaryCheckLogicImpl.isBlank(record.getTextValue(DiaryRecordColumnTypes.TICKET_NUMBER))) {

            // 空の場合

            // 不備にする
            this.addIssue(issues, record, yearMonth, DiaryRecordColumnTypes.TICKET_NUMBER,
                DiaryCheckIssueTypes.TICKET_NUMBER_MISSING, inProgress);

        }

    }

    /**
     * チケット状態を判定する。
     *
     * @since 0.3.0
     *
     * @param issues
     *                     不備の一覧
     * @param record
     *                     日記の行
     * @param yearMonth
     *                     ファイル名の年月
     * @param inProgress
     *                     作業中か
     */
    private void checkTicketStatus(final List<DiaryCheckIssueModel> issues, final DiaryRecordModel record,
        final String yearMonth, final boolean inProgress) {

        final String status = record.getTextValue(DiaryRecordColumnTypes.TICKET_STATUS);

        /* 済みか */
        if (KmgString.equals(status, DiaryCheckLogicImpl.TICKET_STATUS_DONE)) {

            // 済みの場合

            // 不備にしない
            return;

        }

        // 済み以外または空の場合

        // 確認対象にする
        this.addIssue(issues, record, yearMonth, DiaryRecordColumnTypes.TICKET_STATUS,
            DiaryCheckIssueTypes.TICKET_STATUS_NOT_DONE, inProgress);

    }

    /**
     * 認識したデータ行を集める。最新の年月ファイルのいちばん大きい日のシートは、開始がある行だけとする。
     *
     * @since 0.3.0
     *
     * @param load
     *             読み込み結果
     *
     * @return データ行
     */
    private List<DiaryRecordModel> collectRecords(final DiaryCheckLoadModel load) {

        final List<DiaryRecordModel> result          = new ArrayList<>();
        final YearMonth              latestYearMonth = this.findLatestYearMonth(load.getFiles());

        for (final DiaryCheckFileModel file : load.getFiles()) {

            /* 読み込みに失敗したファイルか */
            if (file.getErrorMessage() != null) {

                // 失敗した場合

                // 行は見ない
                continue;

            }

            for (final DiaryRecordModel record : file.getRecords()) {

                /* 最新ファイルの最大日シートで、開始が無いか */
                if (this.isLatestLastSheetWithoutStart(file, record, latestYearMonth)) {

                    // 対象外の場合

                    // データ行にしない
                    continue;

                }

                result.add(record);

            }

        }

        return result;

    }

    /**
     * 同じ日シートの同じカテゴリの出現順を進め、今の行の連番の期待値を返す。
     *
     * @since 0.3.0
     *
     * @param sequenceCounts
     *                       日シートとカテゴリごとの出現回数
     * @param record
     *                       今の行
     *
     * @return 期待する連番
     */
    private int nextSequence(final Map<String, Integer> sequenceCounts, final DiaryRecordModel record) {

        final String  key      = this.sequenceKey(record);
        final Integer previous = sequenceCounts.get(key);
        final int     result;

        /* まだ出ていないか */
        if (previous == null) {

            // 初めての場合

            // 1 から始める
            result = 1;

        } else {

            // 既にある場合

            // ひとつ進める
            result = previous.intValue() + 1;

        }

        sequenceCounts.put(key, Integer.valueOf(result));
        return result;

    }

    /**
     * 連番を数えるキーを返す。ともに空のカテゴリは同じキーにする。
     *
     * @since 0.3.0
     *
     * @param record
     *               日記の行
     *
     * @return キー
     */
    private String sequenceKey(final DiaryRecordModel record) {

        final String category = record.getTextValue(DiaryRecordColumnTypes.CATEGORY);
        final String categoryKey;
        final String result;

        /* カテゴリが空か */
        if (DiaryCheckLogicImpl.isBlank(category)) {

            // 空の場合

            // 空同士を同じにする
            categoryKey = "";

        } else {

            // ある場合

            // そのまま使う
            categoryKey = category;

        }

        result = record.getRelativePath() + "\n" + record.getSheetName() + "\n" + categoryKey;
        return result;

    }

    /**
     * 相対パスのファイルを探す。
     *
     * @since 0.3.0
     *
     * @param load
     *                     読み込み結果
     * @param relativePath
     *                     相対パス
     *
     * @return ファイル。無いときは {@code null}
     */
    private DiaryCheckFileModel findFile(final DiaryCheckLoadModel load, final String relativePath) {

        DiaryCheckFileModel result = null;

        for (final DiaryCheckFileModel file : load.getFiles()) {

            /* パスが同じか */
            if (KmgString.equals(file.getRelativePath(), relativePath)) {

                // 同じ場合

                // そのファイルを返す
                result = file;
                return result;

            }

        }

        return result;

    }

    /**
     * 最新の年月を返す。
     *
     * @since 0.3.0
     *
     * @param files
     *              ファイル
     *
     * @return 最新の年月。無いときは {@code null}
     */
    private YearMonth findLatestYearMonth(final List<DiaryCheckFileModel> files) {

        YearMonth result = null;

        for (final DiaryCheckFileModel file : files) {

            /* 年月が無いか */
            if (file.getYearMonth() == null) {

                // 無い場合

                // 飛ばす
                continue;

            }

            /* まだ無いか、より新しいか */
            if ((result == null) || file.getYearMonth().isAfter(result)) {

                // 更新する場合

                // 最新にする
                result = file.getYearMonth();

            }

        }

        return result;

    }

    /**
     * 同じ日シートのひとつ前の行を返す。
     *
     * @since 0.3.0
     *
     * @param records
     *                認識した全行
     * @param index
     *                今の位置
     *
     * @return ひとつ前。無いときは {@code null}
     */
    private DiaryRecordModel findPreviousOnSameDay(final List<DiaryRecordModel> records, final int index) {

        DiaryRecordModel       result  = null;
        final DiaryRecordModel current = records.get(index);

        for (int i = index - 1; i >= 0; i--) {

            final DiaryRecordModel previous = records.get(i);

            /* 同じシートか */
            if (this.isSameSheet(current, previous)) {

                // 同じ場合

                // ひとつ前とする
                result = previous;
                return result;

            }

        }

        return result;

    }

    /**
     * 最新の年月ファイルのいちばん大きい日のシートで、開始が無い行か。
     *
     * @since 0.3.0
     *
     * @param file
     *                          ファイル
     * @param record
     *                          行
     * @param latestYearMonth
     *                          最新の年月
     *
     * @return 対象外なら true
     */
    private boolean isLatestLastSheetWithoutStart(final DiaryCheckFileModel file, final DiaryRecordModel record,
        final YearMonth latestYearMonth) {

        boolean result = false;

        /* 最新の年月が無い、またはこのファイルが最新ではないか */
        if ((latestYearMonth == null) || (file.getYearMonth() == null) || !file.getYearMonth().equals(latestYearMonth)) {

            // 最新ではない場合

            // 対象外にしない
            return result;

        }

        /* 最大日のシートではないか */
        if (record.getDate().getDayOfMonth() != file.getMaxDay()) {

            // 違う場合

            // 対象外にしない
            return result;

        }

        /* 開始が無いか */
        if (record.getNumericValue(DiaryRecordColumnTypes.START) == null) {

            // 無い場合

            // 最新の最終シートではデータにしない
            result = true;

        }

        return result;

    }

    /**
     * 同じファイルの同じシートか。
     *
     * @since 0.3.0
     *
     * @param left
     *              左
     * @param right
     *              右
     *
     * @return 同じなら true
     */
    private boolean isSameSheet(final DiaryRecordModel left, final DiaryRecordModel right) {

        final boolean samePath  = KmgString.equals(left.getRelativePath(), right.getRelativePath());
        final boolean sameSheet = KmgString.equals(left.getSheetName(), right.getSheetName());
        final boolean result    = samePath && sameSheet;
        return result;

    }

}
