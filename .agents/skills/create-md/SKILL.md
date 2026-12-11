---
name: create-md
description: >-
  仕様書・設計書・調査報告・READMEなどのMarkdown（MD）ドキュメントを作成・更新するスキル。/create-md コマンドや
  「ドキュメントを作成して」「仕様書を書いて」「MDファイルを作って」などの指示で使用する。
  serve-commonプロジェクトの仕様書体系（doc/md/）、GEMINI.mdのドキュメント規約（事実と要確認の分離、LaTeX禁止）に準拠した文書を作成する。
---

# /create-md - serve-common 仕様書・Markdown作成スキル

本スキルは、[`GEMINI.md`](file:///C:/github/serve-common/GEMINI.md) および [`doc/md/`](file:///C:/github/serve-common/doc/md/README.md) の仕様書体系に基づき、正確で保守性の高い Markdown ドキュメントを作成・更新します。

---

## 遵守すべき基本規約（GEMINI.md 準拠）

1. **事実と「要確認」の分離**:
   - 実装（`serve-common-core`, `serve-common-doma`, `serve-common-api` の Java / 2-way SQL / テストコード）を必ず確認してから執筆する。
   - 推測で仕様を決めず、未確定事項は「要確認」として明記する。
   - **仕様書作成のみの依頼ではソースコードを変更しない**。
2. **LaTeX・ドル記号の完全禁止 (No LaTeX)**:
   - `$...$` などのドル数式は厳禁。変数・パス・コマンドはバッククォート（` `）で囲み、矢印は Unicode（`→`、`⇒`）を使用する。
3. **文字コード・目次整合性**:
   - UTF-8（BOM なし）で保存し、該当ディレクトリの `README.md` および `doc/md/README.md` にリンクを追記する。

---

## ドキュメント配置先マップ

| 分類 | 配置ディレクトリ | 主な対象文書 |
| :--- | :--- | :--- |
| **全体基盤設計** | [`doc/md/設計書/アーキテクチャ・基盤/`](file:///C:/github/serve-common/doc/md/%E8%A8%AD%E8%A8%88%E6%9B%B8/README.md) | マルチモジュール構成、Maven 配備、利用側（`ku29`）連携仕様 |
| **モジュール・機能仕様** | [`doc/md/設計書/モジュール・コンポーネント/`](file:///C:/github/serve-common/doc/md/%E8%A8%AD%E8%A8%88%E6%9B%B8/README.md) | 共通ユーティリティ、Doma DAO/Service、API フィルター・ガード仕様 |
| **障害・運用ノウハウ** | [`doc/md/トラブルシューティング・運用ノウハウ/`](file:///C:/github/serve-common/doc/md/%E3%83%88%E3%83%A9%E3%83%96%E3%83%AB%E3%82%B7%E3%83%A5%E3%83%BC%E3%83%86%E3%82%A3%E3%83%B3%E3%82%B0%E3%83%BB%E9%81%8B%E7%94%A8%E3%83%8E%E3%82%A6%E3%83%8F%E3%82%A6/README.md) | ビルド・UTF-8 BOM・Shade 同梱・APT 生成等のトラブル知見 |
| **改善提案・計画** | `doc/md/提案/` / `doc/md/リファクタリング計画/` | 未実装の設計改善案、リファクタリング計画書 |
| **コードレビュー** | `doc/md/コードレビュー/` | レビュー結果記録（`コードレビュー_<YYYYMMDD>.md`） |

---

## 実行手順

1. **対象コード調査**: 関連モジュール（`core`, `doma`, `api`）のクラス・メソッド・テストを実際に読み込む。
2. **ドキュメント作成**: 概要・対象モジュール・公開クラス/シグネチャ・利用側影響・要確認事項を整理して作成する。
3. **親目次 (`README.md`) 更新**: 親ディレクトリの `README.md` へリンクと要約を追記する。
