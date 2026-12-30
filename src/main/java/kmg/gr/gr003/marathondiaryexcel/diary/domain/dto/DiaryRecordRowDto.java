package kmg.gr.gr003.marathondiaryexcel.diary.domain.dto;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 日シートの 1 行の値
 *
 * @author KenichiroArai
 *
 * @since 0.2.0
 *
 * @version 0.2.0
 */
public class DiaryRecordRowDto {

    /**
     * Excel の行番号（1 始まり）
     *
     * @since 0.2.0
     */
    private final int rowNumber;

    /**
     * セル（シートの見出しと同じ並び）
     *
     * @since 0.2.0
     */
    private final List<DiaryRecordCellDto> cells;

    /**
     * コンストラクタ
     *
     * @since 0.2.0
     *
     * @param rowNumber
     *                  Excel の行番号（1 始まり）
     * @param cells
     *                  セル（シートの見出しと同じ並び）
     */
    public DiaryRecordRowDto(final int rowNumber, final List<DiaryRecordCellDto> cells) {

        this.rowNumber = rowNumber;
        this.cells = new ArrayList<>(cells);

    }

    /**
     * セルを返す。
     *
     * @since 0.2.0
     *
     * @return セル（シートの見出しと同じ並び）
     */
    public List<DiaryRecordCellDto> getCells() {

        final List<DiaryRecordCellDto> result = Collections.unmodifiableList(this.cells);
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

}
