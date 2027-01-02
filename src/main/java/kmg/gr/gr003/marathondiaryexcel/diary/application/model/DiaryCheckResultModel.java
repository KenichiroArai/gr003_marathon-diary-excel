package kmg.gr.gr003.marathondiaryexcel.diary.application.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 日記チェックの判定結果
 *
 * @author KenichiroArai
 *
 * @since 0.3.0
 *
 * @version 0.3.0
 */
public class DiaryCheckResultModel {

    /**
     * 認識したデータ行の数
     *
     * @since 0.3.0
     */
    private final int recordCount;

    /**
     * ファイルごとの件数
     *
     * @since 0.3.0
     */
    private final List<DiaryCheckFileSummaryModel> files;

    /**
     * 不備
     *
     * @since 0.3.0
     */
    private final List<DiaryCheckIssueModel> issues;

    /**
     * エラー
     *
     * @since 0.3.0
     */
    private final List<DiaryTypeErrorModel> errors;

    /**
     * コンストラクタ
     *
     * @since 0.3.0
     *
     * @param recordCount
     *                    認識したデータ行の数
     * @param issues
     *                    不備
     * @param errors
     *                    エラー
     */
    public DiaryCheckResultModel(final int recordCount, final List<DiaryCheckIssueModel> issues,
        final List<DiaryTypeErrorModel> errors) {

        this(recordCount, List.of(), issues, errors);

    }

    /**
     * コンストラクタ
     *
     * @since 0.3.0
     *
     * @param recordCount
     *                    認識したデータ行の数
     * @param files
     *                    ファイルごとの件数
     * @param issues
     *                    不備
     * @param errors
     *                    エラー
     */
    public DiaryCheckResultModel(final int recordCount, final List<DiaryCheckFileSummaryModel> files,
        final List<DiaryCheckIssueModel> issues, final List<DiaryTypeErrorModel> errors) {

        this.recordCount = recordCount;
        this.files = new ArrayList<>(files);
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
    public List<DiaryTypeErrorModel> getErrors() {

        final List<DiaryTypeErrorModel> result = Collections.unmodifiableList(this.errors);
        return result;

    }

    /**
     * ファイルごとの件数を返す。
     *
     * @since 0.3.0
     *
     * @return ファイルごとの件数
     */
    public List<DiaryCheckFileSummaryModel> getFiles() {

        final List<DiaryCheckFileSummaryModel> result = Collections.unmodifiableList(this.files);
        return result;

    }

    /**
     * 不備を返す。
     *
     * @since 0.3.0
     *
     * @return 不備
     */
    public List<DiaryCheckIssueModel> getIssues() {

        final List<DiaryCheckIssueModel> result = Collections.unmodifiableList(this.issues);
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

}
