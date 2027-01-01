package kmg.gr.gr003.marathondiaryexcel.diary.presentation.dto;

/**
 * 日記チェックの年月ごとの不備の件数
 *
 * @author KenichiroArai
 *
 * @since 0.3.0
 *
 * @version 0.3.0
 */
public class DiaryCheckYearMonthCountDto {

    /**
     * 年月（{@code yyyy-MM}）
     *
     * @since 0.3.0
     */
    private final String yearMonth;

    /**
     * 西暦
     *
     * @since 0.3.0
     */
    private final int year;

    /**
     * 不備の件数
     *
     * @since 0.3.0
     */
    private final int count;

    /**
     * コンストラクタ
     *
     * @since 0.3.0
     *
     * @param yearMonth
     *                  年月（{@code yyyy-MM}）
     * @param year
     *                  西暦
     * @param count
     *                  不備の件数
     */
    public DiaryCheckYearMonthCountDto(final String yearMonth, final int year, final int count) {

        this.yearMonth = yearMonth;
        this.year = year;
        this.count = count;

    }

    /**
     * 不備の件数を返す。
     *
     * @since 0.3.0
     *
     * @return 件数
     */
    public int getCount() {

        final int result = this.count;
        return result;

    }

    /**
     * 西暦を返す。
     *
     * @since 0.3.0
     *
     * @return 西暦
     */
    public int getYear() {

        final int result = this.year;
        return result;

    }

    /**
     * 年月を返す。
     *
     * @since 0.3.0
     *
     * @return 年月（{@code yyyy-MM}）
     */
    public String getYearMonth() {

        final String result = this.yearMonth;
        return result;

    }

}
