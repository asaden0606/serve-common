# `serve-common-api` 共通API基盤・フィルター仕様

- **最終更新**: 2026-12-29
- **対象モジュール**: `serve-common-api`（Jakarta REST `3.1.0` / Jersey `3.1.12` / Jakarta Servlet `6.0.0`）
- **関連設計書**:
  - `serve-common-core`: [共通ユーティリティ・DBヘルパー仕様.md](./共通ユーティリティ・DBヘルパー仕様.md)
  - `serve-common-doma`: [認証・掲示板・ニュース基盤仕様.md](./認証・掲示板・ニュース基盤仕様.md)

Jakarta REST / Jersey 向けの共通アノテーション・フィルター・例外マッパー・パラメータ変換・サーブレット補助サービス・基底コントローラを提供する。

---

## 1. アノテーション・フィルター・プロバイダ (`api.annotation`)

### 1.1 NameBinding アノテーション（すべて `@Inherited`, `@NameBinding`, `RUNTIME`, `CLASS`/`FUNCTION`）

| アノテーション | 紐づくプロバイダ | 優先度 | 動作 |
| :--- | :--- | :--- | :--- |
| `@LoginGuard` | `LoginGuardProvider` | `Priorities.AUTHENTICATION` | `Authorization` ヘッダーを `AuthService.validateToken` で検証。未ログイン時は `401 Unauthorized`（`{"message": "Unauthorized"}`）で中断 |
| `@AdminGuard` | `AdminGuardProvider` | `Priorities.AUTHENTICATION` | `Bearer ` ヘッダー欠落時は `401 Unauthorized`、`AuthService.validateAdminToken` が `false` なら `403 Forbidden`（`{"message": "Forbidden: Admin role required"}`）で中断 |
| `@Transactional` | `DomaTransactionFilter` | `Priorities.AUTHENTICATION - 100` | リクエスト開始時に `LocalTransaction.begin()`。レスポンス時にアクティブであればステータス `>= 400` で `rollback()`、それ以外で `commit()`。例外時も `rollback()` 後に再送出 |
| `@VoidTo200` | `VoidTo200Filter` | デフォルト | レスポンスステータスが `204` の場合に `200` へ変換 |

### 1.2 グローバルプロバイダ

| クラス | 役割・仕様 |
| :--- | :--- |
| `CORSFilter` | `ContainerResponseFilter`。既定許可オリジン（`localhost:5173/8080/3000/3001`, `127.0.0.1:5173/8080`）とサブクラスの `getExtraAllowedOrigins()` を照合し、`Access-Control-Allow-Origin` / `Credentials` / `Headers` / `Methods` / `Vary: Origin` を付与。`OPTIONS` は `200` を返す。`getExtraAllowedHeaders()` で追加ヘッダー指定可 |
| `BusinessExceptionMapper` | `ExceptionMapper<BusinessException>`。warn ログ出力後、`400 Bad Request`（`text/plain;charset=UTF-8`）で例外メッセージを返却 |
| `GenericExceptionMapper` | `ExceptionMapper<Throwable>`。`WebApplicationException` はそのままのレスポンスを返し、その他は error ログ出力後に `500 Internal Server Error`（`{"error": "Internal Server Error"}`、`application/json;charset=UTF-8`）を返却 |
| `ObjectMapperContextResolver` | `ContextResolver<ObjectMapper>`。`JavaTimeModule` 登録、`WRITE_DATES_AS_TIMESTAMPS` 無効化、`FAIL_ON_UNKNOWN_PROPERTIES` 無効化 |
| `LocalDateParamConverterProvider` | JAX-RS の `LocalDate` パラメータを `LocalDateParser.parseTrimmed` で変換（空文字・null は `null`） |
| `LocalDateTimeParamConverterProvider` | JAX-RS の `LocalDateTime` パラメータをスペース→`T` 置換後に `ISO_LOCAL_DATE_TIME` で変換 |

---

## 2. サーブレット補助・ユーティリティ (`api.service`, `api.utils`)

### 2.1 `ServletService`

コンストラクタ: `(authService: AuthService?, tokenSecretBytes: ByteArray, clientUrl: String?)`

- **定数**: `MAX_FILE_SIZE = 10 * 1024 * 1024L`（10MB）、許可拡張子: `.jpg`, `.jpeg`, `.png`, `.gif`, `.webp`, `.pdf`, `.txt`, `.csv`
- **ホスト・IP 解決**:
  - `resolveLocalIpAddress()`: ループバック・仮想インタフェース（`vmnet`, `vbox`, `docker`, `wsl`, `vmware`, `virtual`, `hyper-v`）を除外し、`192.168.` 始まりを優先してローカル IPv4 を返却（失敗時は `127.0.0.1`）
  - `getHostname(request)` / `getIpHostname(request)`: `clientUrl` 優先、未設定時はリクエスト情報から組み立て（`localhost` 時は既定 `http://localhost:3001`）
- **ファイル操作**:
  - `createOutPath(fileDetail)`: 拡張子ホワイトリスト検証後、`yyyyMMdd/{UUID}{ext}` 形式の相対パスを生成
  - `writeStreamFile(realPath, inputStream, fileDetail)`: `{realPath}/uploads/` 配下にパストラバーサル検証付きで保存（10MB 超過時は削除して `BusinessException(INVALID_DATA)`）
  - `deleteFile(realPath, fileName)`: `{realPath}/uploads/` 配下の対象ファイルを削除
