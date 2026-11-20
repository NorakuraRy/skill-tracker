-- ============================================================
-- テーブル削除（開発時の初期化用）
-- 実行後、01_users.sql → 02_categories.sql → 03_tasks.sql を再実行すること
--
-- ※ 外部キーの依存関係があるため、作成時と逆の順序（tasks → categories → users）で削除する
-- ※ 全データが削除されるため、本番環境では実行しないこと
-- ============================================================

DROP TABLE IF EXISTS tasks;
DROP TABLE IF EXISTS categories;
DROP TABLE IF EXISTS users;
