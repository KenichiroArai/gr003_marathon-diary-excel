package kmg.gr.gr003.marathondiaryexcel.diary.application.model;

import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 条件で日記の行を取り出した結果（一覧と分析で共通）
 *
 * @author KenichiroArai
 *
 * @since 0.2.0
 *
 * @version 0.2.0
 */
public class DiaryRecordQueryModel {

    /**
     * ファイルがある年月（昇順）
     *
     * @since 0.2.0
     */
    private final List<YearMonth> yearMonths;

    /**
     * 読み込んだ年月の範囲
     *
     * @since 0.2.0
     */
    private final DiaryRecordRangeModel range;

    /**
     * 読み込んだファイル数
     *
     * @since 0.2.0
     */
    private final int fileCount;

    /**
     * 範囲内の全ての行
     *
     * @since 0.2.0
     */
    private final List<DiaryRecordModel> loadedRecords;

    /**
     * 条件に合う行（並び替え済み）
     *
     * @since 0.2.0
     */
    private final List<DiaryRecordModel> matchedRecords;

    /**
     * 「リスト」シートの選択肢の一覧
     *
     * @since 0.2.0
     */
    private final List<DiaryRecordChoiceListModel> choiceLists;

    /**
     * エラー
     *
     * @since 0.2.0
     */
    private final List<DiaryTypeErrorModel> errors;

    /**
     * コンストラクタ
     *
     * @since 0.2.0
     *
     * @param yearMonths
     *                       ファイルがある年月
     * @param range
     *                       読み込んだ年月の範囲
     * @param fileCount
     *                       読み込んだファイル数
     * @param loadedRecords
     *                       範囲内の全ての行
     * @param matchedRecords
     *                       条件に合う行
     * @param choiceLists
     *                       「リスト」シートの選択肢の一覧
     * @param errors
     *                       エラー
     */
    public DiaryRecordQueryModel(final List<YearMonth> yearMonths, final DiaryRecordRangeModel range,
        final int fileCount, final List<DiaryRecordModel> loadedRecords, final List<DiaryRecordModel> matchedRecords,
        final List<DiaryRecordChoiceListModel> choiceLists, final List<DiaryTypeErrorModel> errors) {

        this.yearMonths = new ArrayList<>(yearMonths);
        this.range = range;
        this.fileCount = fileCount;
        this.loadedRecords = new ArrayList<>(loadedRecords);
        this.matchedRecords = new ArrayList<>(matchedRecords);
        this.choiceLists = new ArrayList<>(choiceLists);
        this.errors = new ArrayList<>(errors);

    }

    /**
     * 「リスト」シートの選択肢の一覧を返す。
     *
     * @since 0.2.0
     *
     * @return 選択肢の一覧
     */
    public List<DiaryRecordChoiceListModel> getChoiceLists() {

        final List<DiaryRecordChoiceListModel> result = Collections.unmodifiableList(this.choiceLists);
        return result;

    }

    /**
     * エラーを返す。
     *
     * @since 0.2.0
     *
     * @return エラー
     */
    public List<DiaryTypeErrorModel> getErrors() {

        final List<DiaryTypeErrorModel> result = Collections.unmodifiableList(this.errors);
        return result;

    }

    /**
     * 読み込んだファイル数を返す。
     *
     * @since 0.2.0
     *
     * @return ファイル数
     */
    public int getFileCount() {

        final int result = this.fileCount;
        return result;

    }

    /**
     * 範囲内の全ての行を返す。
     *
     * @since 0.2.0
     *
     * @return 行
     */
    public List<DiaryRecordModel> getLoadedRecords() {

        final List<DiaryRecordModel> result = Collections.unmodifiableList(this.loadedRecords);
        return result;

    }

    /**
     * 条件に合う行を返す。
     *
     * @since 0.2.0
     *
     * @return 行（並び替え済み）
     */
    public List<DiaryRecordModel> getMatchedRecords() {

        final List<DiaryRecordModel> result = Collections.unmodifiableList(this.matchedRecords);
        return result;

    }

    /**
     * 読み込んだ年月の範囲を返す。
     *
     * @since 0.2.0
     *
     * @return 範囲
     */
    public DiaryRecordRangeModel getRange() {

        final DiaryRecordRangeModel result = this.range;
        return result;

    }

    /**
     * ファイルがある年月を返す。
     *
     * @since 0.2.0
     *
     * @return 年月（昇順）
     */
    public List<YearMonth> getYearMonths() {

        final List<YearMonth> result = Collections.unmodifiableList(this.yearMonths);
        return result;

    }

}
