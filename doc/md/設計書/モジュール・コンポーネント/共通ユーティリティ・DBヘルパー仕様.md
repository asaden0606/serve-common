# `serve-common-core` 共通ユーティリティ・DBヘルパー仕様

- **最終更新**: 2026-12-29
- **対象モジュール**: `serve-common-core`（パッケージルート: `net.funbari.common.*`）
- **関連設計書**:
  - `serve-common-doma` 詳細: [認証・掲示板・ニュース基盤仕様.md](./認証・掲示板・ニュース基盤仕様.md)
  - `serve-common-api` 詳細: [共通API基盤・フィルター仕様.md](./共通API基盤・フィルター仕様.md)

Doma・Jakarta REST 非依存の汎用ユーティリティ、例外基盤、DB/HTML ヘルパー、外部 I/O（HTTP / Mail / CSV / Excel）を提供する。

---

## 1. 定数・例外基盤 (`constant`, `exceptions`)

| クラス / インタフェース | 主なメンバー・仕様 |
| :--- | :--- |
| `ErrorCode` | `val code: String`, `val message: String` を持つエラーコードインタフェース |
| `CommonErrors` | `ErrorCode` 実装の `enum`。`PARAMETER`, `FORMAT`, `CHECK`, `DIFFERENT_COUNT`, `DUPLICATE_DATA`, `OBJECT_NOT_FOUND`, `ALREADY_LOGOUT`, `EXPIRE_DATE`, `OVER_LOGIN_COUNT`, `INVALIDATE_KEY`, `INVALID_DATA`, `ALREADY_USE`, `CREATE_PASSWORD`, `LOGIN`, `GET_OVER_COUNT`, `SQL_SELECT`, `SQL_INSERT`, `SQL_UPDATE`, `SQL_DELETE`, `SEND_MAIL`, `ENCODING`, `ENCRYPTED`, `DECRYPTED`, `FILE_OPEN`, `FILE_NOT_FOUND`, `FILE_READ`, `FILE_WRITE`, `STREAM_READ`, `STREAM_WRITE`, `STREAM_CLOSE`（30種） |
| `BusinessException` | `RuntimeException` 継承。`error: ErrorCode` と `args: Array<out Any?>` を保持。`args` 指定時は `MessageFormat` で「`{基本メッセージ}。パラメータ＝{0}、{1}...`」に整形する |

---

## 2. DB・HTML/XML ヘルパー (`db`)

| クラス | 主なメソッド・仕様 |
| :--- | :--- |
| `HTMLPath` | `nu.validator.htmlparser.dom.HtmlDocumentBuilder` で HTML を DOM 化し XPath で取得（名前空間プレフィックス `x` → `http://www.w3.org/1999/xhtml` を自動登録）。ファクトリ: `ofFile(String)`, `ofStream(InputStream)`, `ofStream(InputStream, String)`, `ofReader(Reader)`。取得: `node(String): String?`, `nodes(String): List<String>`。読込失敗時は `BusinessException`（`FILE_OPEN` / `FILE_NOT_FOUND` / `FILE_READ`） |
| `Safe` | SQL リテラル・式構築用の簡易エスケープ。`val(...)`（`LocalDate`, `Array<Int?>`, `Array<Float?>`, `Int`, `Float`, `Long`, `Double`, `String`）はシングルクォート除去＋クォート付与または配列書式化（`array [...]` / `Array[...]::real[]`）、`exp(...)` はクォート除去のみ返す。`null` は文字列 `"null"`（`val`）または `null`（`exp`） |
| `SetWrapper` | `Map<String, Any?>?` をラップし型変換して取り出す。`getDate`, `getTimestamp`, `getIntArray`, `getBoolean`, `getString`, `getLong`, `getInteger`, `getDouble`, `getFloat`, `close()`。変換不可・未存在時は原則 `null` を返却 |
| `SimpleNamespaceContext` | `javax.xml.namespace.NamespaceContext` 実装。初期化時に `xml` / `xmlns` を登録し、`addMapping(prefix, uri)` で任意の名前空間を追加可能 |

---

## 3. Excel 操作 (`excel`)

| クラス | 主なメソッド・仕様 |
| :--- | :--- |
| `EPoint` | Excel セル座標（`@JvmField var X: Int`, `Y: Int`）。`add(EPoint?)`, `plus(Int, Int)`, `sub(EPoint?)`, `sub(Int, Int)`、`equals`/`hashCode`/`toString` |
| `EzExcelService` | `Closeable` 実装（Apache POI `Workbook` ラッパー）。ファクトリ: `create()`（新規 `.xlsx`）, `create(templatePath)`, `read(InputStream)`。読込: `getText`, `getDate`, `getNumeric`, `getFormula`。シート操作: `copySheet`, `setCurrentSheet(index/name)`, `changeSheetName`, `lastRowNum`, `sheetNum`。書込: `write(point, String/Date/Double)`（`=` 始まりは数式として設定）、`writeLine(begin, Array/Collection)`、`deleteRow(y)`。保存: `save(filePath/OutputStream)` |

---

## 4. Gson アダプタ (`gsons`)

