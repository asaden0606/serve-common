---
applyTo: "**/*.java,**/pom.xml"
---
# Java 25 / Maven 環境規約
- Java 25 (Temurin LTS) と Maven 3.9.x を使用する。
- `.java` ファイルは **UTF-8（BOM なし）** で保存する（BOM `\ufeff` 混入による `javac` エラー防止）。
- ビルド・配備は `mvn test install` を実行し、利用側プロジェクトへ変更を反映する。