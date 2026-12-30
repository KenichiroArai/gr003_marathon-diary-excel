package kmg.gr.gr003.marathondiaryexcel.diary.presentation.dto;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 日記一覧の 1 行
 *
 * @author KenichiroArai
 *
 * @since 0.2.0
 *
 * @version 0.2.0
 */
public class DiaryRecordSearchRowDto {

    /**
     * ルートからの相対パス
     *
     * @since 0.2.0
     */
    private final String relativePath;

    /**
     * シート名
     *
     * @since 0.2.0
     */
    private final String sheetName;

    /**
     * Excel の行番号（1 始まり）
     *
     * @since 0.2.0
     */
    private final int rowNumber;

    /**
     * 表示用の値（レスポンスの列のキーと同じ並び）
     *
     * @since 0.2.0
     */
    private final List<String> values;

    /**
     * コンストラクタ
     *
     * @since 0.2.0
     *
     * @param relativePath
     *                     ルートからの相対パス
     * @param sheetName
     *                     シート名
     * @param rowNumber
     *                     Excel の行番号
     * @param values
     *                     表示用の値
     */
    public DiaryRecordSearchRowDto(final String relativePath, final String sheetName, final int rowNumber,
        final List<String> values) {

        this.relativePath = relativePath;
        this.sheetName = sheetName;
        this.rowNumber = rowNumber;
        this.values = new ArrayList<>(values);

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
     * Excel の行番号を返す。
     *
     * @since 0.2.0
     *
     * @return 行番号（1 始まり）
     */
    public int getRowNumber() {

        final int result = this.rowNumber;
        return result;

    }

    /**
     * シート名を返す。
     *
     * @since 0.2.0
     *
     * @return シート名
     */
    public String getSheetName() {

        final String result = this.sheetName;
        return result;

    }

    /**
     * 表示用の値を返す。
     *
     * @since 0.2.0
     *
     * @return 値
     */
    public List<String> getValues() {

        final List<String> result = Collections.unmodifiableList(this.values);
        return result;

    }

}
