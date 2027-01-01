package kmg.gr.gr003.marathondiaryexcel.diary.domain.logic.impl;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Component;

import kmg.core.infrastructure.type.KmgString;
import kmg.gr.gr003.marathondiaryexcel.diary.application.logic.DiaryCheckLoadLogic;
import kmg.gr.gr003.marathondiaryexcel.diary.application.model.DiaryCheckFileModel;
import kmg.gr.gr003.marathondiaryexcel.diary.application.model.DiaryCheckLoadModel;
import kmg.gr.gr003.marathondiaryexcel.diary.application.model.DiaryRecordChoiceListModel;
import kmg.gr.gr003.marathondiaryexcel.diary.application.model.DiaryRecordModel;
import kmg.gr.gr003.marathondiaryexcel.diary.application.model.DiaryTypeErrorModel;
import kmg.gr.gr003.marathondiaryexcel.diary.application.types.DiaryRecordColumnTypes;
import kmg.gr.gr003.marathondiaryexcel.diary.domain.dto.DiaryRecordChoiceListDto;
import kmg.gr.gr003.marathondiaryexcel.diary.domain.dto.DiaryRecordFileDto;
import kmg.gr.gr003.marathondiaryexcel.diary.domain.dto.DiaryRecordSheetDto;
import kmg.gr.gr003.marathondiaryexcel.diary.domain.logic.DiaryRecordRowMapLogic;
import kmg.gr.gr003.marathondiaryexcel.diary.domain.repository.excel.dao.DiaryExcelDao;
import kmg.gr.gr003.marathondiaryexcel.diary.domain.repository.excel.dao.DiaryRecordExcelDao;

/**
 * 日記チェック用に全期間の日記 Excel を読むロジックの実装
 * <p>
 * 読んだファイルはパスごとにメモリにだけ保持し、更新日時が変わったファイルだけ読み直す。ファイルは並列に読む。
 * </p>
 *
 * @author KenichiroArai
 *
 * @since 0.3.0
 *
 * @version 0.3.0
 */
@Component
public class DiaryCheckLoadLogicImpl implements DiaryCheckLoadLogic {

    /**
     * 例外のメッセージを返す。無いときは例外のクラス名とする。
     *
     * @since 0.3.0
     *
     * @param exception
     *                  例外
     *
     * @return メッセージ
     */
    private static String toMessage(final Exception exception) {

        final String result;

        /* メッセージがあるか */
        if (exception.getMessage() == null) {

            // 無い場合

            // クラス名にする
            result = exception.getClass().getSimpleName();

        } else {

            // ある場合

            // そのまま使う
            result = exception.getMessage();

        }

        return result;

    }

    /**
     * ファイル一覧の DAO
     *
     * @since 0.3.0
     */
    private final DiaryExcelDao diaryExcelDao;

    /**
     * 日記一覧・分析用の DAO
     *
     * @since 0.3.0
     */
    private final DiaryRecordExcelDao recordExcelDao;

    /**
     * 行の対応付けロジック
     *
     * @since 0.3.0
     */
    private final DiaryRecordRowMapLogic rowMapLogic;

    /**
     * 読み込み結果のキャッシュ（ファイルのパスごと）。メモリにだけ持つ
     *
     * @since 0.3.0
     */
    private final Map<Path, DiaryCheckFileModel> cache;

    /**
     * コンストラクタ
     *
     * @since 0.3.0
     *
     * @param diaryExcelDao
     *                       ファイル一覧の DAO
     * @param recordExcelDao
     *                       日記一覧・分析用の DAO
     * @param rowMapLogic
     *                       行の対応付けロジック
     */
    public DiaryCheckLoadLogicImpl(final DiaryExcelDao diaryExcelDao, final DiaryRecordExcelDao recordExcelDao,
        final DiaryRecordRowMapLogic rowMapLogic) {

        this.diaryExcelDao = diaryExcelDao;
        this.recordExcelDao = recordExcelDao;
        this.rowMapLogic = rowMapLogic;
        this.cache = new ConcurrentHashMap<>();

    }

    /**
     * キャッシュを捨てる。
     *
     * @since 0.3.0
     */
    @Override
    public void clearCache() {

        this.cache.clear();

    }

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
    @Override
    public DiaryCheckLoadModel load(final Path rootDir) {

        final DiaryCheckLoadModel result;
        final List<Path>          files;

        try {

            files = this.diaryExcelDao.listExcelFiles(rootDir);

        } catch (final IOException e) {

            // 走査に失敗した場合

            // エラーだけ返す
            final DiaryTypeErrorModel error = new DiaryTypeErrorModel(rootDir.toString(),
                DiaryCheckLoadLogicImpl.toMessage(e));
            result = new DiaryCheckLoadModel(List.of(), List.of(error), false);
            return result;

        }

        final List<Path> targets = files.stream().filter(file -> DiaryRecordLoadLogicImpl
            .extractYearMonth(file.getFileName().toString()) != null).toList();

        final List<DiaryCheckFileModel> fileModels = targets.parallelStream().map(file -> this.readFile(rootDir, file))
            .sorted(Comparator.comparing(DiaryCheckFileModel::getYearMonth)
                .thenComparing(DiaryCheckFileModel::getRelativePath))
            .toList();

        final List<DiaryTypeErrorModel> errors     = new ArrayList<>();
        boolean                         fromCache  = true;

        for (final DiaryCheckFileModel fileModel : fileModels) {

            /* 読み込みに失敗したファイルか */
            if (fileModel.getErrorMessage() != null) {

                // 失敗した場合

                // エラーに載せる
                errors.add(new DiaryTypeErrorModel(fileModel.getRelativePath(), fileModel.getErrorMessage()));

            }

            /* キャッシュから読んだか */
            if (!fileModel.isFromCache()) {

                // 読み直した場合

                // 全体はキャッシュ返却ではない
                fromCache = false;

            }

        }

        result = new DiaryCheckLoadModel(fileModels, errors, fromCache);
        return result;

    }

