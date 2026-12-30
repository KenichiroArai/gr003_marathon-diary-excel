package kmg.gr.gr003.marathondiaryexcel.diary.application.model;

/**
 * 分析の要約の 1 項目（件数、平均など）
 *
 * @author KenichiroArai
 *
 * @since 0.2.0
 *
 * @version 0.2.0
 */
public class DiaryAnalysisSummaryItemModel {

    /**
     * 項目名
     *
     * @since 0.2.0
     */
    private final String label;

    /**
     * 表示用の値
     *
     * @since 0.2.0
     */
    private final String value;

    /**
     * コンストラクタ
     *
     * @since 0.2.0
     *
     * @param label
     *              項目名
     * @param value
     *              表示用の値
     */
    public DiaryAnalysisSummaryItemModel(final String label, final String value) {

        this.label = label;
        this.value = value;

    }

    /**
     * 項目名を返す。
     *
     * @since 0.2.0
     *
     * @return 項目名
     */
    public String getLabel() {

        final String result = this.label;
        return result;

    }

    /**
     * 表示用の値を返す。
     *
     * @since 0.2.0
     *
     * @return 値
     */
    public String getValue() {

        final String result = this.value;
        return result;

    }

}
