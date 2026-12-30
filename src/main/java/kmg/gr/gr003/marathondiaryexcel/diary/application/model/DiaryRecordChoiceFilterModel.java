package kmg.gr.gr003.marathondiaryexcel.diary.application.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import kmg.gr.gr003.marathondiaryexcel.diary.application.types.DiaryRecordColumnTypes;

/**
 * 選択肢による絞り込みの条件（1 列分）
 * <p>
 * 列の値が、指定した値のいずれかと一致する行を残す。
 * </p>
 *
 * @author KenichiroArai
 *
 * @since 0.2.0
 *
 * @version 0.2.0
 */
public class DiaryRecordChoiceFilterModel {

    /**
     * 列
     *
     * @since 0.2.0
     */
    private final DiaryRecordColumnTypes column;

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
     * @param column
     *               列
     * @param values
     *               残す値
     */
    public DiaryRecordChoiceFilterModel(final DiaryRecordColumnTypes column, final List<String> values) {

        this.column = column;
        this.values = new ArrayList<>(values);

    }

    /**
     * 列を返す。
     *
     * @since 0.2.0
     *
     * @return 列
     */
    public DiaryRecordColumnTypes getColumn() {

        final DiaryRecordColumnTypes result = this.column;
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
