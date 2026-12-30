package kmg.gr.gr003.marathondiaryexcel.diary.application.logic;

import java.util.List;

import kmg.gr.gr003.marathondiaryexcel.diary.application.model.DiaryRecordConditionModel;
import kmg.gr.gr003.marathondiaryexcel.diary.application.model.DiaryRecordModel;
import kmg.gr.gr003.marathondiaryexcel.diary.application.types.DiaryRecordColumnTypes;

/**
 * 日記の行を絞り込み、並び替えるロジック
 *
 * @author KenichiroArai
 *
 * @since 0.2.0
 *
 * @version 0.2.0
 */
public interface DiaryRecordFilterLogic {

    /**
     * 列の値を集める。
     *
     * @since 0.2.0
     *
     * @param records
     *                日記の行
     * @param column
     *                列
     *
     * @return 空でない値（重複なし、昇順）
     */
    List<String> collectValues(List<DiaryRecordModel> records, DiaryRecordColumnTypes column);

    /**
     * 条件に合う行を残し、並び替える。
     *
     * @since 0.2.0
     *
     * @param records
     *                  日記の行
     * @param condition
     *                  条件
     *
     * @return 条件に合う行（並び替え済み）
     */
    List<DiaryRecordModel> filter(List<DiaryRecordModel> records, DiaryRecordConditionModel condition);

}
