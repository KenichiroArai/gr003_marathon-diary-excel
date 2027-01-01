package kmg.gr.gr003.marathondiaryexcel.diary.application.model;

import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 日記チェック用の 1 ファイル分の読み込み結果
 *
 * @author KenichiroArai
 *
 * @since 0.3.0
 *
 * @version 0.3.0
 */
public class DiaryCheckFileModel {

    /**
     * ルートからの相対パス
     *
     * @since 0.3.0
     */
    private final String relativePath;

    /**
     * ファイル名の年月
     *
     * @since 0.3.0
     */
    private final YearMonth yearMonth;

    /**
     * 読み込んだときのファイルの更新日時（エポックミリ秒）
     *
     * @since 0.3.0
     */
    private final long lastModifiedMillis;

    /**
     * 日記の行
     *
     * @since 0.3.0
     */
    private final List<DiaryRecordModel> records;

    /**
     * 「リスト」シートのカテゴリ
     *
     * @since 0.3.0
     */
    private final List<String> categories;

    /**
     * 「リスト」シートにカテゴリ列があるか
     *
     * @since 0.3.0
     */
    private final boolean categoryColumnPresent;

    /**
     * 日シートのうちいちばん大きい日。無いときは 0
     *
     * @since 0.3.0
     */
    private final int maxDay;

    /**
     * 読み込みのエラー。成功したときは {@code null}
     *
     * @since 0.3.0
     */
    private final String errorMessage;

    /**
     * このファイルをキャッシュから読んだか
     *
     * @since 0.3.0
     */
    private final boolean fromCache;

    /**
     * コンストラクタ
     *
     * @since 0.3.0
     *
     * @param relativePath
     *                              ルートからの相対パス
     * @param yearMonth
     *                              ファイル名の年月
     * @param lastModifiedMillis
     *                              ファイルの更新日時（エポックミリ秒）
     * @param records
     *                              日記の行
     * @param categories
     *                              「リスト」シートのカテゴリ
     * @param categoryColumnPresent
     *                              「リスト」シートにカテゴリ列があるか
     * @param maxDay
     *                              日シートのうちいちばん大きい日
     * @param errorMessage
     *                              読み込みのエラー。成功したときは {@code null}
     * @param fromCache
     *                              キャッシュから読んだか
     */
    public DiaryCheckFileModel(final String relativePath, final YearMonth yearMonth, final long lastModifiedMillis,
        final List<DiaryRecordModel> records, final List<String> categories, final boolean categoryColumnPresent,
        final int maxDay, final String errorMessage, final boolean fromCache) {

        this.relativePath = relativePath;
        this.yearMonth = yearMonth;
        this.lastModifiedMillis = lastModifiedMillis;
        this.records = new ArrayList<>(records);
        this.categories = new ArrayList<>(categories);
        this.categoryColumnPresent = categoryColumnPresent;
        this.maxDay = maxDay;
        this.errorMessage = errorMessage;
        this.fromCache = fromCache;

    }

    /**
     * 「リスト」シートのカテゴリを返す。
     *
     * @since 0.3.0
     *
     * @return カテゴリ
     */
    public List<String> getCategories() {

        final List<String> result = Collections.unmodifiableList(this.categories);
        return result;

    }

    /**
     * 読み込みのエラーを返す。
     *
     * @since 0.3.0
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
     * @since 0.3.0
     *
     * @return 更新日時（エポックミリ秒）
     */
    public long getLastModifiedMillis() {

        final long result = this.lastModifiedMillis;
        return result;

    }

    /**
     * 日シートのうちいちばん大きい日を返す。
     *
     * @since 0.3.0
     *
     * @return 日。無いときは 0
     */
    public int getMaxDay() {

        final int result = this.maxDay;
        return result;

    }

    /**
     * 日記の行を返す。
     *
     * @since 0.3.0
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
     * @since 0.3.0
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
     * @since 0.3.0
     *
     * @return 年月
     */
    public YearMonth getYearMonth() {

        final YearMonth result = this.yearMonth;
        return result;

    }

    /**
     * 「リスト」シートにカテゴリ列があるかを返す。
     *
     * @since 0.3.0
     *
     * @return あるなら true
     */
    public boolean isCategoryColumnPresent() {

        final boolean result = this.categoryColumnPresent;
        return result;

    }

    /**
     * キャッシュから読んだかを返す。
     *
     * @since 0.3.0
     *
     * @return キャッシュから読んだなら true
     */
    public boolean isFromCache() {

        final boolean result = this.fromCache;
        return result;

    }

}
