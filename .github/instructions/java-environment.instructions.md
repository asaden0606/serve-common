---
applyTo: "**/*.kt,**/*.java,**/pom.xml"
---
# Kotlin / Java 25 / Maven 環境規約
- **Kotlin 2.3.20 (`jvmTarget=25`) / Java 25 (Temurin LTS)** と Maven 3.9.x を使用する（全3モジュール Kotlin 移行済み）。
- `.kt` / `.java` ファイルは **UTF-8（BOM なし）** で保存する（BOM `\ufeff` 混入によるコンパイルエラー防止）。
- PowerShell で `-D` 引数を渡す場合は `"-Dfile.encoding=UTF-8"` のようにクォートする。
- `<dependencyManagement>` で `jackson-bom:2.19.1`・`kotlin-reflect:${kotlin.version}` を統一管理する。
- ビルド・配備は `mvn test install` を実行し、利用側プロジェクトへ変更を反映する。