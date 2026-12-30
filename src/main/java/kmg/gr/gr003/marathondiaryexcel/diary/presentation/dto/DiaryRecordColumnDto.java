package kmg.gr.gr003.marathondiaryexcel.diary.presentation.dto;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 日記一覧・分析で扱う列 1 件
 *
 * @author KenichiroArai
 *
 * @since 0.2.0
 *
 * @version 0.2.0
 */
public class DiaryRecordColumnDto {

    /**
     * キー
     *
     * @since 0.2.0
     */
    private final String key;

    /**
     * 見出し名
     *
     * @since 0.2.0
     */
    private final String label;

    /**
     * データ型のキー
     *
     * @since 0.2.0
     */
    private final String dataType;

    /**
     * キーワード検索の対象か
     *
     * @since 0.2.0
     */
    private final boolean keywordTarget;

    /**
     * 選択肢の出どころのキー（List: 「リスト」シート、Data: データの値、None: 選択肢なし）
     *
     * @since 0.2.0
     */
    private final String choiceSource;

    /**
     * 選択肢
     *
     * @since 0.2.0
     */
    private final List<String> choices;

    /**
     * 選べる分析の種類
     *
     * @since 0.2.0
     */
    private final List<DiaryAnalysisTypeDto> analysisTypes;

    /**
     * コンストラクタ
     *
     * @since 0.2.0
     *
     * @param key
     *                      キー
     * @param label
     *                      見出し名
     * @param dataType
     *                      データ型のキー
     * @param keywordTarget
     *                      キーワード検索の対象か
     * @param choiceSource
     *                      選択肢の出どころのキー
     * @param choices
     *                      選択肢
     * @param analysisTypes
     *                      選べる分析の種類
     */
    public DiaryRecordColumnDto(final String key, final String label, final String dataType,
        final boolean keywordTarget, final String choiceSource, final List<String> choices,
        final List<DiaryAnalysisTypeDto> analysisTypes) {

        this.key = key;
        this.label = label;
        this.dataType = dataType;
        this.keywordTarget = keywordTarget;
        this.choiceSource = choiceSource;
        this.choices = new ArrayList<>(choices);
        this.analysisTypes = new ArrayList<>(analysisTypes);

    }

    /**
     * 選べる分析の種類を返す。
     *
     * @since 0.2.0
     *
     * @return 分析の種類
     */
    public List<DiaryAnalysisTypeDto> getAnalysisTypes() {

        final List<DiaryAnalysisTypeDto> result = Collections.unmodifiableList(this.analysisTypes);
        return result;

    }

    /**
     * 選択肢を返す。
     *
     * @since 0.2.0
     *
     * @return 選択肢
     */
    public List<String> getChoices() {

        final List<String> result = Collections.unmodifiableList(this.choices);
        return result;

    }

    /**
     * 選択肢の出どころのキーを返す。
     *
     * @since 0.2.0
     *
     * @return 選択肢の出どころのキー
     */
    public String getChoiceSource() {

        final String result = this.choiceSource;
        return result;

    }

    /**
     * データ型のキーを返す。
     *
     * @since 0.2.0
     *
     * @return データ型のキー
     */
    public String getDataType() {

        final String result = this.dataType;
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
     * 見出し名を返す。
     *
     * @since 0.2.0
     *
     * @return 見出し名
     */
    public String getLabel() {

        final String result = this.label;
        return result;

    }

    /**
     * キーワード検索の対象かを返す。
     *
     * @since 0.2.0
     *
     * @return 対象なら true
     */
    public boolean isKeywordTarget() {

        final boolean result = this.keywordTarget;
        return result;

    }

}