| クラス | 仕様 |
| :--- | :--- |
| `LocalDateAdapter` | `JsonSerializer<LocalDate>` 実装。`DateTimeFormatter.ISO_LOCAL_DATE`（`yyyy-MM-dd`）で出力 |
| `LocalDateTimeAdapter` | `JsonSerializer<LocalDateTime>` 実装。`yyyy-MM-dd HH:mm:ss` 形式で出力 |

---

## 5. HTTP クライアント (`http`)

| クラス | 主なメソッド・仕様 |
| :--- | :--- |
| `IHttpClientService` | `Closeable` 継承の抽象クラス。`get(url, encode)`, `get(url)`（UTF-8）, `getForce(...)`, `post(url, params, encode)`, `post(url, params)`（UTF-8） |
| `EzHttpClientService` | Apache HttpClient 4 実装（TLSv1.3 / TLSv1.2、`CookieSpecs.STANDARD`）。同一ホストへの連続アクセス時に 2000ms のホスト単位スリープ（`HOST_LOCKS` / `LAST_DATES`）を実施。`setMaxTryCount(Int)`（既定 `1`）、`addHeader`/`clearHeader`、リトライ待機 5000ms。HTTP 404 は即 `BusinessException(FILE_NOT_FOUND)`、その他エラーは上限超過で `BusinessException(GET_OVER_COUNT)`。`maskUrl(String?)` でログ出力時の `apikey` / `api_key` / `token` クエリ値を `***` にマスク |
| `Exception404` | HTTP 404 応答を識別するための内部用例外（`Exception` 継承） |

---

## 6. メール送信 (`mail`)

| クラス / インタフェース | 主なメソッド・仕様 |
| :--- | :--- |
| `AuthMailSender` | 認証メール送信インタフェース。`sendCreate1(hostname, signupKey, emailAddress)`, `sendResetPassword(hostname, resetKey, emailAddress)` |
| `JavaMail` | 送信メールモデル（`iso-2022-jp` 前提）。`setFrom`, `addTo`, `addCc`, `addBcc`, `subject`, `message`, `isHtmlProtocol`, `toLength`, `getToArray`/`getCcArray`/`getBccArray` |
| `JavaMailSender` | SMTP 送信実装。`host`, `port`, `userName`, `passwd`, `isSsl`, `fromAddress` を受け取り `send(JavaMail)` で送信（タイムアウト 60000ms、認証あり）。`isSsl` または `port == 465` で SSL、`port == 587` で STARTTLS を有効化 |

---

## 7. コールバック (`services`)

| インタフェース | 仕様 |
| :--- | :--- |
| `TransactionResponseCallback<T>` | `fun interface`。`fun execute(): T` |
| `TransactionVoidCallback` | `fun interface`。`fun execute()` |

---

## 8. ユーティリティ (`utils`)

| クラス | 主なメソッド・仕様 |
| :--- | :--- |
| `CSVUtils` | OpenCSV の `CSVWriter` / `CSVReader` 生成ヘルパー。既定エンコーディングは `"SJIS"`（`reader(InputStream, inEncode)` のみ任意指定可） |
| `DateUtils` | `LocalDate` の `max(a, b)`, `min(a, b)` |
| `FormatUtils` | 型変換・整形ユーティリティ。`escapeHTML`, `check`（null 時に `BusinessException(OBJECT_NOT_FOUND)`）, `def`, `isWeekday`, `parseDateMonthDay`, `toHalfCharacter`, `toPercentText`, `toArrayObject`/`toArray`/`toList`, `parseLong`/`parseInt`/`parseFloat`/`parseDouble`/`parseBoolean`, `dirty2Long`/`dirty2Int`/`dirty2Float`/`dirty2Double`（内部 `DirtyParser` で `,`・`兆`・`億`・`百万`・`万`・`千` を解釈）, `toRatio`, `isNull`（空文字・ハイフン列判定）, `format(base, vararg args)` |
| `GsonProvider` | `LocalDate`（`ISO_LOCAL_DATE`）と `LocalDateTime`（`yyyy-MM-dd HH:mm:ss`）の `TypeAdapter` を登録した共通 `Gson` インスタンス（`GsonProvider.GSON`） |
| `JsonResourceLoader` | クラスパス上の UTF-8 JSON リソースを `GsonProvider.GSON` で指定 `Class<T>` / `Type` に読み込む。欠落・パース失敗時は `IllegalStateException` |
| `MathUtils` | null 安全な数値計算。`increase(current, old)`（両方負なら `0.0f`）, `multiply`, `devide`（0除算は `null`）, `add`（`Double`/`Long`/`Int`/`Float`）, `calcKairi(current, avg)`, `powerset(list, [minSize, maxSize])` |
| `ServletUtils` | `cloneMaps`, `getParamterMap`（属性値を HTML エスケープした `<input type='hidden' .../>` 文字列を生成） |

---

## 9. 要確認事項

- `JavaMailSender` には `host == null` 時の `"mail.asahi-net.or.jp"` や `@asahi-net.or.jp` 付加など特定プロバイダのデフォルト値が残っている。汎用基盤として外部注入のみに絞るか、互換維持するか要確認。
- `MathUtils.devide`、`ServletUtils.getParamterMap` は公開 API 互換のためスペルを維持している。利用側と整合を取って改名するか要確認。
- `EzHttpClientService` のホスト単位スリープ時間（`2000ms`）やリトライ待機（`5000ms`）は現状定数直書きとなっている。外部注入化の要否を確認すること。
