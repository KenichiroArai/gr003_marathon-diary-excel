package kmg.gr.gr003.marathondiaryexcel.diary.presentation.dto;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 分析のグラフの系列
 *
 * @author KenichiroArai
 *
 * @since 0.2.0
 *
 * @version 0.2.0
 */
public class DiaryAnalysisSeriesDto {

    /**
     * 系列名
     *
     * @since 0.2.0
     */
    private final String name;

    /**
     * 値（集計表の行と同じ並びの、時間の合計（分））
     *
     * @since 0.2.0
     */
    private final List<Long> values;

    /**
     * コンストラクタ
     *
     * @since 0.2.0
     *
     * @param name
     *               系列名
     * @param values
     *               値
     */
    public DiaryAnalysisSeriesDto(final String name, final List<Long> values) {

        this.name = name;
        this.values = new ArrayList<>(values);

    }

    /**
     * 系列名を返す。
     *
     * @since 0.2.0
     *
     * @return 系列名
     */
    public String getName() {

        final String result = this.name;
        return result;

    }

    /**
     * 値を返す。
     *
     * @since 0.2.0
     *
     * @return 値
     */
    public List<Long> getValues() {

        final List<Long> result = Collections.unmodifiableList(this.values);
        return result;

    }

}
