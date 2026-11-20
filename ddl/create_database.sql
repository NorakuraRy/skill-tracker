-- ============================================================
-- データベース作成スクリプト（PostgreSQL の管理者ユーザーで実行）
--   例) psql -U postgres -f sql/create_database.sql
-- テーブルはアプリ起動時に db/schema.sql が自動実行されて作成されます。
-- ============================================================
CREATE DATABASE tododb
    ENCODING 'UTF8';
