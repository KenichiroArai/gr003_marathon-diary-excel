package kmg.gr.gr003.marathondiaryexcel.diary.application.logic;

import java.io.IOException;
import java.nio.file.Path;
import java.time.YearMonth;
import java.util.List;

import kmg.gr.gr003.marathondiaryexcel.diary.application.model.DiaryRecordLoadModel;

/**
 * 日記一覧・分析用に日記 Excel を年月範囲で読むロジック
 * <p>
 * 読んだファイルはメモリにだけ保持し、更新日時が変わったファイルだけ読み直す。
 * </p>
 *
 * @author KenichiroArai
 *
 * @since 0.2.0
 *
 * @version 0.2.0
 */
public interface DiaryRecordLoadLogic {

    /**
     * ルート配下の日記 Excel のファイル名にある年月を返す。
     *
     * @since 0.2.0
     *
     * @param rootDir
     *                ルートディレクトリ
     *
     * @return 年月（重複なし、昇順）
     *
     * @throws IOException
     *                     ルートの走査に失敗した場合
     */
    List<YearMonth> listYearMonths(Path rootDir) throws IOException;

    /**
     * 年月範囲の日記 Excel を読む。
     *
     * @since 0.2.0
     *
     * @param rootDir
     *                ルートディレクトリ
     * @param from
     *                開始の年月（含む）
     * @param to
     *                終了の年月（含む）
     *
     * @return 読み込み結果
     */
    DiaryRecordLoadModel load(Path rootDir, YearMonth from, YearMonth to);

}
