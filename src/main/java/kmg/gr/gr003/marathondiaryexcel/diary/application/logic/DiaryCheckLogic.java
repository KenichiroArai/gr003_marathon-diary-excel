package kmg.gr.gr003.marathondiaryexcel.diary.application.logic;

import kmg.gr.gr003.marathondiaryexcel.diary.application.model.DiaryCheckLoadModel;
import kmg.gr.gr003.marathondiaryexcel.diary.application.model.DiaryCheckResultModel;

/**
 * 日記チェックの判定ロジック
 *
 * @author KenichiroArai
 *
 * @since 0.3.0
 *
 * @version 0.3.0
 */
public interface DiaryCheckLogic {

    /**
     * 読み込んだ日記を判定する。
     *
     * @since 0.3.0
     *
     * @param load
     *             読み込み結果
     *
     * @return 判定結果
     */
    DiaryCheckResultModel check(DiaryCheckLoadModel load);

}
