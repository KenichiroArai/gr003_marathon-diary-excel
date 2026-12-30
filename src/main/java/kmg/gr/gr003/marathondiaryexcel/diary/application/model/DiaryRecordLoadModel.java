package kmg.gr.gr003.marathondiaryexcel.diary.application.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 年月範囲の日記 Excel の読み込み結果
 *
 * @author KenichiroArai
 *
 * @since 0.2.0
 *
 * @version 0.2.0
 */
public class DiaryRecordLoadModel {

    /**
     * 読み込んだファイル数
     *
     * @since 0.2.0
     */
    private final int fileCount;

    /**
     * 日記の行（ファイルのパス順、シート順、行順）
     *
     * @since 0.2.0
     */
    private final List<DiaryRecordModel> records;

    /**
     * 「リスト」シートの選択肢の一覧（範囲内の全ファイルの和集合。範囲内で最新のファイルの並びが先頭）
     *
     * @since 0.2.0
     */
    private final List<DiaryRecordChoiceListModel> choiceLists;

    /**
     * 読み込みのエラー
     *
     * @since 0.2.0
     */
    private final List<DiaryTypeErrorModel> errors;

    /**
     * コンストラクタ
     *
     * @since 0.2.0
     *
     * @param fileCount
     *                    読み込んだファイル数
     * @param records
     *                    日記の行
     * @param choiceLists
     *                    「リスト」シートの選択肢の一覧
     * @param errors
     *                    読み込みのエラー
     */
    public DiaryRecordLoadModel(final int fileCount, final List<DiaryRecordModel> records,
        final List<DiaryRecordChoiceListModel> choiceLists, final List<DiaryTypeErrorModel> errors) {

        this.fileCount = fileCount;
        this.records = new ArrayList<>(records);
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
     * 読み込みのエラーを返す。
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

}
