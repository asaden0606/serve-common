---
name: review-light
description: >-
  軽量コードレビューを実行するスキル。/review-light コマンドや「コードレビューして」「差分をチェックして」などの指示で使用する。
  serve-commonプロジェクトの規約（GEMINI.md）、Java 25、Doma 3、Jakarta REST/Jersey、セキュリティ、公開API互換性、ドメイン非依存性の観点から変更差分や指定ファイルを点検する。
---

# /review-light - serve-common 軽量コードレビュー スキル

本スキルは、[`GEMINI.md`](file:///C:/github/serve-common/GEMINI.md) に基づき、変更差分または対象コードのバグ・セキュリティ脆弱性・仕様不整合・必須規約違反を迅速に点検し、レビュー結果を報告・保存します。

> **役割分担 (`/review-full` との棲み分け)**: `/review-light` はバグ・セキュリティ・互換性破壊・必須規約違反の検出に特化します。500行超えファイルの分割設計・共通化・JSON外部化・テスト計画の立案は `/review-full` を使用してください。

---

## 実行手順

1. **レビュー対象とスコープの特定**:
   - ユーザーから指定されたコミット、ブランチ、ファイル、または直近の Git 差分（`rtk git status`, `rtk git diff`）を取得する。
   - 対象モジュール（`serve-common-core`, `serve-common-doma`, `serve-common-api`）を整理する。

2. **重点チェック項目（GEMINI.md 準拠）**:

   ### ① 公開 API 互換性 & ドメイン非依存
   - **公開契約の保護**: `net.funbari.common.*` のパッケージ名、クラス名、`public` メソッドシグネチャが利用側（`ku29` 等）との整合なしに破壊・削除されていないか。
   - **株式ドメイン非依存の徹底**: 特定の業務ドメイン（銘柄・株価・テクニカル指標・IR等）や業務固有テーブルへの依存を持ち込んでいないか。
   - **設定値の外部注入**: キャッシュパス、待機秒数、CORS 許可オリジン、JWT 署名鍵、SMTP 設定等を定数直書きせず、コンストラクタ引数や設定オブジェクト・環境変数で注入可能にしているか。

   ### ② Java 25・リソース管理・文字コード
   - **UTF-8 BOM なし厳守**: `.java` ファイル先頭に `\ufeff`（UTF-8 BOM）が混入していないか。
   - **リソース管理**: Stream、HTTP 通信、JDBC/ファイルハンドラ等に `try-with-resources` を適用しているか。
   - **ラッパー型比較**: `Integer` / `Long` 等の比較に `==` / `!=` を使わず、`Objects.equals(...)` を使用しているか。
   - **null 安全・例外処理**: 純粋ユーティリティで標準例外または null 安全返却を徹底しているか。JUnit 5 の例外検証で `assertThrows` を使用しているか。
   - **ステートフル Service 禁止**: インスタンスフィールドに実行状態（失敗リスト等）を保持し、スレッド安全性を損ねていないか。

   ### ③ Doma 3・2-way SQL (`serve-common-doma`)
   - **Doma 3 記法**: `/* arg */0`, `/*%if ... */`, `/*^ arg */` の構文を遵守し、`WHERE` / `GROUP BY` 等の句境界を跨いでいないか。動的 `WHERE` 先頭に `where 1 = 1` があるか。
   - **DAO 純粋化**: DAO に `default` メソッドを置かず Service 層へ配置しているか。`*DaoImpl.java` を手動編集していないか。

   ### ④ Jakarta REST / Jersey・セキュリティ (`serve-common-api`, `serve-common-core`)
   - **認可・`@Inherited`・IDOR**: `@LoginGuard`, `@AdminGuard`, `@Transactional`, `@VoidTo200` 等の `@NameBinding` アノテーションに `@Inherited` が付与されているか。`ServletService.requireOwnerOrAdmin` 等で所有者・管理者認可が徹底されているか。
   - **パスワード・JWT・例外情報遮断**: 応答 DTO/Entity で `setPasswordHash(null)` が徹底されているか（Entity に Jackson 制御を依存させない）。`MessageDigest.isEqual` による定数時間比較、JWT 署名鍵・`exp` 検証、`GenericExceptionMapper` による 500 時の内部情報漏洩遮断が維持されているか。
   - **インジェクション・TLS・アップロード**: SQL/CSV エスケープ、動的条件の検証、`NoopHostnameVerifier` 排除・`TLSv1.2`/`1.3` 制限、`ServletService` の拡張子ホワイトリスト・パス正規化チェックが維持されているか。
   - **機密情報の秘匿**: SMTP パスワード、API キー、認証情報がコード・テスト・ドキュメントに含まれていないか。

3. **報告形式と記録保存**:
   - **重要度分類**: 🔴 高（バグ・セキュリティ・公開契約破壊）、🟡 中（設計・規約違反・保守性）、🟢 低（軽微な改善・テスト補強）
   - 対象ファイルリンク（`file:///C:/github/serve-common/...#L行数`）、内容・リスク、対応案（Before / After）を提示する。
   - レビュー報告書を保存する場合は `doc/md/コードレビュー/コードレビュー_<YYYYMMDD>[_<HHmm>].md` に保存し、`doc/md/コードレビュー/README.md` を更新する（LaTeX 記法禁止）。