    /**
     * 「リスト」シートからカテゴリ列の値を取り出す。
     *
     * @since 0.3.0
     *
     * @param choiceLists
     *                    選択肢の一覧
     *
     * @return カテゴリ。列が無いときは空
     */
    private List<String> extractCategories(final List<DiaryRecordChoiceListDto> choiceLists) {

        final List<String> result = new ArrayList<>();
        final String       label  = DiaryRecordColumnTypes.CATEGORY.getLabel();

        for (final DiaryRecordChoiceListDto choiceList : choiceLists) {

            final DiaryRecordChoiceListModel model = choiceList.toModel();

            /* カテゴリ列か */
            if (KmgString.equals(model.getHeader(), label)) {

                // カテゴリ列の場合

                // 値を集める
                result.addAll(model.getValues());

            }

        }

        return result;

    }

    /**
     * 「リスト」シートにカテゴリ列があるかを返す。
     *
     * @since 0.3.0
     *
     * @param choiceLists
     *                    選択肢の一覧
     *
     * @return あるなら true
     */
    private boolean hasCategoryColumn(final List<DiaryRecordChoiceListDto> choiceLists) {

        boolean      result = false;
        final String label  = DiaryRecordColumnTypes.CATEGORY.getLabel();

        for (final DiaryRecordChoiceListDto choiceList : choiceLists) {

            /* カテゴリ列か */
            if (KmgString.equals(choiceList.getHeader(), label)) {

                // ある場合

                // 見つかった
                result = true;
                return result;

            }

        }

        return result;

    }

    /**
     * 日シートのうちいちばん大きい日を返す。
     *
     * @since 0.3.0
     *
     * @param yearMonth
     *                  年月
     * @param sheets
     *                  日シート
     *
     * @return 日。無いときは 0
     */
    private int resolveMaxDay(final YearMonth yearMonth, final List<DiaryRecordSheetDto> sheets) {

        int result = 0;

        for (final DiaryRecordSheetDto sheet : sheets) {

            final LocalDate date = this.rowMapLogic.resolveDate(yearMonth, sheet.getSheetName());

            /* 日付が作れて、今の最大より大きいか */
            if ((date != null) && (date.getDayOfMonth() > result)) {

                // 大きい場合

                // 最大を更新する
                result = date.getDayOfMonth();

            }

        }

        return result;

    }

    /**
     * 1 ファイルを読む。更新日時が変わっていなければキャッシュを返す。
     *
     * @since 0.3.0
     *
     * @param rootDir
     *                ルートディレクトリ
     * @param file
     *                ファイル
     *
     * @return 読み込み結果
     */
    private DiaryCheckFileModel readFile(final Path rootDir, final Path file) {

        DiaryCheckFileModel result;
        final String        relativePath = rootDir.relativize(file).toString().replace('\\', '/');
        final YearMonth     yearMonth    = DiaryRecordLoadLogicImpl.extractYearMonth(file.getFileName().toString());
        final long          lastModifiedMillis;

        try {

            lastModifiedMillis = Files.getLastModifiedTime(file).toMillis();

        } catch (final IOException e) {

            // 更新日時が取れない場合

            // キャッシュせずにエラーを返す
            result = new DiaryCheckFileModel(relativePath, yearMonth, 0L, List.of(), List.of(), false, 0,
                DiaryCheckLoadLogicImpl.toMessage(e), false);
            return result;

        }

        final DiaryCheckFileModel cached = this.cache.get(file);

        /* 変わっていないキャッシュがあるか */
        if ((cached != null) && (cached.getLastModifiedMillis() == lastModifiedMillis)) {

            // ある場合

            // キャッシュ返却として返す
            result = new DiaryCheckFileModel(cached.getRelativePath(), cached.getYearMonth(),
                cached.getLastModifiedMillis(), cached.getRecords(), cached.getCategories(),
                cached.isCategoryColumnPresent(), cached.getMaxDay(), cached.getErrorMessage(), true);
            return result;

        }

        try {

            final DiaryRecordFileDto       fileDto    = this.recordExcelDao.readRecordFile(file);
            final List<DiaryRecordModel>   records    = new ArrayList<>();
            final List<DiaryRecordSheetDto> daySheets = fileDto.getDaySheets();

            for (final DiaryRecordSheetDto sheet : daySheets) {

                records.addAll(this.rowMapLogic.toRecords(relativePath, yearMonth, sheet));

            }

            result = new DiaryCheckFileModel(relativePath, yearMonth, lastModifiedMillis, records,
                this.extractCategories(fileDto.getChoiceLists()), this.hasCategoryColumn(fileDto.getChoiceLists()),
                this.resolveMaxDay(yearMonth, daySheets), null, false);

        } catch (final IOException | RuntimeException e) {

            // 読めない場合

            // エラーとして持つ（壊れたファイルを何度も読まないようキャッシュする）
            result = new DiaryCheckFileModel(relativePath, yearMonth, lastModifiedMillis, List.of(), List.of(), false, 0,
                DiaryCheckLoadLogicImpl.toMessage(e), false);

        }

        this.cache.put(file, result);
        return result;

    }

}
