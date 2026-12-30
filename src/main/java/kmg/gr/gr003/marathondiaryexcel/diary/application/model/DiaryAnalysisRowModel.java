package kmg.gr.gr003.marathondiaryexcel.diary.application.model;

/**
 * 分析の集計表の 1 行
 *
 * @author KenichiroArai
 *
 * @since 0.2.0
 *
 * @version 0.2.0
 */
public class DiaryAnalysisRowModel {

    /**
     * 区分の名前（値、期間、区間など）
     *
     * @since 0.2.0
     */
    private final String label;

    /**
     * 件数
     *
     * @since 0.2.0
     */
    private final long count;

    /**
     * 時間の合計（分）
     *
     * @since 0.2.0
     */
    private final long totalMinutes;

    /**
     * 件数の割合（0〜1）
     *
     * @since 0.2.0
     */
    private final double ratio;

    /**
     * 「リスト」シートにある値か。リストと突き合わせない分析では {@code null}
     *
     * @since 0.2.0
     */
    private final Boolean inList;

    /**
     * コンストラクタ
     *
     * @since 0.2.0
     *
     * @param label
     *                     区分の名前
     * @param count
     *                     件数
     * @param totalMinutes
     *                     時間の合計（分）
     * @param ratio
     *                     件数の割合（0〜1）
     * @param inList
     *                     「リスト」シートにある値か
     */
    public DiaryAnalysisRowModel(final String label, final long count, final long totalMinutes, final double ratio,
        final Boolean inList) {

        this.label = label;
        this.count = count;
        this.totalMinutes = totalMinutes;
        this.ratio = ratio;
        this.inList = inList;

    }

    /**
     * 件数を返す。
     *
     * @since 0.2.0
     *
     * @return 件数
     */
    public long getCount() {

        final long result = this.count;
        return result;

    }

    /**
     * 「リスト」シートにある値かを返す。
     *
     * @since 0.2.0
     *
     * @return リストにあれば true、無ければ false、突き合わせないときは {@code null}
     */
    public Boolean getInList() {

        final Boolean result = this.inList;
        return result;

    }

    /**
     * 区分の名前を返す。
     *
     * @since 0.2.0
     *
     * @return 区分の名前
     */
    public String getLabel() {

        final String result = this.label;
        return result;

    }

    /**
     * 件数の割合を返す。
     *
     * @since 0.2.0
     *
     * @return 割合（0〜1）
     */
    public double getRatio() {

        final double result = this.ratio;
        return result;

    }

    /**
     * 時間の合計を返す。
     *
     * @since 0.2.0
     *
     * @return 時間の合計（分）
     */
    public long getTotalMinutes() {

        final long result = this.totalMinutes;
        return result;

    }

}
