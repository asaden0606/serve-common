---
name: test
description: >-
  テスト・ビルド・ローカルMaven配備を実行・検証するスキル。/test コマンドや「テストを実行して」「単体テストを回して」「ビルドして」などの指示で使用する。
  serve-commonプロジェクトのJava 25 / Maven 3.9（JUnit 5）単体テスト、mvn installによるローカル配備、利用側（ku29）との連携確認を行う。
---

# /test - serve-common テスト実行・検証スキル

本スキルは、[`GEMINI.md`](file:///C:/github/serve-common/GEMINI.md) に準拠し、`serve-common`（`serve-common-core`, `serve-common-doma`, `serve-common-api`）のビルド・JUnit テスト・ローカル Maven リポジトリ配備・利用側連携確認を実行・分析します。

---

## 遵守すべき基本規約（GEMINI.md 準拠）

1. **Java 25 / Maven 3.9 / UTF-8 BOM なし**:
   - 文字コードは UTF-8（BOM なし）を徹底する（`.java` 先頭の `\ufeff` 混入によるコンパイルエラー防止）。
   - 出力が多い Maven コマンドには `rtk mvn ...` を優先使用する。
2. **利用側 (`ku29`) との整合性**:
   - 本ライブラリを更新した際は、`mvn install` でローカル Maven リポジトリへ配備した上で、利用側（`C:\github\ku29\doc\AI用ツール\build_all.bat`）のビルド・テスト通過を確認する。
   - サブモジュールを新設した場合は、`ku29/serve/cuis/pom.xml` の `maven-shade-plugin` の `<includes>` 更新要否も確認する。

---

## テスト・ビルドコマンド早見表

| 種別 | 推奨コマンド | 備考 |
| :--- | :--- | :--- |
| **全モジュール テスト & ローカル配備 (標準)** | `mvn -f C:\github\serve-common\pom.xml test install` | 3モジュール一括テスト・ローカルリポジトリ配備 |
| **特定モジュールのみテスト** | `mvn -f C:\github\serve-common\pom.xml -pl serve-common-core test` | `core` / `doma` / `api` を指定 |
| **特定テストクラス・メソッド指定** | `mvn -f C:\github\serve-common\pom.xml -pl serve-common-core -Dtest=XxxTest test` | `#methodName` でメソッド絞込可 |
| **クリーンビルド & 配備** | `mvn -f C:\github\serve-common\pom.xml clean install` | APT 生成物・型変更を含む場合 |
| **利用側 (`ku29`) 連携確認** | `C:\github\ku29\doc\AI用ツール\build_all.bat` | `serve-common` 更新後の回帰確認 |

---

## 実行手順

1. **テスト対象とスコープの特定**:
   - 直近の変更モジュール（`serve-common-core`, `serve-common-doma`, `serve-common-api`）に応じて、個別テストか全体 `test install` かを判断する。
2. **テスト・ビルドの実行**:
   - 上記コマンドを実行し、コンパイル・APT 生成・JUnit 5 テスト結果を確認する。
   - 公開 API や共通モデルを変更した場合は、利用側（`ku29`）のビルド・テストも確認する。
3. **結果の分析と報告**:
   - **成否サマリ**: モジュール別テスト件数（PASS / FAIL / ERROR / SKIP）、ローカル配備成否。
   - **失敗原因と修正案**: 失敗がある場合はスタックトレースから原因（BOM 混入、Doma APT、null 安全、型不一致等）を特定し、修正案（Before / After）を提示する。
