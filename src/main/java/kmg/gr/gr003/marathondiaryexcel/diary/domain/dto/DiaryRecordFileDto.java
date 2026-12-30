package kmg.gr.gr003.marathondiaryexcel.diary.domain.dto;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 日記 Excel 1 ファイル分の日シートと「リスト」シートの値
 *
 * @author KenichiroArai
 *
 * @since 0.2.0
 *
 * @version 0.2.0
 */
public class DiaryRecordFileDto {

    /**
     * 日シート（ブック内の並び）
     *
     * @since 0.2.0
     */
    private final List<DiaryRecordSheetDto> daySheets;

    /**
     * 「リスト」シートの列ごとの値
     *
     * @since 0.2.0
     */
    private final List<DiaryRecordChoiceListDto> choiceLists;

    /**
     * コンストラクタ
     *
     * @since 0.2.0
     *
     * @param daySheets
     *                    日シート
     * @param choiceLists
     *                    「リスト」シートの列ごとの値
     */
    public DiaryRecordFileDto(final List<DiaryRecordSheetDto> daySheets,
        final List<DiaryRecordChoiceListDto> choiceLists) {

        this.daySheets = new ArrayList<>(daySheets);
        this.choiceLists = new ArrayList<>(choiceLists);

    }

    /**
     * 「リスト」シートの列ごとの値を返す。
     *
     * @since 0.2.0
     *
     * @return 列ごとの値
     */
    public List<DiaryRecordChoiceListDto> getChoiceLists() {

        final List<DiaryRecordChoiceListDto> result = Collections.unmodifiableList(this.choiceLists);
        return result;

    }

    /**
     * 日シートを返す。
     *
     * @since 0.2.0
     *
     * @return 日シート
     */
    public List<DiaryRecordSheetDto> getDaySheets() {

        final List<DiaryRecordSheetDto> result = Collections.unmodifiableList(this.daySheets);
        return result;

    }

}
