package kmg.gr.gr003.marathondiaryexcel.diary.application.model;

import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 日記 Excel 1 ファイル分の読み込み結果
 *
 * @author KenichiroArai
 *
 * @since 0.2.0
 *
 * @version 0.2.0
 */
public class DiaryRecordFileModel {

    /**
     * ルートからの相対パス
     *
     * @since 0.2.0
     */
    private final String relativePath;

    /**
     * ファイル名の年月
     *
     * @since 0.2.0
     */
    private final YearMonth yearMonth;

    /**
     * 読み込んだときのファイルの更新日時（エポックミリ秒）。キャッシュの有効判定に使う
     *
     * @since 0.2.0
     */
    private final long lastModifiedMillis;

    /**
     * 日記の行
     *
     * @since 0.2.0
     */
    private final List<DiaryRecordModel> records;

    /**
     * 「リスト」シートの選択肢の一覧
     *
     * @since 0.2.0
     */
    private final List<DiaryRecordChoiceListModel> choiceLists;

    /**
     * 読み込みのエラー。成功したときは {@code null}
     *
     * @since 0.2.0
     */
    private final String errorMessage;

    /**
     * コンストラクタ
     *
     * @since 0.2.0
     *
     * @param relativePath
     *                           ルートからの相対パス
     * @param yearMonth
     *                           ファイル名の年月
     * @param lastModifiedMillis
     *                           ファイルの更新日時（エポックミリ秒）
     * @param records
     *                           日記の行
     * @param choiceLists
     *                           「リスト」シートの選択肢の一覧
     * @param errorMessage
     *                           読み込みのエラー。成功したときは {@code null}
     */
    public DiaryRecordFileModel(final String relativePath, final YearMonth yearMonth, final long lastModifiedMillis,
        final List<DiaryRecordModel> records, final List<DiaryRecordChoiceListModel> choiceLists,
        final String errorMessage) {

        this.relativePath = relativePath;
        this.yearMonth = yearMonth;
        this.lastModifiedMillis = lastModifiedMillis;
        this.records = new ArrayList<>(records);
        this.choiceLists = new ArrayList<>(choiceLists);
        this.errorMessage = errorMessage;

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
     * 読み込みのエラーを返す。
     *
     * @since 0.2.0
     *
     * @return エラー。成功したときは {@code null}
     */
    public String getErrorMessage() {

        final String result = this.errorMessage;
        return result;

    }

    /**
     * ファイルの更新日時を返す。
     *
     * @since 0.2.0
     *
     * @return 更新日時（エポックミリ秒）
     */
    public long getLastModifiedMillis() {

        final long result = this.lastModifiedMillis;
        return result;

    }

    /**
     * 日記の行を返す。
     *
     * @since 0.2.0
     *
     * @return 日記の行
     */
    public List<DiaryRecordModel> getRecords() {

        final List<DiaryRecordModel> result = Collections.unmodifiableList(this.records);
        return result;

    }

    /**
     * ルートからの相対パスを返す。
     *
     * @since 0.2.0
     *
     * @return 相対パス
     */
    public String getRelativePath() {

        final String result = this.relativePath;
        return result;

    }

    /**
     * ファイル名の年月を返す。
     *
     * @since 0.2.0
     *
     * @return 年月
     */
    public YearMonth getYearMonth() {

        final YearMonth result = this.yearMonth;
        return result;

    }

}
