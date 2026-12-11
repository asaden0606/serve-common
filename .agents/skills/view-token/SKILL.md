---
name: view-token
description: >-
  プロジェクト主要ソース・テスト（serve-common-core, serve-common-doma, serve-common-api の src/main, src/test）のトークン数と行数を集計・表示するスキル。
  /view-token コマンドや「トークン数を表示して」「コード量・行数を計測して」「各モジュールのサイズを確認して」などの指示で使用する。
---

# /view-token - serve-common トークン数・行数表示スキル

本スキルは、`serve-common-core`, `serve-common-doma`, `serve-common-api` 配下の主要ソースコード・テストコードの**推定トークン数**と**行数**を計測・集計して表示します。

---

## 計測対象

| 論理対象 | 実ディレクトリ | 備考 |
| :--- | :--- | :--- |
| **`src`** | `serve-common-*/src/main` | Java / Doma 2-way SQL / リソース本体 |
| **`test`** | `serve-common-*/src/test` | JUnit 5 テスト |

※ `target`、`.apt_generated*`、`.git`、`.vscode` 等のビルド成果物・自動生成物は集計から除外します。

---

## 実行手順

1. **計測スクリプトの実行**:
   同梱スクリプト [view_token.mjs](./scripts/view_token.mjs) を Node.js で実行します。

   ```powershell
   node .agents/skills/view-token/scripts/view_token.mjs
   ```

   - 上位ファイルの表示件数を変更したい場合は `--top <件数>` を指定します（既定: `15`、`0` で非表示）。
2. **結果の提示**:
   - スクリプトが出力した Markdown テーブルを提示し、**トークン数は概算値**（ASCII 約4文字 ≒ 1 token、非ASCII 約1文字 ≒ 1.2 token）である旨を明記します。
