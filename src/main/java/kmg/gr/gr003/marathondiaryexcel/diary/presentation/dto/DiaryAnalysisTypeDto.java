package kmg.gr.gr003.marathondiaryexcel.diary.presentation.dto;

/**
 * 列で選べる分析の種類 1 件
 *
 * @author KenichiroArai
 *
 * @since 0.2.0
 *
 * @version 0.2.0
 */
public class DiaryAnalysisTypeDto {

    /**
     * キー
     *
     * @since 0.2.0
     */
    private final String key;

    /**
     * 表示名
     *
     * @since 0.2.0
     */
    private final String label;

    /**
     * 詳細（画面の説明に使う）
     *
     * @since 0.2.0
     */
    private final String detail;

    /**
     * 標準のグラフの種類のキー
     *
     * @since 0.2.0
     */
    private final String chartType;

    /**
     * コンストラクタ
     *
     * @since 0.2.0
     *
     * @param key
     *                  キー
     * @param label
     *                  表示名
     * @param detail
     *                  詳細
     * @param chartType
     *                  標準のグラフの種類のキー
     */
    public DiaryAnalysisTypeDto(final String key, final String label, final String detail, final String chartType) {

        this.key = key;
        this.label = label;
        this.detail = detail;
        this.chartType = chartType;

    }

    /**
     * 標準のグラフの種類のキーを返す。
     *
     * @since 0.2.0
     *
     * @return グラフの種類のキー
     */
    public String getChartType() {

        final String result = this.chartType;
        return result;

    }

    /**
     * 詳細を返す。
     *
     * @since 0.2.0
     *
     * @return 詳細
     */
    public String getDetail() {

        final String result = this.detail;
        return result;

    }

    /**
     * キーを返す。
     *
     * @since 0.2.0
     *
     * @return キー
     */
    public String getKey() {

        final String result = this.key;
        return result;

    }

    /**
     * 表示名を返す。
     *
     * @since 0.2.0
     *
     * @return 表示名
     */
    public String getLabel() {

        final String result = this.label;
        return result;

    }

}
