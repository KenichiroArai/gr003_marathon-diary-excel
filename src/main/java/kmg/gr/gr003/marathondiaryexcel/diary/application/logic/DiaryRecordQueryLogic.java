package kmg.gr.gr003.marathondiaryexcel.diary.application.logic;

import java.io.IOException;
import java.nio.file.Path;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import org.springframework.stereotype.Component;

import kmg.core.infrastructure.type.KmgString;
import kmg.gr.gr003.marathondiaryexcel.diary.application.model.DiaryRecordChoiceListModel;
import kmg.gr.gr003.marathondiaryexcel.diary.application.model.DiaryRecordConditionModel;
import kmg.gr.gr003.marathondiaryexcel.diary.application.model.DiaryRecordLoadModel;
import kmg.gr.gr003.marathondiaryexcel.diary.application.model.DiaryRecordModel;
import kmg.gr.gr003.marathondiaryexcel.diary.application.model.DiaryRecordQueryModel;
import kmg.gr.gr003.marathondiaryexcel.diary.application.model.DiaryRecordRangeModel;
import kmg.gr.gr003.marathondiaryexcel.diary.application.model.DiaryTypeErrorModel;
import kmg.gr.gr003.marathondiaryexcel.diary.application.types.DiaryRecordColumnTypes;
import kmg.gr.gr003.marathondiaryexcel.diary.presentation.dto.DiaryRecordSearchRequest;
import kmg.gr.gr003.marathondiaryexcel.diary.presentation.dto.DiaryTypeErrorDto;
import kmg.gr.gr003.marathondiaryexcel.diary.presentation.model.DiaryPropertiesModel;

/**
 * 条件で日記の行を取り出すロジック（日記一覧と日記分析で共通）
 * <p>
 * 年月範囲を決めてファイルを読み、絞り込みと並び替えをする。
 * </p>
 *
 * @author KenichiroArai
 *
 * @since 0.2.0
 *
 * @version 0.2.0
 */
@Component
public class DiaryRecordQueryLogic {

    /**
     * ルートディレクトリが未設定のときのメッセージ
     *
     * @since 0.2.0
     */
    private static final String ROOT_DIR_NOT_SET = "MARATHON_DIARY_ROOT_DIR が未設定です"; //$NON-NLS-1$

    /**
     * 列の見出しと同じ見出しの「リスト」シートの値を返す。
     *
     * @since 0.2.0
     *
     * @param choiceLists
     *                    「リスト」シートの選択肢の一覧
     * @param column
     *                    列
     *
     * @return 値。同じ見出しが無いときは空
     */
    public static List<String> findListValues(final List<DiaryRecordChoiceListModel> choiceLists,
        final DiaryRecordColumnTypes column) {

        final List<String> result
            = choiceLists.stream().filter(choiceList -> Objects.equals(choiceList.getHeader(), column.getLabel()))
                .findFirst().map(DiaryRecordChoiceListModel::getValues).orElse(List.of());
        return result;

    }

    /**
     * エラーをレスポンス用に変換する。
     *
     * @since 0.2.0
     *
     * @param errors
     *               エラー
     *
     * @return レスポンス用のエラー
     */
    public static List<DiaryTypeErrorDto> toErrorDtos(final List<DiaryTypeErrorModel> errors) {

        final List<DiaryTypeErrorDto> result = new ArrayList<>();

        for (final DiaryTypeErrorModel error : errors) {

            result.add(new DiaryTypeErrorDto(error.getPath(), error.getMessage(), error.getSheetNames()));

        }

        return result;

    }

    /**
     * 年月をレスポンス用の文字列にする。
     *
     * @since 0.2.0
     *
     * @param yearMonth
     *                  年月
     *
     * @return yyyy-MM。無いときは空文字
     */
    public static String toYearMonthText(final YearMonth yearMonth) {

        final String result;

        /* 年月が無いか */
        if (yearMonth == null) {

            // 無い場合

            // 空文字にする
            result = KmgString.EMPTY;

        } else {

            // ある場合

            // yyyy-MM にする
            result = yearMonth.toString();

        }

        return result;

    }

    /**
     * マラソン日記の設定
     *
     * @since 0.2.0
     */
    private final DiaryPropertiesModel properties;

    /**
     * 読み込みロジック
     *
     * @since 0.2.0
     */
    private final DiaryRecordLoadLogic loadLogic;

    /**
     * 絞り込みロジック
     *
     * @since 0.2.0
     */
    private final DiaryRecordFilterLogic filterLogic;

    /**
     * リクエストを条件にするロジック
     *
     * @since 0.2.0
     */
    private final DiaryRecordRequestLogic requestLogic;

    /**
     * コンストラクタ
     *
     * @since 0.2.0
     *
     * @param properties
     *                     マラソン日記の設定
     * @param loadLogic
     *                     読み込みロジック
     * @param filterLogic
     *                     絞り込みロジック
     * @param requestLogic
     *                     リクエストを条件にするロジック
     */
    public DiaryRecordQueryLogic(final DiaryPropertiesModel properties, final DiaryRecordLoadLogic loadLogic,
        final DiaryRecordFilterLogic filterLogic, final DiaryRecordRequestLogic requestLogic) {

        this.properties = properties;
        this.loadLogic = loadLogic;
        this.filterLogic = filterLogic;
        this.requestLogic = requestLogic;

    }

    /**
     * 条件で日記の行を取り出す。
     *
     * @since 0.2.0
     *
     * @param request
     *                条件
     *
     * @return 結果
     */
    public DiaryRecordQueryModel query(final DiaryRecordSearchRequest request) {

        final DiaryRecordQueryModel result;
        final Path                  rootDir = this.properties.getRootDir();

        /* ルートディレクトリが未設定か */
        if (rootDir == null) {

            // 未設定の場合

            // エラーだけ返す
            result = new DiaryRecordQueryModel(List.of(), new DiaryRecordRangeModel(null, null), 0, List.of(),
                List.of(), List.of(), List.of(new DiaryTypeErrorModel("", DiaryRecordQueryLogic.ROOT_DIR_NOT_SET))); //$NON-NLS-1$
            return result;

        }

        final List<YearMonth> yearMonths;

        try {

            yearMonths = this.loadLogic.listYearMonths(rootDir);

        } catch (final IOException e) {

            // 走査に失敗した場合

            // エラーだけ返す
            final String message = Objects.requireNonNullElse(e.getMessage(), e.getClass().getSimpleName());
            result = new DiaryRecordQueryModel(List.of(), new DiaryRecordRangeModel(null, null), 0, List.of(),
                List.of(), List.of(), List.of(new DiaryTypeErrorModel(rootDir.toString(), message)));
            return result;

        }

        final DiaryRecordRangeModel range
            = this.requestLogic.resolveRange(yearMonths, request.getFromYearMonth(), request.getToYearMonth());

        /* 範囲が無いか */
        if (!range.isPresent()) {

            // 無い場合（ファイルが無い）

            // 空の結果を返す
            result = new DiaryRecordQueryModel(yearMonths, range, 0, List.of(), List.of(), List.of(), List.of());
            return result;

        }

        final DiaryRecordLoadModel      load      = this.loadLogic.load(rootDir, range.getFrom(), range.getTo());
        final DiaryRecordConditionModel condition = this.requestLogic.toCondition(request);
        final List<DiaryRecordModel>    matched   = this.filterLogic.filter(load.getRecords(), condition);
        result = new DiaryRecordQueryModel(yearMonths, range, load.getFileCount(), load.getRecords(), matched,
            load.getChoiceLists(), load.getErrors());
        return result;

    }

}
