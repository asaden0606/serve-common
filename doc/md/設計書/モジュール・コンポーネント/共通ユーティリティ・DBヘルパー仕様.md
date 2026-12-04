# 共通ユーティリティ・DBヘルパー・基盤モジュール仕様

`serve-common` は `serve-common-core`・`serve-common-doma`・`serve-common-api` の3モジュールで構成される。

## 1. `serve-common-core`（汎用ユーティリティ・DB・外部連携基盤）

| パッケージ | クラス / インタフェース | 役割 |
| :--- | :--- | :--- |
| `constant` | `CommonErrors` | 共通エラー定義 |
| `db` | `Safe`, `SetWrapper`, `SimpleNamespaceContext` | SQL / DB 結果ラッパー・XML名前空間コンテキスト |
| `excel` | `EPoint`, `EzExcelService` | Excel 出力・座標ユーティリティ |
| `exceptions` | `BusinessException`, `ErrorCode` | 業務例外・エラーコード |
| `gsons` | `LocalDateAdapter`, `LocalDateTimeAdapter` | Gson 日付・日時シリアライザ/デシリアライザ |
| `http` | `Exception404`, `EzHttpClientService`, `IHttpClientService` | HTTP クライアント・キャッシュ/404例外 |
| `mail` | `AuthMailSender`, `JavaMail`, `JavaMailSender` | メール送信・認証メール基盤 |
| `services` | `TransactionResponseCallback`, `TransactionVoidCallback` | トランザクションコールバック |
| `utils` | `CSVUtils`, `DateUtils`, `FormatUtils`, `GsonProvider`, `JsonResourceLoader`, `MathUtils`, `ServletUtils` | CSV・日付・フォーマット・JSONリソース・数値・Servlet ユーティリティ |

## 2. `serve-common-doma`（共通 Doma ドメイン・認証・お知らせ・掲示板）

| ドメイン | 構成パッケージ | 役割 |
| :--- | :--- | :--- |
| `auth` | `auth.model`, `auth.service.AuthService`, `auth.AuthSettings`, `doma.{dao,entity,spec}.auth` | 認証・ユーザー管理基盤 |
| `bbs` | `bbs.model`, `bbs.service.BBSService`, `doma.{dao,entity,spec}.bbs` | 掲示板機能基盤 |
| `news` | `news.model`, `news.service.NewsService`, `doma.{dao,entity,spec}.news` | お知らせ機能基盤 |

## 3. `serve-common-api`（Jakarta REST / Jersey 共通 API 基盤）

| パッケージ | クラス / アノテーション | 役割 |
| :--- | :--- | :--- |
| `api.annotation` | `LoginGuard`, `LoginGuardProvider`, `AdminGuard`, `AdminGuardProvider` | 認証・管理者認可ガード（`@Inherited`） |
| `api.annotation` | `Transactional`, `DomaTransactionFilter`, `VoidTo200`, `VoidTo200Filter` | トランザクション制御・空レスポンス200変換フィルタ |
| `api.annotation` | `CORSFilter`, `BusinessExceptionMapper`, `GenericExceptionMapper`, `ObjectMapperContextResolver` | CORS・例外マッパー・Jackson 設定 |
| `api.annotation` | `LocalDateParamConverterProvider`, `LocalDateTimeParamConverterProvider` | JAX-RS 日付・日時パラメータ変換 |
| `api.controller` | `BaseAuthController`, `BaseBBSController`, `BaseNewsController`, `BaseSettingController` | 共通基底コントローラ |
| `api.service` | `ServletService` | 本人/管理者認可 (`requireOwnerOrAdmin`) 等 |
| `api.utils` | `LocalDateParser` | リクエスト日付パース |
