```mermaid
erDiagram

    %% 
    users ||--o{ categories : "1人のユーザーは0以上の分類を持つ"
    users ||--o{ tasks: "1人のユーザーは0以上のタスクを持つ"
    categories ||--o{ tasks: "1つの分類は0以上のタスクを持つ"
    categories ||--o{ categories: "1つの分類は0以上の分類を持つ"

    %% 各テーブルブロックを定義
    users {
        int user_id PK "ユーザID"
        string user_name UK "ユーザ名"
        string password "パスワード"
        timestamp created_at "登録日時"
        timestamp updated_at "最終更新日時"
    }

    tasks{
        int task_id PK "タスクID"
        string task_name "タスク名"
        int parent_id FK "親分類ID"
        boolean status "ステータス"
        int user_id FK "ユーザID"
        timestamp created_at "登録日時"
        timestamp updated_at "最終更新日時"
    }

    categories{
        int category_id PK "分類ID"
        string category_name "分類名"
        int parent_id FK "親分類ID"
        int user_id FK "ユーザID"
        timestamp created_at "登録日時"
        timestamp updated_at "最終更新日時"
    }

```