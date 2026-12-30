package kmg.gr.gr003.marathondiaryexcel.diary.domain.dto;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import kmg.gr.gr003.marathondiaryexcel.diary.application.model.DiaryRecordChoiceListModel;

/**
 * 「リスト」シートの 1 列分の値
 *
 * @author KenichiroArai
 *
 * @since 0.2.0
 *
 * @version 0.2.0
 */
public class DiaryRecordChoiceListDto {

    /**
     * 1 行目の見出し
     *
     * @since 0.2.0
     */
    private final String header;

    /**
     * 2 行目以降の空でない値（重複なし、出現順）
     *
     * @since 0.2.0
     */
    private final List<String> values;

    /**
     * コンストラクタ
     *
     * @since 0.2.0
     *
     * @param header
     *               1 行目の見出し
     * @param values
     *               2 行目以降の空でない値（重複なし、出現順）
     */
    public DiaryRecordChoiceListDto(final String header, final List<String> values) {

        this.header = header;
        this.values = new ArrayList<>(values);

    }

    /**
     * 見出しを返す。
     *
     * @since 0.2.0
     *
     * @return 見出し
     */
    public String getHeader() {

        final String result = this.header;
        return result;

    }

    /**
     * 値を返す。
     *
     * @since 0.2.0
     *
     * @return 値
     */
    public List<String> getValues() {

        final List<String> result = Collections.unmodifiableList(this.values);
        return result;

    }

    /**
     * 業務モデルへ変換する。
     *
     * @since 0.2.0
     *
     * @return 選択肢の一覧のモデル
     */
    public DiaryRecordChoiceListModel toModel() {

        final DiaryRecordChoiceListModel result = new DiaryRecordChoiceListModel(this.header, this.values);
        return result;

    }

}
