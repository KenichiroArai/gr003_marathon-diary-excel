package kmg.gr.gr003.marathondiaryexcel.diary.domain.logic.impl;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;

import org.springframework.stereotype.Component;

import kmg.gr.gr003.marathondiaryexcel.diary.application.logic.DiaryRecordLoadLogic;
import kmg.gr.gr003.marathondiaryexcel.diary.application.model.DiaryRecordChoiceListModel;
import kmg.gr.gr003.marathondiaryexcel.diary.application.model.DiaryRecordFileModel;
import kmg.gr.gr003.marathondiaryexcel.diary.application.model.DiaryRecordLoadModel;
import kmg.gr.gr003.marathondiaryexcel.diary.application.model.DiaryRecordModel;
import kmg.gr.gr003.marathondiaryexcel.diary.application.model.DiaryTypeErrorModel;
import kmg.gr.gr003.marathondiaryexcel.diary.domain.dto.DiaryRecordChoiceListDto;
import kmg.gr.gr003.marathondiaryexcel.diary.domain.dto.DiaryRecordFileDto;
import kmg.gr.gr003.marathondiaryexcel.diary.domain.dto.DiaryRecordSheetDto;
import kmg.gr.gr003.marathondiaryexcel.diary.domain.logic.DiaryRecordRowMapLogic;
import kmg.gr.gr003.marathondiaryexcel.diary.domain.repository.excel.dao.DiaryExcelDao;
import kmg.gr.gr003.marathondiaryexcel.diary.domain.repository.excel.dao.DiaryRecordExcelDao;
import kmg.gr.gr003.marathondiaryexcel.diary.domain.types.DiarySheetPatternTypes;

/**
 * 日記一覧・分析用に日記 Excel を年月範囲で読むロジックの実装
 * <p>
 * 読んだファイルはパスごとにメモリにだけ保持し、更新日時が変わったファイルだけ読み直す。ファイルは並列に読む。
 * </p>
 *
 * @author KenichiroArai
 *
 * @since 0.2.0
 *
 * @version 0.2.0
 */
@Component
public class DiaryRecordLoadLogicImpl implements DiaryRecordLoadLogic {

    /**
     * ファイル名から年月を取り出す。
     *
     * @since 0.2.0
     *
     * @param fileName
     *                 ファイル名
     *
     * @return 年月。取れないときは {@code null}
     */
    public static YearMonth extractYearMonth(final String fileName) {

        YearMonth result = null;

        final Matcher matcher = DiarySheetPatternTypes.YEAR_MONTH_IN_FILE_NAME.getCompiled().matcher(fileName);

        /* 年月があるか */
        if (!matcher.find()) {

            // 無い場合

            // 年月なしとする
            return result;

        }

        final int year  = Integer.parseInt(matcher.group(1));
        final int month = Integer.parseInt(matcher.group(2));

        /* 月として正しいか */
        if ((month >= 1) && (month <= 12)) {

            // 正しい場合

            // 年月にする
            result = YearMonth.of(year, month);

        }

        return result;

    }

    /**
     * 例外のメッセージを返す。無いときは例外のクラス名とする。
     *
     * @since 0.2.0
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
     * @since 0.2.0
     */
    private final DiaryExcelDao diaryExcelDao;

    /**
     * 日記一覧・分析用の DAO
     *
     * @since 0.2.0
     */
    private final DiaryRecordExcelDao recordExcelDao;

    /**
     * 行の対応付けロジック
     *
     * @since 0.2.0
     */
    private final DiaryRecordRowMapLogic rowMapLogic;

    /**
     * 読み込み結果のキャッシュ（ファイルのパスごと）。メモリにだけ持つ
     *
     * @since 0.2.0
     */
    private final Map<Path, DiaryRecordFileModel> cache;

