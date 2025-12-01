## ディレクトリ構成
```shell
├── annotation       # 共通アノテーションやAOP関連（例：トランザクション境界の指定 など）
├── config           # Spring Security などアプリ全体の設定・Bean定義
├── controller       # Web/API エンドポイント層（RESTコントローラ）
├── domain           # ドメインモデル・エンティティ・ドメインサービス
├── infrastructure   # DB/外部サービス連携・リポジトリ実装
└── usecase          # アプリケーションユースケース（アプリケーションサービス）。認証などの業務ロジック
```