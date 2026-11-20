-- ============================================================
-- 01_ユーザテーブル (users)
-- 作成者: 朝倉
-- ============================================================

CREATE TABLE users (
    user_id    SERIAL,
    user_name  VARCHAR(255) NOT NULL,
    password   VARCHAR(255) NOT NULL,
    created_at TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_users PRIMARY KEY (user_id),
    CONSTRAINT uq_users_user_name UNIQUE (user_name)
);

COMMENT ON TABLE  users             IS 'ユーザテーブル';
COMMENT ON COLUMN users.user_id     IS 'ユーザID（自動採番）';
COMMENT ON COLUMN users.user_name   IS 'ユーザ名（一意）';
COMMENT ON COLUMN users.password    IS 'パスワード（Spring Securityによるハッシュ化済みの値）';
COMMENT ON COLUMN users.created_at  IS '登録日時';
COMMENT ON COLUMN users.updated_at  IS '最終更新日時（更新時はアプリ側で明示的に設定する）';
