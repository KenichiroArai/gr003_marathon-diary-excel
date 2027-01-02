# gr003_marathon-diary-excel

マラソン日記 Excel のフォーマットを判別し、最新形式へ揃え、一覧・検索・分析・チェックする Web システムのバックエンド（Java）です。
Spring Boot の REST API が、ローカルのマラソン日記 Excel を判別・バックアップ・書き換えし、日記の行の検索と集計と不足分の確認を返します。本番では画面（mk003）の静的エクスポートを jar に同梱し、1 プロセスで画面と API を配信します。

```text
[本番]  Browser ──> gr003 Spring Boot :8080 ──> static/（mk003 の静的エクスポート）
                                         └──> /api/**（REST API）

[開発]  Browser ──> mk003 Next.js dev :3000 ──(/api/** を転送)──> gr003 Spring Boot :8080
```

## 関連リポジトリ

ローカルでは、次の 3 つを同じフォルダの下に兄弟ディレクトリとして置きます。

| リポジトリ | 役割 |
| --- | --- |
| gr003_marathon-diary-excel（本リポジトリ） | バックエンド（Java 25 / Maven / Spring Boot 4 / Apache POI） |
| [mk003_marathon-diary-excel_web-next](https://github.com/KenichiroArai/mk003_marathon-diary-excel_web-next) | 画面（Next.js + TypeScript） |
| [kb003_marathon-diary-excel_doc](https://github.com/KenichiroArai/kb003_marathon-diary-excel_doc) | 設計書（[バックエンド](https://github.com/KenichiroArai/kb003_marathon-diary-excel_doc/blob/main/docs/design/backend.md)、[画面](https://github.com/KenichiroArai/kb003_marathon-diary-excel_doc/blob/main/docs/design/frontend.md)）、日記 Excel の判別と揃えの仕様、ローカル Excel 用の VBA マクロ |

```text
<作業フォルダ>/
  gr003_marathon-diary-excel/
  mk003_marathon-diary-excel_web-next/
  kb003_marathon-diary-excel_doc/
```

## 必要環境

- JDK 25
- Maven 3.9 以降
- kmg-core / kmg-fund（GitHub Packages から取得するため、`~/.m2/settings.xml` に認証情報が必要です）
- 兄弟ディレクトリの mk003（`mvn package` でビルドして同梱します）
- Node.js は不要です（Maven が `target/frontend-tools/` に Node 26 を取得します）。`npm run dev` を手動で使う場合は、ローカルの Node 26 以降を使います。

## マラソン日記パスの設定（.env）

1. プロジェクト直下の `.env.example` をコピーして `.env` を作ります。
2. `MARATHON_DIARY_ROOT_DIR` に、年フォルダ（`2006年` など）の親ディレクトリを書きます。

```text
MARATHON_DIARY_ROOT_DIR=D:\path\to\マラソン日記
```

- `.env` は Git で管理しません。実際のパスは `.env` にだけ書き、README や `.env.example` には書きません。
- 起動時にカレントディレクトリから親へ `.env` を探し、未設定のキーだけ system property へ載せます。
- 配下を再帰的に走査し、`.xlsx` / `.xlsm` を対象にします（ルートの `管理.xlsx` は除外）。
- 設定値は [`src/main/resources/application.yml`](src/main/resources/application.yml) の `gr003.diary.*`（`root-dir`、`parallelism`）です。日記一覧・分析の設定（既定の月数、ページの件数、集計の上位件数など）は `gr003.diary.record.*` です。

## ビルド

```bash
# mk003 のビルド + テスト（JaCoCo 行・分岐 100% チェック）+ 実行可能 jar の作成
mvn clean package

# mk003 のビルドと同梱を省略してテストのみ実行
mvn test -Dskip.frontend=true
```

- 成果物: `target/gr003_marathon-diary-excel-0.3.0.jar`（実行可能 jar）
- カバレッジレポート: `target/site/jacoco/index.html`（`target/jacoco.exec` は Eclipse のカバレッジ表示と共有できます）

## 起動

### 本番構成（jar）

```bash
java -jar target/gr003_marathon-diary-excel-0.3.0.jar
```

`http://localhost:8080/` を開くと、トップ画面が表示されます。

### 開発構成

1. プロジェクト直下に `.env` を置きます（上記）。
2. Spring Boot を起動します（Eclipse の `launch/` の「marathon-diary-excel（起動）」、または `mvn spring-boot:run -Dskip.frontend=true`）。
3. mk003 で Next.js の開発サーバーを起動します。

   ```bash
   cd ../mk003_marathon-diary-excel_web-next
   npm install
   npm run dev
   ```

4. `http://localhost:3000/` を開きます（画面はホットリロード、`/api/**` は 8080 に転送されます）。

初回の `/api/diary/types` は、Excel の件数によって数十秒かかることがあります。

## エンドポイント

| メソッド | パス | 内容 |
| --- | --- | --- |
| GET | `/api/diary/types` | マラソン日記 Excel のフォーマットタイプ洗い出し（`?refresh=true` で再走査） |
| POST | `/api/diary/format/plan` | 最新タイプへ揃える予定を返す（dry-run。原本は書き換えない） |
| POST | `/api/diary/format/backup` | 揃え前にルート一式をバックアップする |
| POST | `/api/diary/format/apply` | 最新タイプへ Excel を揃えて原本へ適用する |
| GET | `/api/diary/records/meta` | 一覧・分析の列定義、選べる年月、選択肢（「リスト」シート由来）、分析タイプを返す |
| POST | `/api/diary/records/search` | 年月の範囲と条件で日記の行を検索し、ページ単位で返す（原本は書き換えない） |
| POST | `/api/diary/analysis` | 検索条件に列と分析タイプを加えて集計し、グラフの種類と集計表を返す（原本は書き換えない） |
| GET | `/api/diary/check` | 全期間の日記 Excel の不足と不整合を返す（`?refresh=true` で再読込。年・年月・種類の件数を返し、`year`・`yearMonth`・`issueType` で絞る。種類の選択肢は今の年・年月にあるものだけ。`keyword` で一覧を検索し、`page`・`pageSize` でページ。原本は書き換えない） |

揃えは原本への直接の書き込みのため、手順上のバックアップが必須です。判別のルール、基準ファイル（`baseline`）の決め方、応答の見方は kb003 の [docs/diary-format-spec.md](https://github.com/KenichiroArai/kb003_marathon-diary-excel_doc/blob/main/docs/diary-format-spec.md) を参照してください。

一覧と分析は、年月の指定が無いときは最新の 1 か月分を読みます。読み込んだ内容はファイルごとにメモリへキャッシュし（ファイルには書き出しません）、更新日時が変わったファイルだけ読み直します。列、データ型、「リスト」シートの扱い、分析タイプとグラフの対応は kb003 の [docs/diary-record-spec.md](https://github.com/KenichiroArai/kb003_marathon-diary-excel_doc/blob/main/docs/diary-record-spec.md) を参照してください。

日記チェックは年月を限定せず、ファイル名に年月がある日記 Excel をすべて読みます。判定の規則は kb003 の [docs/diary-check-spec.md](https://github.com/KenichiroArai/kb003_marathon-diary-excel_doc/blob/main/docs/diary-check-spec.md) を参照してください。

## Eclipse

Java 25 に対応した Eclipse（2025-09 以降、m2e を含む「Eclipse IDE for Java Developers」など）と JDK 25 が必要です。JDK 25 は「設定」→「Java」→「インストール済みの JRE」に登録し、「実行環境」の `JavaSE-25` に割り当ててください。

1. 「ファイル」→「インポート」→「Maven」→「既存 Maven プロジェクト」でリポジトリのルート（`pom.xml`）を選びます。
2. 読み込み後にエラーが出る場合は、プロジェクトを右クリック →「Maven」→「プロジェクトの更新」を実行します。`pom.xml` を変更したときも同じです。

リポジトリには Eclipse の設定（`.project`、`.classpath`、`.settings/`）を含めています。内容は m2e が `pom.xml` から生成する標準の構成で、PC 固有の絶対パスは含みません。

[`launch/`](launch/) に実行の構成を置いています。

| 実行の構成 | 内容 |
| --- | --- |
| marathon-diary-excel（起動） | Spring Boot の起動（デバッグのお気に入り）。作業ディレクトリはプロジェクト直下 |
| marathon-diary-excel（mvn clean package） | mk003 のビルド、テスト（JaCoCo 100% チェック）、実行可能 jar の作成 |

- 初回は「marathon-diary-excel（mvn clean package）」を実行し、画面のビルド結果を `target/classes/static` に配置します（Eclipse の自動ビルドでは npm は実行されません）。
- 実行の構成にローカルのパスやシークレットを書かないでください（`.env` を使います）。

## ディレクトリ構成

```text
pom.xml
.env.example
launch/                                   # Eclipse の実行の構成
src/main/java/kmg/gr/gr003/marathondiaryexcel/
  MarathonDiaryExcelApplication.java
  diary/                                  # 日記の Excel 全般（タイプ洗い出し、最新タイプへの揃え、一覧・検索、分析、チェック）
  infrastructure/                         # 共通（.env の読み込み、メッセージ）
src/main/resources/
  application.yml
  messages.properties
  messages-log.properties
  logback-spring.xml
src/test/java/kmg/gr/gr003/marathondiaryexcel/ # main と同じ構成
```

作業のルールは [AGENTS.md](AGENTS.md) を参照してください。

## ライセンス

[MIT License](./LICENSE)
