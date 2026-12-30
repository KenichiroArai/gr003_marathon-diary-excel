package kmg.gr.gr003.marathondiaryexcel.diary.domain.dto;

/**
 * 日シートの 1 セルの値
 * <p>
 * 数式セルは計算結果（キャッシュ値）を持つ。数値と文字列のどちらか一方だけを持ち、空のセルは両方 {@code null} とする。
 * </p>
 *
 * @author KenichiroArai
 *
 * @since 0.2.0
 *
 * @version 0.2.0
 */
public class DiaryRecordCellDto {

    /**
     * 数値。時刻・時間は Excel のシリアル値（1 日 = 1.0）
     *
     * @since 0.2.0
     */
    private final Double numericValue;

    /**
     * 文字列（前後の空白を除いたもの）
     *
     * @since 0.2.0
     */
    private final String textValue;

    /**
     * コンストラクタ
     *
     * @since 0.2.0
     *
     * @param numericValue
     *                     数値
     * @param textValue
     *                     文字列
     */
    public DiaryRecordCellDto(final Double numericValue, final String textValue) {

        this.numericValue = numericValue;
        this.textValue = textValue;

    }

    /**
     * 数値を返す。
     *
     * @since 0.2.0
     *
     * @return 数値。無いときは {@code null}
     */
    public Double getNumericValue() {

        final Double result = this.numericValue;
        return result;

    }

    /**
     * 文字列を返す。
     *
     * @since 0.2.0
     *
     * @return 文字列。無いときは {@code null}
     */
    public String getTextValue() {

        final String result = this.textValue;
        return result;

    }

    /**
     * 空のセルか判定する。
     *
     * @since 0.2.0
     *
     * @return 数値も文字列も無いなら true
     */
    public boolean isBlank() {

        final boolean result = (this.numericValue == null) && (this.textValue == null);
        return result;

    }

}
