-- ============================================================
-- 02_分類テーブル (categories)
-- 作成者: 朝倉
-- 依存: 01_users.sql（users）
-- ============================================================

CREATE TABLE categories (
    category_id   SERIAL,
    category_name VARCHAR(255) NOT NULL,
    parent_id     INTEGER,
    user_id       INTEGER      NOT NULL,
    created_at    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_categories PRIMARY KEY (category_id),
    CONSTRAINT fk_categories_parent FOREIGN KEY (parent_id)
        REFERENCES categories (category_id),
    CONSTRAINT fk_categories_user FOREIGN KEY (user_id)
        REFERENCES users (user_id)
);

-- 外部キー列のインデックス（PostgreSQLは外部キーに自動でインデックスを作成しないため）
CREATE INDEX idx_categories_parent_id ON categories (parent_id);
CREATE INDEX idx_categories_user_id   ON categories (user_id);

COMMENT ON TABLE  categories               IS '分類テーブル';
COMMENT ON COLUMN categories.category_id   IS '分類ID（自動採番）';
COMMENT ON COLUMN categories.category_name IS '分類名';
COMMENT ON COLUMN categories.parent_id     IS '親分類ID（自己参照。最上位の分類はNULL）';
COMMENT ON COLUMN categories.user_id       IS 'ユーザID（ログインユーザで絞り込むための情報）';
COMMENT ON COLUMN categories.created_at    IS '登録日時';
COMMENT ON COLUMN categories.updated_at    IS '更新日時（更新時はアプリ側で明示的に設定する）';
