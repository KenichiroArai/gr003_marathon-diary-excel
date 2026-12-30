package kmg.gr.gr003.marathondiaryexcel.diary.domain.repository.excel.dao;

import java.io.IOException;
import java.nio.file.Path;

import kmg.gr.gr003.marathondiaryexcel.diary.domain.dto.DiaryRecordFileDto;

/**
 * 日記一覧・分析用に日記 Excel の値を読む DAO
 *
 * @author KenichiroArai
 *
 * @since 0.2.0
 *
 * @version 0.2.0
 */
public interface DiaryRecordExcelDao {

    /**
     * 日シートの見出しと空でない行、「リスト」シートの列ごとの値を読む。原本は書き換えない。
     *
     * @since 0.2.0
     *
     * @param file
     *             Excel ファイル
     *
     * @return 値
     *
     * @throws IOException
     *                     読み込みに失敗した場合
     */
    DiaryRecordFileDto readRecordFile(Path file) throws IOException;

}
