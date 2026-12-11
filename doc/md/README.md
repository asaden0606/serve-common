# serve-common 仕様書・設計書一覧

本ディレクトリ（`doc/md/`）は、汎用 Java 25 基盤ライブラリ `serve-common`（`jp.dip.funbarisoft:serve-common-*`）の設計仕様・運用ノウハウを管理します。

---

## 1. 設計書 (`設計書/`)

- [**設計書トップ (`設計書/README.md`)**](./設計書/README.md)
  - [アーキテクチャ・基盤/システム概要・アーキテクチャ仕様.md](./設計書/アーキテクチャ・基盤/システム概要・アーキテクチャ仕様.md): マルチモジュール構成、利用側（`ku29`）との連携・ビルド手順
  - [モジュール・コンポーネント/共通ユーティリティ・DBヘルパー仕様.md](./設計書/モジュール・コンポーネント/共通ユーティリティ・DBヘルパー仕様.md): `serve-common-core` / `serve-common-doma` / `serve-common-api` の公開クラス・共通基盤仕様

## 2. トラブルシューティング・運用ノウハウ (`トラブルシューティング・運用ノウハウ/`)

- [**ノウハウ集トップ (`トラブルシューティング・運用ノウハウ/README.md`)**](./トラブルシューティング・運用ノウハウ/README.md)
  - [01_ビルド・パッケージ連携ノウハウ.md](./トラブルシューティング・運用ノウハウ/01_ビルド・パッケージ連携ノウハウ.md): UTF-8 BOMなし保存規約、`maven-shade-plugin` 同梱注意

## 3. ルール・AIスキル

- [**`GEMINI.md`**](../../GEMINI.md): Antigravity 向けプロジェクト運用・開発ルール（正本）
- [**`.agents/skills/`**](../../.agents/skills/): オンデマンド実行スキル（`/test`, `/review-light`, `/review-full`, `/create-md`, `/implement-md`, `/save`, `/view-token`, `/refresh-md`, `/refresh-skill`）
