# ProcessQuality | 工程品質管理システム

切削工具の製造工程をモデルとした個人開発のWebアプリケーションです。製造・品質管理の現場経験をもとに、作業番号ごとの工程進捗、数量、不良情報の管理を実装しました。実際の工場への導入実績を示すものではありません。

## ポートフォリオ
https://won4978.github.io/ProcessQuality/

## 主な機能
- 管理者：EDP管理、作業番号発行、工程進捗確認、品質集計
- 作業者：作業開始、不良登録、次工程への引き渡し
- 作業番号・EDP・工程による検索、ページネーション
- 不良の発生工程・作業者に基づく集計、Chart.jsによる可視化

## 開発環境
Java 21 / Spring Boot 4.0.9 / Gradle / MyBatis 4.0.1 / MySQL / Thymeleaf / Spring Security

## ローカル起動について
既存の `process_quality` データベースおよびマスターデータが必要です。公開版には完全なDB作成DDLや実データは含まれていません。`sql/check_database.sql` は既存DBの確認用です。DB接続情報は環境変数 `DB_USERNAME`（未設定時 root）と `DB_PASSWORD` で設定してください。JDK 21を用意し、既存DBを準備した上で Windows では `gradlew.bat bootRun`、その他の環境では `./gradlew bootRun` を実行します。起動後のURLは http://localhost:8082/ です。

GitHub Pagesでは静的なポートフォリオと動画を公開し、Spring Bootアプリケーション自体は実行しません。公開用コードの動作再検証は未実施です。
