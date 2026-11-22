-- ============================================================
-- テーブル削除（開発時の初期化用）
-- 実行後、01_users.sql → 03_item_types.sql → 02_items.sql を再実行すること
--
-- ※ 外部キーの依存関係があるため、作成時と逆の順序（items → item_types → users）で削除する
-- ※ 全データが削除されるため、本番環境では実行しないこと
-- ============================================================

DROP TABLE IF EXISTS items;
DROP TABLE IF EXISTS item_types;
DROP TABLE IF EXISTS users;