- **認証・認可**:
  - `getUser(request)`: `Authorization: Bearer ...` または `X-Auth-Token` ヘッダーから JWT を検証して `sessionID` を取り出し、`AuthService.findUserBySessionId` でユーザーを返却
  - `requireOwnerOrAdmin(request, ownerUserId, message)`: 管理者または本人以外の場合に `BusinessException(CHECK, message)` を送出
  - `logout(request)`: 抽出した `sessionID` で `AuthService.logout` を実行

### 2.2 `LocalDateParser`

- `parseTrimmed(value: String): LocalDate`: トリムした文字列を `LocalDate.parse` で解釈

---

## 3. 基底コントローラ (`api.controller`)

すべて `@Consumes(APPLICATION_JSON)`, `@Produces(APPLICATION_JSON)`, `@VoidTo200`, `@Transactional` が付与された抽象クラス。

### 3.1 `BaseAuthController`（クラスレベルガードなし）

| HTTP | パス | ガード | 概要 |
| :--- | :--- | :--- | :--- |
| `GET` | `/has` | なし | トークン有効性確認（`HasSessionResponse`） |
| `POST` | `/login` | なし | メール・パスワード認証と JWT 発行 |
| `POST` | `/logout` | なし | セッションログアウト |
| `GET` | `/profile` | `@LoginGuard` | 本人または管理者のみプロフィール取得 |
| `POST` | `/signup/create1` | なし | サインアップキー発行・メール送信 |
| `POST` | `/signup/create2` | なし | ユーザー本登録＋自動ログイン |
| `GET` | `/signup/getInfo` | なし | サインアップキー情報取得 |
| `POST` | `/reset_password/create1` | なし | パスワードリセットキー発行・メール送信 |
| `POST` | `/reset_password/create2` | なし | パスワード再設定 |
| `GET` | `/reset_password/getInfo` | なし | リセットキー情報取得 |
| `POST` | `/auto_login` | なし | `userId` と `passwordHash` による自動ログイン |

### 3.2 `BaseBBSController`（クラスレベル `@LoginGuard`）

| HTTP | パス | Content-Type | 概要 |
| :--- | :--- | :--- | :--- |
| `POST` | `/add` | `multipart/form-data` | スレッド新規作成（添付最大3件） |
| `POST` | `/delete` | JSON | スレッド削除（本人/管理者のみ、添付ファイルも削除） |
| `GET` | `/threads` | JSON | スレッド一覧取得（`kind`, `status` 既定 `"all"`） |
| `GET` | `/detail` | JSON | スレッド詳細＋レス一覧取得 |
| `POST` | `/edit-body` | `multipart/form-data` | スレッド本文・添付ファイル編集（本人/管理者のみ） |
| `POST` | `/edit-header` | JSON | スレッドタイトル・ステータス・種別編集（本人/管理者のみ） |
| `POST` | `/response/add` | `multipart/form-data` | レス追加（添付最大3件） |
| `POST` | `/response/delete` | JSON | レス削除（本人/管理者のみ、添付ファイルも削除） |
| `POST` | `/response/edit` | `multipart/form-data` | レス本文・添付ファイル編集（本人/管理者のみ） |

### 3.3 `BaseNewsController`（クラスレベル `@LoginGuard`）

| HTTP | パス | 概要 |
| :--- | :--- | :--- |
| `GET` | `/top` | ニューストップ情報取得 |
| `GET` | `/articles` | カテゴリ・お気に入り別記事一覧取得（`cronId`, `offset`） |
| `POST` | `/crons/add` | ニュース取得条件追加 |
| `POST` | `/crons/delete` | ニュース取得条件削除（本人/管理者のみ） |
| `POST` | `/crons/edit` | ニュース取得条件編集（本人/管理者のみ） |
| `POST` | `/favorite/add` | お気に入りソース追加 |
| `POST` | `/favorite/delete` | お気に入りソース削除 |

### 3.4 `BaseSettingController`（クラスレベル `@LoginGuard`）

| HTTP | パス | 概要 |
| :--- | :--- | :--- |
| `POST` | `/users/delete_user` | ユーザー削除（本人/管理者のみ） |
| `POST` | `/users/edit_password` | パスワード変更（本人/管理者のみ） |
| `POST` | `/users/edit_user` | ユーザー基本情報変更（本人/管理者のみ、`isAdmin` 変更は管理者のみ） |

---

## 4. 要確認事項

- `BaseBBSController.editThread` は `@FormDataParam("kind")` と `@FormDataParam("title")` を引数に受け取るが、内部では `service.editThread(threadId, text, file1Text, file2Text, file3Text)` のみを呼び出しており `kind`/`title` は更新されない（ヘッダー更新は `/edit-header` を使用）。利用側との仕様整合を確認すること。
- `CORSFilter` の `DEFAULT_ALLOWED_ORIGINS` は開発用ローカルオリジンが固定で含まれている。本番環境での扱い（サブクラス拡張 or 外部注入化）を確認すること。
