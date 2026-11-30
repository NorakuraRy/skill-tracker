# API設計書

## 1. 概要・共通仕様

### 1.1. ベースURL

開発環境：[http://localhost:8080/api/v1](http://localhost:8080/api/v1)

本番環境：https://skill-tracker.azurewebsites.net/api/v1

### 1.2. 通信フォーマット

REST APIのため、JSON形式を採用。

### 1.3. 認証・認可方式

セッション認証（Cookie）形式を採用。

クライアントからユーザー名とパスワードを送信する。

認証に成功した場合、サーバー側でセッションを生成し、以降そのセッションをもとに認証済みユーザーを特定する。

ログアウト時はセッションを破棄し、クッキーを無効化する。

### 1.4. 共通ヘッダー

#### 1.4.1. リクエストヘッダ（クライアント ➔ サーバー）

すべてのAPIリクエストにおいて、特記がない限り以下のヘッダを付与する。

| ヘッダー名 | 値 (Value) | 必須 | 説明 |
| --- | --- | --- | --- |
| Content-Type | application/json | 必須※ | リクエストボディにJSONデータを送信する場合に指定する。 |
| Accept | application/json | 必須 | サーバーからのレスポンスとしてJSON形式を期待することを指定する。 |
| Cookie | JSESSIONID=<session_id> | 条件付き | 認証済みセッションを維持するため、ブラウザまたはクライアントから自動送信される。 |
| X-XSRF-TOKEN | <csrf_token> | 条件付き | Spring SecurityのCSRF対策が有効な場合、状態変更（POST/PUT/DELETE等）のリクエストで付与する。 |

※GET リクエストなどボディを持たないリクエストでは Content-Type は不要です。

#### 1.4.2. レスポンスヘッダ（サーバー ➔ クライアント）

サーバから返却されるレスポンスの共通ヘッダ。

| ヘッダー名 | 値 (Value) | 説明 |
| --- | --- | --- |
| Content-Type | application/json;charset=UTF-8 | レスポンスボディがUTF-8エンコードされたJSONであることを示す。 |
| Set-Cookie | JSESSIONID=<session_id>; Path=/; HttpOnly; SameSite=Lax | ログイン成功時にサーバーから発行され、クライアントのCookieに保存される。 |

## 2. エンドポイント一覧

※本一覧はJSON形式を扱うREST APIを対象としています。
- ユーザ登録処理（GET /register、POST /register）は画面遷移として扱うため、本一覧の対象外としています。
- ログイン・ログアウト（/login、/logout）に関してはSpring Securityを採用しているためJSONベースのREST APIとは異なりますが、リクエストの受付として例外的に記載しています。

| 項番 | リソース | HTTPメソッド | パス | 概要 | 認証要否 |
| --- | --- | --- | --- | --- | --- |
| 1 | 認証 | POST | ※Spring Security採用(/login) | ログイン処理 | ログイン不要 |
| 2 | 認証 | POST | ※Spring Security採用(/logout) | ログアウト処理 | 要ログイン |
| 3 | 項目 | GET | /api/v1/items | 項目一覧取得処理 | 要ログイン |
| 4 | 項目 | GET | /api/v1/items/{id} | 項目情報取得処理 | 要ログイン |
| 5 | 項目 | POST | /api/v1/items | 項目新規登録処理 | 要ログイン |
| 6 | 項目 | PUT | /api/v1/items/{id} | 項目更新処理 | 要ログイン |
| 7 | 項目 | PATCH | /api/v1/items/{id}/complete | タスク完了状態更新処理 | 要ログイン |
| 8 | 項目 | DELETE | /api/v1/items/{id} | 項目削除処理 | 要ログイン |

## 3. ステータスコードとエラーハンドリング

#### 3.1. HTTPステータスコード一覧

| ステータスコード | 名称 | 概要 |
| --- | --- | --- |
| 200 | OK | 対象API実行の成功 |
| 400 | Bad Request | リクエストパラメータやJSONなどの型不正 |
| 401 | Unauthorized | 未認証 |
| 403 | Forbidden | 他ユーザーのリソースを更新しようとした場合 |
| 404 | Not Found | 指定したIDのリソースが存在しない、URLパスが存在しない場合 |
| 409 | Conflict | 主キー及び一意制約のデータについて重複した場合 |
| 500 | Unexpected Error | 予期せぬ例外 |

#### 3.2. エラーレスポンス共通フォーマット

エラー発生時（4xx系 / 5xx系）は、以下のJSON形式で返却する。

| 項番 | キー | 必須/任意 | 概要 | 例 |
| --- | --- | --- | --- | --- |
| 1 | timestamp | 必須 | エラー発生日時 | 2026-11-19T10:35:00 |
| 2 | status | 必須 | HTTPステータスコード | 400 |
| 3 | error | 必須 | HTTPステータス名 | Bad Request |
| 4 | code | 任意 | アプリ独自で定義したエラーコード（フロント側で識別したい場合に使用） | VALIDATION_ERROR |
| 5 | message | 必須 | ユーザーや開発者向けのエラー概要メッセージ | 入力内容に誤りがあります。 |
| 6 | path | 必須 | 実行したエンドポイント | POST /api/v1/items |
| 7 | errors | 任意 | バリデーションエラー時の項目別詳細など | "field":"item_name", "message":"項目名は必須です" |

## 4. 発展的仕様（後日追記する）

- ページネーション、バリデーション方針など
