package kmg.gr.gr003.marathondiaryexcel.diary.application.model;

/**
 * 分析の設定
 *
 * @author KenichiroArai
 *
 * @since 0.2.0
 *
 * @version 0.2.0
 */
public class DiaryAnalysisSettingsModel {

    /**
     * 頻度・話題で出す上位件数（残りは「その他」にまとめる）
     *
     * @since 0.2.0
     */
    private final int frequencyTopN;

    /**
     * 円グラフにする最大の区分数
     *
     * @since 0.2.0
     */
    private final int pieMaxSlices;

    /**
     * ヒストグラムの区間数
     *
     * @since 0.2.0
     */
    private final int histogramBinCount;

    /**
     * 話題を取り出す区切り文字
     *
     * @since 0.2.0
     */
    private final String topicDelimiter;

    /**
     * コンストラクタ
     *
     * @since 0.2.0
     *
     * @param frequencyTopN
     *                          頻度・話題で出す上位件数
     * @param pieMaxSlices
     *                          円グラフにする最大の区分数
     * @param histogramBinCount
     *                          ヒストグラムの区間数
     * @param topicDelimiter
     *                          話題を取り出す区切り文字
     */
    public DiaryAnalysisSettingsModel(final int frequencyTopN, final int pieMaxSlices, final int histogramBinCount,
        final String topicDelimiter) {

        this.frequencyTopN = frequencyTopN;
        this.pieMaxSlices = pieMaxSlices;
        this.histogramBinCount = histogramBinCount;
        this.topicDelimiter = topicDelimiter;

    }

    /**
     * 頻度・話題で出す上位件数を返す。
     *
     * @since 0.2.0
     *
     * @return 上位件数
     */
    public int getFrequencyTopN() {

        final int result = this.frequencyTopN;
        return result;

    }

    /**
     * ヒストグラムの区間数を返す。
     *
     * @since 0.2.0
     *
     * @return 区間数
     */
    public int getHistogramBinCount() {

        final int result = this.histogramBinCount;
        return result;

    }

    /**
     * 円グラフにする最大の区分数を返す。
     *
     * @since 0.2.0
     *
     * @return 最大の区分数
     */
    public int getPieMaxSlices() {

        final int result = this.pieMaxSlices;
        return result;

    }

    /**
     * 話題を取り出す区切り文字を返す。
     *
     * @since 0.2.0
     *
     * @return 区切り文字
     */
    public String getTopicDelimiter() {

        final String result = this.topicDelimiter;
        return result;

    }

}
