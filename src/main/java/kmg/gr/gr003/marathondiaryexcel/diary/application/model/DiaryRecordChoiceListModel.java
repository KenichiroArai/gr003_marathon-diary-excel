package kmg.gr.gr003.marathondiaryexcel.diary.application.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 「リスト」シートの 1 列分の選択肢の一覧
 * <p>
 * 見出しと同じ名前の日シートの列に対応させる。値はコードにも設定にも持たず、Excel から読む。
 * </p>
 *
 * @author KenichiroArai
 *
 * @since 0.2.0
 *
 * @version 0.2.0
 */
public class DiaryRecordChoiceListModel {

    /**
     * 見出し
     *
     * @since 0.2.0
     */
    private final String header;

    /**
     * 値（重複なし、出現順）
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
     *               見出し
     * @param values
     *               値（重複なし、出現順）
     */
    public DiaryRecordChoiceListModel(final String header, final List<String> values) {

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
     * @return 値（重複なし、出現順）
     */
    public List<String> getValues() {

        final List<String> result = Collections.unmodifiableList(this.values);
        return result;

    }

}
