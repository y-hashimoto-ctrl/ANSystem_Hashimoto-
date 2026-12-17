# 勤怠連絡システム（遅刻）

要件定義に基づく開発用MVPです。バックエンドにJava 21 / Spring Boot、画面にReact / TypeScript、データベースにPostgreSQLを使用します。

## 起動方法

必要環境: Java 21以上、Maven 3.9以上、Node.js 20.19以上、npm、Docker Compose。

```sh
docker compose up -d db
cd backend
SPRING_PROFILES_ACTIVE=dev mvn spring-boot:run
```

別のターミナルでフロントエンドを起動します。

```sh
cd frontend
npm install
npm run dev
```

ブラウザで <http://localhost:5173> を開き、デモアカウントを選んで利用します。テスト実行は `cd backend && mvn test`、フロントエンドのビルドは `cd frontend && npm run build` です。

## 実装済み機能

- デモユーザーでのセッションログイン（社員、リーダー、マネージャー、本社営業、社長）
- 権限範囲をサーバー側で制限した勤怠連絡の検索・詳細参照
- 本人の遅刻連絡登録
- 検索結果CSV出力
- PC/スマートフォン向けレスポンシブ画面

## 開発用デモの制約

- デモログインとダミーデータは明示的に有効化した `dev` プロファイル専用です。通常起動ではデモログインを有効にしません。
- 提供DDLでは役職・所属コードの定義と認証方式が未確定です。このMVPはデモアカウント用のロールを別テーブルで持ち、本番認証・正式なロールマッピングは実装していません。
- `backend/src/main/resources/db/migration` は、提供DDLのPostgreSQL非互換な `WITHOUT OIDS` を含めずに作成したアプリ用スキーマです。既存環境のDDLと統合する場合は、適用前にマイグレーション方針を確認してください。
- このMVPには利用者管理、パスワード認証、運用監視、バックアップ、監査ログは含みません。

設計書は [`doc/DD`](doc/DD/) を参照してください。