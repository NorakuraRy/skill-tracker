# ============================================================
# 開発環境用 PostgreSQL DDL 実行スクリプト
# 実行順序: 00_drop_tables.sql -> 01_users.sql -> 03_item_types.sql -> 02_items.sql
# ============================================================

# タイポによるバグなどを検知する設定
Set-StrictMode -Version Latest
# エラーで実行が止まるようにするための設定
$ErrorActionPreference = "Stop"

# 接続設定
$DbHost = if ($env:PGHOST)     { $env:PGHOST }     else { "localhost" }
$DbPort = if ($env:PGPORT)     { $env:PGPORT }     else { "5432" }
$DbName = if ($env:PGDATABASE) { $env:PGDATABASE } else { "skill_tracker_db" }
$DbUser = if ($env:PGUSER)     { $env:PGUSER }     else { "postgres" }

# パスワード認証はpgpass.confで設定している

# SQLファイルが配置してあるディレクトリを指定
$SqlDir = $PSScriptRoot

# 実行するSQLファイル一覧
$SqlFiles = @(
    # 既存テーブルを削除する
    "00_drop_tables.sql",

    # ユーザ → 項目種別 → 項目の順でテーブルを作成する
    "01_users.sql",
    "03_item_types.sql",
    "02_items.sql"
)

# psql コマンドの存在確認
$PsqlCmd = Get-Command psql -ErrorAction SilentlyContinue
if (-not $PsqlCmd) {
    Write-Error "psql コマンドが見つかりません。PostgreSQLのクライアントツールをインストールし、PATHを通してください。"
    exit 1
}

# SQLファイルがUTF-8で書かれているため、psqlのクライアント文字コードをUTF-8に固定
$env:PGCLIENTENCODING = "UTF8"

Write-Host "=== DDL実行開始 ===" -ForegroundColor Cyan
Write-Host "Host: $DbHost | Port: $DbPort | DB: $DbName | User: $DbUser"

foreach ($file in $SqlFiles) {
    $filePath = Join-Path $SqlDir $file

    if (-not (Test-Path -LiteralPath $filePath)) {
        Write-Error "SQLファイルが見つかりません: $filePath"
        exit 1
    }

    Write-Host ""
    Write-Host "実行中: $file ..." -ForegroundColor Yellow

    # SQLエラー時に後続ファイルの実行を停止する
    & psql `
        -h $DbHost `
        -p $DbPort `
        -d $DbName `
        -U $DbUser `
        -v ON_ERROR_STOP=1 `
        -f $filePath

    if ($LASTEXITCODE -ne 0) {
        Write-Error "$file の実行中にエラーが発生しました（終了コード: $LASTEXITCODE）。処理を中断します。"
        exit $LASTEXITCODE
    }

    Write-Host "完了: $file" -ForegroundColor Green
}

Write-Host ""
Write-Host "=== すべてのDDLが正常に完了しました ===" -ForegroundColor Cyan
