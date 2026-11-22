```mermaid
erDiagram

    %% 
    users ||--o{ items : "1人のユーザーは0以上の項目を持つ"
    items ||--o{ item_types: "1つの項目はは1つの項目種別を持つ"
    items ||--o{ items: "1つの項目は0以上の項目を持つ"

    %% 各テーブルブロックを定義
    users {
        int user_id PK "ユーザID"
        string user_name UK "ユーザ名"
        string password "パスワード"
        timestamp created_at "登録日時"
        timestamp updated_at "最終更新日時"
    }

    items{
        int item_id PK "項目ID"
        string item_name "項目名"
        int item_type_id FK "項目種別ID"
        int parent_item_id FK "親項目ID"
        boolean is_completed "完了フラグ"
        int user_id FK "ユーザID"
        timestamp created_at "登録日時"
        timestamp updated_at "最終更新日時"
    }

    item_types{
        int item_type_id PK "項目種別ID"
        string type "種別"
    }

```