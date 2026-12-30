package kmg.gr.gr003.marathondiaryexcel.diary.presentation.dto;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * 日記分析のリクエスト
 * <p>
 * 条件は日記一覧の検索条件と同じ形とし、ページの指定は使わない。
 * </p>
 *
 * @author KenichiroArai
 *
 * @since 0.2.0
 *
 * @version 0.2.0
 */
public class DiaryAnalysisRequest {

    /**
     * 条件
     *
     * @since 0.2.0
     */
    private final DiaryRecordSearchRequest condition;

    /**
     * 列のキー
     *
     * @since 0.2.0
     */
    private final String columnKey;

    /**
     * 分析の種類のキー
     *
     * @since 0.2.0
     */
    private final String analysisTypeKey;

    /**
     * 推移の粒度のキー
     *
     * @since 0.2.0
     */
    private final String granularityKey;

    /**
     * コンストラクタ
     *
     * @since 0.2.0
     *
     * @param condition
     *                        条件。無いときは条件なしとする
     * @param columnKey
     *                        列のキー
     * @param analysisTypeKey
     *                        分析の種類のキー
     * @param granularityKey
     *                        推移の粒度のキー
     */
    @JsonCreator
    public DiaryAnalysisRequest(@JsonProperty("condition") final DiaryRecordSearchRequest condition,
        @JsonProperty("columnKey") final String columnKey,
        @JsonProperty("analysisTypeKey") final String analysisTypeKey,
        @JsonProperty("granularityKey") final String granularityKey) {

        /* 条件が無いか */
        if (condition == null) {

            // 無い場合

            // 条件なしにする
            this.condition = new DiaryRecordSearchRequest(null, null, null, null, null, null, null, null, null, null,
                null, null);

        } else {

            // ある場合

            // そのまま持つ
            this.condition = condition;

        }

        this.columnKey = columnKey;
        this.analysisTypeKey = analysisTypeKey;
        this.granularityKey = granularityKey;

    }

    /**
     * 分析の種類のキーを返す。
     *
     * @since 0.2.0
     *
     * @return 分析の種類のキー
     */
    public String getAnalysisTypeKey() {

        final String result = this.analysisTypeKey;
        return result;

    }

    /**
     * 列のキーを返す。
     *
     * @since 0.2.0
     *
     * @return 列のキー
     */
    public String getColumnKey() {

        final String result = this.columnKey;
        return result;

    }

    /**
     * 条件を返す。
     *
     * @since 0.2.0
     *
     * @return 条件
     */
    public DiaryRecordSearchRequest getCondition() {

        final DiaryRecordSearchRequest result = this.condition;
        return result;

    }

    /**
     * 推移の粒度のキーを返す。
     *
     * @since 0.2.0
     *
     * @return 粒度のキー
     */
    public String getGranularityKey() {

        final String result = this.granularityKey;
        return result;

    }

}
