package kmg.gr.gr003.marathondiaryexcel.diary.domain.logic.impl;

/**
 * 分析の集計中の 1 区分（件数と時間の合計を足し込む）
 *
 * @author KenichiroArai
 *
 * @since 0.2.0
 *
 * @version 0.2.0
 */
public class DiaryAnalysisBucket {

    /**
     * 区分の名前
     *
     * @since 0.2.0
     */
    private final String label;

    /**
     * 「リスト」シートにある値か。突き合わせないときは {@code null}
     *
     * @since 0.2.0
     */
    private final Boolean inList;

    /**
     * 件数
     *
     * @since 0.2.0
     */
    private long count;

    /**
     * 時間の合計（分）
     *
     * @since 0.2.0
     */
    private long totalMinutes;

    /**
     * コンストラクタ
     *
     * @since 0.2.0
     *
     * @param label
     *               区分の名前
     * @param inList
     *               「リスト」シートにある値か
     */
    public DiaryAnalysisBucket(final String label, final Boolean inList) {

        this.label = label;
        this.inList = inList;

    }

    /**
     * 1 件足す。
     *
     * @since 0.2.0
     *
     * @param minutes
     *                その行の時間（分）
     */
    public void add(final long minutes) {

        this.count++;
        this.totalMinutes += minutes;

    }

    /**
     * 別の区分の件数と時間を足す。
     *
     * @since 0.2.0
     *
     * @param other
     *              別の区分
     */
    public void addAll(final DiaryAnalysisBucket other) {

        this.count += other.count;
        this.totalMinutes += other.totalMinutes;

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
