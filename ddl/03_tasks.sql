-- ============================================================
-- 03_タスクテーブル (tasks)
-- 作成者: 朝倉
-- 依存: 01_users.sql（users）, 02_categories.sql（categories）
-- ============================================================

CREATE TABLE tasks (
    task_id    SERIAL,
    task_name  VARCHAR(255) NOT NULL,
    parent_id  INTEGER,
    status     BOOLEAN      NOT NULL,
    user_id    INTEGER      NOT NULL,
    created_at TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_tasks PRIMARY KEY (task_id),
    CONSTRAINT fk_tasks_parent FOREIGN KEY (parent_id)
        REFERENCES categories (category_id),
    CONSTRAINT fk_tasks_user FOREIGN KEY (user_id)
        REFERENCES users (user_id)
);

-- 外部キー列のインデックス
CREATE INDEX idx_tasks_parent_id ON tasks (parent_id);
CREATE INDEX idx_tasks_user_id   ON tasks (user_id);

COMMENT ON TABLE  tasks            IS 'タスクテーブル';
COMMENT ON COLUMN tasks.task_id    IS 'タスクID（自動採番）';
COMMENT ON COLUMN tasks.task_name  IS 'タスク名';
COMMENT ON COLUMN tasks.parent_id  IS '親分類ID（タスクが所属する分類ID。未所属はNULL）';
COMMENT ON COLUMN tasks.status     IS 'ステータス';
COMMENT ON COLUMN tasks.user_id    IS 'ユーザID（ログインユーザで絞り込むための情報）';
COMMENT ON COLUMN tasks.created_at IS '登録日時';
COMMENT ON COLUMN tasks.updated_at IS '更新日時（更新時はアプリ側で明示的に設定する）';
