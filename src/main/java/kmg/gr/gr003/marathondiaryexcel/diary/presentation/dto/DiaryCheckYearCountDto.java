package kmg.gr.gr003.marathondiaryexcel.diary.presentation.dto;

/**
 * 日記チェックの年ごとの不備の件数
 *
 * @author KenichiroArai
 *
 * @since 0.3.0
 *
 * @version 0.3.0
 */
public class DiaryCheckYearCountDto {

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
     * @param year
     *              西暦
     * @param count
     *              不備の件数
     */
    public DiaryCheckYearCountDto(final int year, final int count) {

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

}
