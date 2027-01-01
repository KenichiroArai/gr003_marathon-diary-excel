package kmg.gr.gr003.marathondiaryexcel.diary.application.logic;

import java.nio.file.Path;

import kmg.gr.gr003.marathondiaryexcel.diary.application.model.DiaryCheckLoadModel;

/**
 * 日記チェック用に全期間の日記 Excel を読むロジック
 * <p>
 * 読んだファイルはメモリにだけ保持し、更新日時が変わったファイルだけ読み直す。
 * </p>
 *
 * @author KenichiroArai
 *
 * @since 0.3.0
 *
 * @version 0.3.0
 */
public interface DiaryCheckLoadLogic {

    /**
     * キャッシュを捨てる。
     *
     * @since 0.3.0
     */
    void clearCache();

    /**
     * ファイル名に年月がある日記 Excel をすべて読む。
     *
     * @since 0.3.0
     *
     * @param rootDir
     *                ルートディレクトリ
     *
     * @return 読み込み結果
     */
    DiaryCheckLoadModel load(Path rootDir);

}
