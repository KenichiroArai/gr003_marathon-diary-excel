package kmg.gr.gr003.marathondiaryexcel.diary.presentation.dto;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * 選択肢による絞り込みの条件（1 列分）
 *
 * @author KenichiroArai
 *
 * @since 0.2.0
 *
 * @version 0.2.0
 */
public class DiaryRecordChoiceFilterDto {

    /**
     * 列のキー
     *
     * @since 0.2.0
     */
    private final String columnKey;

    /**
     * 残す値
     *
     * @since 0.2.0
     */
    private final List<String> values;

    /**
     * コンストラクタ
     *
     * @since 0.2.0
     *
     * @param columnKey
     *                  列のキー
     * @param values
     *                  残す値
     */
    @JsonCreator
    public DiaryRecordChoiceFilterDto(@JsonProperty("columnKey") final String columnKey,
        @JsonProperty("values") final List<String> values) {

        this.columnKey = columnKey;

        /* 値が無いか */
        if (values == null) {

            // 無い場合

            // 空リストにする
            this.values = List.of();

        } else {

            // ある場合

            // コピーを持つ
            this.values = new ArrayList<>(values);

        }

    }

    /**
     * 列のキーを返す。
     *
     * @since 0.2.0
     *
     * @return 列のキー
     */
    public String getColumnKey() {

        final String result = this.columnKey;
        return result;

    }

    /**
     * 残す値を返す。
     *
     * @since 0.2.0
     *
     * @return 残す値
     */
    public List<String> getValues() {

        final List<String> result = Collections.unmodifiableList(this.values);
        return result;

    }

}
