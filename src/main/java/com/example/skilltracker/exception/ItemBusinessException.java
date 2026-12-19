package com.example.skilltracker.exception;

/** 項目管理の業務ルール違反・対象なしを表す例外。 */
public class ItemBusinessException extends RuntimeException {

    private final ItemErrorCode errorCode;
    private final transient Object[] args;

    public ItemBusinessException(ItemErrorCode errorCode, Object... args) {
        super(errorCode.format(args));
        this.errorCode = errorCode;
        this.args = args;
    }

    public ItemErrorCode getErrorCode() {
        return errorCode;
    }

    public Object[] getArgs() {
        return args;
    }
}
