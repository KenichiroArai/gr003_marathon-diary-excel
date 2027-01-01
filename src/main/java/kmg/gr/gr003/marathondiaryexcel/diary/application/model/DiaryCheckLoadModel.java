package kmg.gr.gr003.marathondiaryexcel.diary.application.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 日記チェック用の全期間の読み込み結果
 *
 * @author KenichiroArai
 *
 * @since 0.3.0
 *
 * @version 0.3.0
 */
public class DiaryCheckLoadModel {

    /**
     * 読み込んだファイル
     *
     * @since 0.3.0
     */
    private final List<DiaryCheckFileModel> files;

    /**
     * 読み込みのエラー
     *
     * @since 0.3.0
     */
    private final List<DiaryTypeErrorModel> errors;

    /**
     * すべての対象ファイルをキャッシュから読んだか
     *
     * @since 0.3.0
     */
    private final boolean fromCache;

    /**
     * コンストラクタ
     *
     * @since 0.3.0
     *
     * @param files
     *                 読み込んだファイル
     * @param errors
     *                 読み込みのエラー
     * @param fromCache
     *                 すべての対象ファイルをキャッシュから読んだか
     */
    public DiaryCheckLoadModel(final List<DiaryCheckFileModel> files, final List<DiaryTypeErrorModel> errors,
        final boolean fromCache) {

        this.files = new ArrayList<>(files);
        this.errors = new ArrayList<>(errors);
        this.fromCache = fromCache;

    }

    /**
     * 読み込みのエラーを返す。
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
     * 読み込んだファイル数を返す。
     *
     * @since 0.3.0
     *
     * @return ファイル数
     */
    public int getFileCount() {

        final int result = this.files.size();
        return result;

    }

    /**
     * 読み込んだファイルを返す。
     *
     * @since 0.3.0
     *
     * @return ファイル
     */
    public List<DiaryCheckFileModel> getFiles() {

        final List<DiaryCheckFileModel> result = Collections.unmodifiableList(this.files);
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
