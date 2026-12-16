package com.example.skilltracker.exception;

import org.springframework.http.HttpStatus;

/** エラーメッセージ一覧のうち、項目の登録・更新・取得で使用するもの。 */
public enum ItemErrorCode {
    ERR_COM_001(HttpStatus.BAD_REQUEST, "{0}が入力されていません。"),
    ERR_COM_002(HttpStatus.BAD_REQUEST, "{0}は{1}文字以下で設定してください。"),
    ERR_COM_004(HttpStatus.INTERNAL_SERVER_ERROR, "システムエラーが発生しました。時間をおいて再度お試しください。"),
    ERR_ITEM_001(HttpStatus.BAD_REQUEST, "該当する分類を親に持つ項目が存在します。"),
    ERR_ITEM_003(HttpStatus.BAD_REQUEST, "分類項目の場合、項目名は重複しないものを設定してください。"),
    ERR_ITEM_004(HttpStatus.NOT_FOUND, "対象の項目が存在しません。");

    private final HttpStatus status;
    private final String template;

    ItemErrorCode(HttpStatus status, String template) {
        this.status = status;
        this.template = template;
    }

    public HttpStatus getStatus() {
        return status;
    }

    /** テンプレートの {0}, {1}... に引数を展開する。 */
    public String format(Object... args) {
        String message = template;
        for (int i = 0; i < args.length; i++) {
            message = message.replace("{" + i + "}", String.valueOf(args[i]));
        }
        return message;
    }
}
