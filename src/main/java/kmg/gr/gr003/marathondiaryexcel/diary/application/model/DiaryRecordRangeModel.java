package kmg.gr.gr003.marathondiaryexcel.diary.application.model;

import java.time.YearMonth;

/**
 * 読み込む年月の範囲
 *
 * @author KenichiroArai
 *
 * @since 0.2.0
 *
 * @version 0.2.0
 */
public class DiaryRecordRangeModel {

    /**
     * 開始の年月（含む）。対象のファイルが無いときは {@code null}
     *
     * @since 0.2.0
     */
    private final YearMonth from;

    /**
     * 終了の年月（含む）。対象のファイルが無いときは {@code null}
     *
     * @since 0.2.0
     */
    private final YearMonth to;

    /**
     * コンストラクタ
     *
     * @since 0.2.0
     *
     * @param from
     *             開始の年月
     * @param to
     *             終了の年月
     */
    public DiaryRecordRangeModel(final YearMonth from, final YearMonth to) {

        this.from = from;
        this.to = to;

    }

    /**
     * 開始の年月を返す。
     *
     * @since 0.2.0
     *
     * @return 開始の年月。無いときは {@code null}
     */
    public YearMonth getFrom() {

        final YearMonth result = this.from;
        return result;

    }

    /**
     * 終了の年月を返す。
     *
     * @since 0.2.0
     *
     * @return 終了の年月。無いときは {@code null}
     */
    public YearMonth getTo() {

        final YearMonth result = this.to;
        return result;

    }

    /**
     * 範囲があるか判定する。
     *
     * @since 0.2.0
     *
     * @return 開始と終了があれば true
     */
    public boolean isPresent() {

        final boolean result = (this.from != null) && (this.to != null);
        return result;

    }

}
