package kmg.gr.gr003.marathondiaryexcel.diary.domain.dto;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 日シート 1 枚分の値
 *
 * @author KenichiroArai
 *
 * @since 0.2.0
 *
 * @version 0.2.0
 */
public class DiaryRecordSheetDto {

    /**
     * シート名
     *
     * @since 0.2.0
     */
    private final String sheetName;

    /**
     * 1 行目の見出し（列の並び。数式や空の見出しは空文字）
     *
     * @since 0.2.0
     */
    private final List<String> headers;

    /**
     * 2 行目以降の空でない行
     *
     * @since 0.2.0
     */
    private final List<DiaryRecordRowDto> rows;

    /**
     * コンストラクタ
     *
     * @since 0.2.0
     *
     * @param sheetName
     *                  シート名
     * @param headers
     *                  1 行目の見出し
     * @param rows
     *                  2 行目以降の空でない行
     */
    public DiaryRecordSheetDto(final String sheetName, final List<String> headers,
        final List<DiaryRecordRowDto> rows) {

        this.sheetName = sheetName;
        this.headers = new ArrayList<>(headers);
        this.rows = new ArrayList<>(rows);

    }

    /**
     * 1 行目の見出しを返す。
     *
     * @since 0.2.0
     *
     * @return 見出し
     */
    public List<String> getHeaders() {

        final List<String> result = Collections.unmodifiableList(this.headers);
        return result;

    }

    /**
     * 2 行目以降の空でない行を返す。
     *
     * @since 0.2.0
     *
     * @return 行
     */
    public List<DiaryRecordRowDto> getRows() {

        final List<DiaryRecordRowDto> result = Collections.unmodifiableList(this.rows);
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

}
