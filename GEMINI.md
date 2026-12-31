# serve-common プロジェクト運用・開発ルール (Antigravity)

本ファイルは `C:\github\serve-common` における Antigravity 向けプロジェクト設定（正本）です。兄弟プロジェクト（`ku29` 等）から利用される汎用 Java 25 基盤ライブラリの互換性・品質を維持するためのルールを定めます。

---

## 1. 応答・対話スタイル (Token-efficient)

- **言語・簡潔さ**: 日本語で応答。前置き・重複要約を省き、結論・具体的アクションを先頭提示。
- **質問・選択肢**: ユーザーへの質問・選択肢は日本語で記述。安全進行を妨げない限り不要な確認をしない。
- **技術的精度・RTK**: コード、識別子、パス、コマンド、ログ、テスト結果、破壊的操作の警告は省略・改変しない。出力が多い Git・Maven コマンドは `rtk` を優先使用。
- **LaTeX 記法厳禁**: チャット・ドキュメント・コマンドで `$...$`, `$$...$$`, `\(...\)`, `\[...\]` 等のドル数式を**厳禁**。矢印は `→`・`⇒`、変数はバッククォートで囲み、本文中の `$` は `\$` とエスケープ。

---

## 2. 最優先の保護ルール (ライブラリ公開契約・ドメイン非依存)

- **株式ドメイン非依存の徹底**:
  - 本ライブラリは汎用 Java 基盤であり、特定の業務ドメイン（銘柄・株価・テクニカル指標・IR等）や Doma 固有テーブルへの依存を持ち込まない。
  - 設定値（キャッシュパス、待機秒数、CORS許可オリジン等）は定数直書きせず、コンストラクタ引数や設定オブジェクトで外部注入可能にする。
- **公開 API 互換性の保護**:
  - `jp.dip.funbarisoft:serve-common-core` のパッケージ名（`net.funbari.common.*`）、クラス名、`public` メソッドシグネチャを利用側（`ku29` 等）との整合なしに破壊・削除しない。
- **機密情報の秘匿**:
  - SMTP パスワード、API キー、認証情報等をコード・テスト・ドキュメント・コミットに含めない。

---

## 3. 開発環境・ビルド・テスト手順

- **基盤環境**: **Kotlin 2.3.20 (`jvmTarget=25`)** / Java 25 (Temurin LTS)、Maven 3.9.x 厳守（全3モジュール Kotlin 移行済み、Java ソース 0 件 / Kotlin 103 件）。`<dependencyManagement>` で `jackson-bom:2.19.1`・`kotlin-reflect:${kotlin.version}` を統一済み。文字コードは **UTF-8（BOM なし）** を徹底する（`.kt` / `.java` 先頭の `\ufeff` 混入厳禁）。
- **ビルド & ローカル配備**:
  - `mvn -f C:\github\serve-common\pom.xml test install`
  - 本ライブラリを更新した際は、必ず `mvn install` でローカル Maven リポジトリへ配備し、利用側（`ku29` の `.\doc\AI用ツール\build_all.bat` 等）のビルド・テスト通過を確認する。
- **利用側 (`ku29/serve/cuis`) の Shade 注意**:
  - `ku29/serve/cuis/pom.xml` は `maven-shade-plugin` の `<includes>` で同梱アーティファクトを明示しているため、サブモジュール新設時は利用側の `<includes>` 更新も確認する。

---

## 4. アーキテクチャとコード作成ルール

- **モジュール構成**:
  - `serve-common-core`: Pure Java + Gson + Servlet API（Doma 非依存汎用ユーティリティ・型変換・DB結果ラッパー・HTTP/Excel/Mail/CSV基盤）
  - `serve-common-doma`: Doma ベース共通ドメイン（`auth`・`bbs`・`news`）の Entity / Spec / DAO / Service
  - `serve-common-api`: Jakarta REST / Jersey 共通フィルター・ガード（`@LoginGuard`/`@AdminGuard`/`@Transactional`/`@VoidTo200`）・例外マッパー・パラメータ変換・基底コントローラ基盤
- **実装規約**:
  - Stream / 外部リソースは `use {}`（Kotlin） / `try-with-resources`（Java）で確実にクローズする。
  - ラッパー型比較は `Objects.equals`、業務例外不要の純粋ユーティリティは標準例外または null 安全返却を徹底する。
  - 新設・変更した機能には JUnit 5 単体テストを必ず追加し、例外検証は `assertThrows` を使用する。

---

## 5. ドキュメント管理 (`doc/md/`, `.agents/skills/`, `.github/`)

- **仕様書体系**: 詳細は [`doc/md/README.md`](./doc/md/README.md) を参照。実装を読む前に推測で仕様を書かず、事実と「要確認」を分離する。
- **ワークスペース SKILL**: [`.agents/skills/`](./.agents/skills/)（`/test`, `/review-light`, `/review-full`, `/create-md`, `/implement-md`, `/save`, `/view-token`, `/refresh-md`, `/refresh-skill`）を活用する。
- **ルールファイル保護**: `GEMINI.md` は **24,000 バイト未満**を維持し、`.github/instructions/` と `.gemini/instructions/` を維持・同期する。