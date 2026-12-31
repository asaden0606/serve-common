# serve-common 開発ルール

## 基本方針
- 日本語で簡潔に回答し、結論または次の具体的作業を先頭に提示する。
- コード・識別子・パス・コマンド・テスト結果は正確に記載し、未実施の検証を実施済みと報告しない。
- チャットやドキュメントで LaTeX/KaTeX 数式（`$...$` 等）を使用せず、矢印は `→` / `⇒` を使う。

## ライブラリ設計原則
- 本プロジェクトは **Kotlin 2.3.20 (`jvmTarget=25`) / Java 25** / Maven マルチモジュールによる汎用基盤ライブラリ（`jp.dip.funbarisoft:serve-common-*`）であり、`ku29` 等から利用される（Java ソース 0 件 / Kotlin 103 件）。
- `<dependencyManagement>` で `jackson-bom:2.19.1`・`kotlin-reflect:${kotlin.version}` を統一済み。
- 業務ドメイン（株式分析・特定DBテーブル等）への依存を持ち込まない。
- `.kt` / `.java` ファイルは **UTF-8（BOM なし）** で保存する。
- `net.funbari.common.*` の公開クラス・メソッドシグネチャを変更する際は、利用側（`ku29` 等）との互換性を確認する。

## ビルド・検証
- `mvn -f C:\github\serve-common\pom.xml test install` で単体テストとローカル Maven 配備を実行する。
- 詳細は [`.github/instructions/README.md`](./instructions/README.md) および [`doc/md/README.md`](../doc/md/README.md) を参照。