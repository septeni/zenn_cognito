# Zenn-Cognito

## 前提
- IntelliJ IDEAを使用
- JDK 21を使用

## セットアップ
Cognitoのユーザープールを作成し、下記の環境変数をセットする
```shell
AWS_PROFILE
COGNITO_CLIENT_ID
COGNITO_CLIENT_SECRET
COGNITO_USER_POOL_ID
COGNITO_JWT_URI
```

## 起動方法
### backend
```shell
$ docker compose up
```
### frontend
```shell
$ cd frontend
$ npm run dev
```