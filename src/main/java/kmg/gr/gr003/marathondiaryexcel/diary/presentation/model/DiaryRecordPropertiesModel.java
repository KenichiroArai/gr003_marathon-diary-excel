package kmg.gr.gr003.marathondiaryexcel.diary.presentation.model;

import org.springframework.boot.context.properties.ConfigurationProperties;

import kmg.core.infrastructure.type.KmgString;

/**
 * 日記一覧・分析の設定
 * <p>
 * application.yml の {@code gr003.diary.record.*} を受け取る。数値は 1 未満のとき 1 に寄せる。
 * </p>
 *
 * @author KenichiroArai
 *
 * @since 0.2.0
 *
 * @version 0.2.0
 */
@ConfigurationProperties(prefix = "gr003.diary.record")
public class DiaryRecordPropertiesModel {

    /**
     * 作業名の区切り文字の既定値（全角スペース）
     *
     * @since 0.2.0
     */
    private static final String DEFAULT_TOPIC_DELIMITER = "　"; //$NON-NLS-1$

    /**
     * 年月の指定が無いときに読む月数
     *
     * @since 0.2.0
     */
    private final int defaultMonthCount;

    /**
     * 1 回に読める最大の月数
     *
     * @since 0.2.0
     */
    private final int maxMonthCount;

    /**
     * 一覧の 1 ページの既定件数
     *
     * @since 0.2.0
     */
    private final int pageSize;

    /**
     * 一覧の 1 ページの上限件数
     *
     * @since 0.2.0
     */
    private final int maxPageSize;

    /**
     * 値ごと・作業名ごとの集計で表に出す上位件数
     *
     * @since 0.2.0
     */
    private final int frequencyTopN;

    /**
     * 円グラフにする最大の項目数
     *
     * @since 0.2.0
     */
    private final int pieMaxSlices;

    /**
     * 分布の階級数
     *
     * @since 0.2.0
     */
    private final int histogramBinCount;

    /**
     * 作業名の区切り文字
     *
     * @since 0.2.0
     */
    private final String topicDelimiter;

    /**
     * コンストラクタ
     *
     * @since 0.2.0
     *
     * @param defaultMonthCount
     *                          年月の指定が無いときに読む月数
     * @param maxMonthCount
     *                          1 回に読める最大の月数
     * @param pageSize
     *                          一覧の 1 ページの既定件数
     * @param maxPageSize
     *                          一覧の 1 ページの上限件数
     * @param frequencyTopN
     *                          上位件数
     * @param pieMaxSlices
     *                          円グラフにする最大の項目数
     * @param histogramBinCount
     *                          分布の階級数
     * @param topicDelimiter
     *                          作業名の区切り文字（空のときは全角スペース）
     */
    public DiaryRecordPropertiesModel(final int defaultMonthCount, final int maxMonthCount, final int pageSize,
        final int maxPageSize, final int frequencyTopN, final int pieMaxSlices, final int histogramBinCount,
        final String topicDelimiter) {

        this.defaultMonthCount = Math.max(1, defaultMonthCount);
        this.maxMonthCount = Math.max(this.defaultMonthCount, maxMonthCount);
        this.pageSize = Math.max(1, pageSize);
        this.maxPageSize = Math.max(this.pageSize, maxPageSize);
        this.frequencyTopN = Math.max(1, frequencyTopN);
        this.pieMaxSlices = Math.max(1, pieMaxSlices);
        this.histogramBinCount = Math.max(1, histogramBinCount);

        /* 区切り文字が空か */
        if (KmgString.isEmpty(topicDelimiter)) {

            // 空の場合

            // 全角スペースにする
            this.topicDelimiter = DiaryRecordPropertiesModel.DEFAULT_TOPIC_DELIMITER;

        } else {

            // 値がある場合

            // そのまま使う
            this.topicDelimiter = topicDelimiter;

        }

    }

    /**
     * 年月の指定が無いときに読む月数を返す。
     *
     * @since 0.2.0
     *
     * @return 月数（1 以上）
     */
    public int getDefaultMonthCount() {

        final int result = this.defaultMonthCount;
        return result;

    }

    /**
     * 上位件数を返す。
     *
     * @since 0.2.0
     *
     * @return 上位件数（1 以上）
     */
    public int getFrequencyTopN() {

        final int result = this.frequencyTopN;
        return result;

    }

    /**
     * 分布の階級数を返す。
     *
     * @since 0.2.0
     *
     * @return 階級数（1 以上）
     */
    public int getHistogramBinCount() {

        final int result = this.histogramBinCount;
        return result;

    }

    /**
     * 1 回に読める最大の月数を返す。
     *
     * @since 0.2.0
     *
     * @return 月数（既定の月数以上）
     */
    public int getMaxMonthCount() {

        final int result = this.maxMonthCount;
        return result;

    }

    /**
     * 一覧の 1 ページの上限件数を返す。
     *
     * @since 0.2.0
     *
     * @return 上限件数（既定件数以上）
     */
    public int getMaxPageSize() {

        final int result = this.maxPageSize;
        return result;

    }

    /**
     * 一覧の 1 ページの既定件数を返す。
     *
     * @since 0.2.0
     *
     * @return 既定件数（1 以上）
     */
    public int getPageSize() {

        final int result = this.pageSize;
        return result;

    }

    /**
     * 円グラフにする最大の項目数を返す。
     *
     * @since 0.2.0
     *
     * @return 項目数（1 以上）
     */
    public int getPieMaxSlices() {

        final int result = this.pieMaxSlices;
        return result;

    }

    /**
     * 作業名の区切り文字を返す。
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