    /**
     * コンストラクタ
     *
     * @since 0.2.0
     *
     * @param diaryExcelDao
     *                       ファイル一覧の DAO
     * @param recordExcelDao
     *                       日記一覧・分析用の DAO
     * @param rowMapLogic
     *                       行の対応付けロジック
     */
    public DiaryRecordLoadLogicImpl(final DiaryExcelDao diaryExcelDao, final DiaryRecordExcelDao recordExcelDao,
        final DiaryRecordRowMapLogic rowMapLogic) {

        this.diaryExcelDao = diaryExcelDao;
        this.recordExcelDao = recordExcelDao;
        this.rowMapLogic = rowMapLogic;
        this.cache = new ConcurrentHashMap<>();

    }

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
    @Override
    public List<YearMonth> listYearMonths(final Path rootDir) throws IOException {

        final List<Path>      files  = this.diaryExcelDao.listExcelFiles(rootDir);
        final List<YearMonth> result = files.stream()
            .map(file -> DiaryRecordLoadLogicImpl.extractYearMonth(file.getFileName().toString()))
            .filter(Objects::nonNull).distinct().sorted().toList();
        return result;

    }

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
    @Override
    public DiaryRecordLoadModel load(final Path rootDir, final YearMonth from, final YearMonth to) {

        final DiaryRecordLoadModel result;
        final List<Path>           files;

        try {

            files = this.diaryExcelDao.listExcelFiles(rootDir);

        } catch (final IOException e) {

            // 走査に失敗した場合

            // エラーだけ返す
            final DiaryTypeErrorModel error = new DiaryTypeErrorModel(rootDir.toString(),
                DiaryRecordLoadLogicImpl.toMessage(e));
            result = new DiaryRecordLoadModel(0, List.of(), List.of(), List.of(error));
            return result;

        }

        final List<Path> targets = files.stream().filter(file -> {

            final YearMonth yearMonth = DiaryRecordLoadLogicImpl.extractYearMonth(file.getFileName().toString());
            return (yearMonth != null) && !yearMonth.isBefore(from) && !yearMonth.isAfter(to);

        }).toList();

        final List<DiaryRecordFileModel> fileModels = targets.parallelStream()
            .map(file -> this.readFile(rootDir, file))
            .sorted(Comparator.comparing(DiaryRecordFileModel::getYearMonth)
                .thenComparing(DiaryRecordFileModel::getRelativePath))
            .toList();

        final List<DiaryRecordModel>    records = new ArrayList<>();
        final List<DiaryTypeErrorModel> errors  = new ArrayList<>();

        for (final DiaryRecordFileModel fileModel : fileModels) {

            records.addAll(fileModel.getRecords());

            /* 読み込みに失敗したファイルか */
            if (fileModel.getErrorMessage() != null) {

                // 失敗した場合

                // エラーに載せる
                errors.add(new DiaryTypeErrorModel(fileModel.getRelativePath(), fileModel.getErrorMessage()));

            }

        }

        records.sort(Comparator.comparing(DiaryRecordModel::getDate));
        result = new DiaryRecordLoadModel(targets.size(), records, DiaryRecordLoadLogicImpl.mergeChoiceLists(fileModels),
            errors);
        return result;

    }

    /**
     * ファイルごとの「リスト」シートの選択肢を見出しごとにまとめる。新しいファイルの並びを先に置く。
     *
     * @since 0.2.0
     *
     * @param fileModels
     *                   ファイルごとの読み込み結果（古い順）
     *
     * @return 見出しごとの選択肢の一覧
     */
    private static List<DiaryRecordChoiceListModel> mergeChoiceLists(final List<DiaryRecordFileModel> fileModels) {

        final Map<String, Set<String>> merged = new LinkedHashMap<>();

        for (int i = fileModels.size() - 1; i >= 0; i--) {

            for (final DiaryRecordChoiceListModel choiceList : fileModels.get(i).getChoiceLists()) {

                merged.computeIfAbsent(choiceList.getHeader(), header -> new LinkedHashSet<>())
                    .addAll(choiceList.getValues());

            }

        }

        final List<DiaryRecordChoiceListModel> result = new ArrayList<>();

        for (final Map.Entry<String, Set<String>> entry : merged.entrySet()) {

            result.add(new DiaryRecordChoiceListModel(entry.getKey(), new ArrayList<>(entry.getValue())));

        }

        return result;

    }

    /**
     * 1 ファイルを読む。更新日時が変わっていなければキャッシュを返す。
     *
     * @since 0.2.0
     *
     * @param rootDir
     *                ルートディレクトリ
     * @param file
     *                ファイル
     *
     * @return 読み込み結果
     */
    private DiaryRecordFileModel readFile(final Path rootDir, final Path file) {

        DiaryRecordFileModel result;
        final String         relativePath = rootDir.relativize(file).toString().replace('\\', '/');
        final YearMonth      yearMonth    = DiaryRecordLoadLogicImpl.extractYearMonth(file.getFileName().toString());
        final long           lastModifiedMillis;

        try {

            lastModifiedMillis = Files.getLastModifiedTime(file).toMillis();

        } catch (final IOException e) {

            // 更新日時が取れない場合

            // キャッシュせずにエラーを返す
            result = new DiaryRecordFileModel(relativePath, yearMonth, 0L, List.of(), List.of(),
                DiaryRecordLoadLogicImpl.toMessage(e));
            return result;

        }

        final DiaryRecordFileModel cached = this.cache.get(file);

        /* 変わっていないキャッシュがあるか */
        if ((cached != null) && (cached.getLastModifiedMillis() == lastModifiedMillis)) {

            // ある場合

            // キャッシュを返す
            result = cached;
            return result;

        }

        try {

            final DiaryRecordFileDto               fileDto     = this.recordExcelDao.readRecordFile(file);
            final List<DiaryRecordModel>           records     = new ArrayList<>();
            final List<DiaryRecordChoiceListModel> choiceLists = new ArrayList<>();

            for (final DiaryRecordSheetDto sheet : fileDto.getDaySheets()) {

                records.addAll(this.rowMapLogic.toRecords(relativePath, yearMonth, sheet));

            }

            for (final DiaryRecordChoiceListDto choiceList : fileDto.getChoiceLists()) {

                choiceLists.add(choiceList.toModel());

            }

            result = new DiaryRecordFileModel(relativePath, yearMonth, lastModifiedMillis, records, choiceLists, null);

        } catch (final IOException | RuntimeException e) {

            // 読めない場合

            // エラーとして持つ（壊れたファイルを何度も読まないようキャッシュする）
            result = new DiaryRecordFileModel(relativePath, yearMonth, lastModifiedMillis, List.of(), List.of(),
                DiaryRecordLoadLogicImpl.toMessage(e));

        }

        this.cache.put(file, result);
        return result;

    }

}
