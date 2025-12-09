package com.ultra.common.exception.stampUser;

import com.ultra.common.exception.base.BaseException;

public class StampUserException extends BaseException {
    private static final long serialVersionUID = 1L;

    public StampUserException(String code, Object[] args)
    {
        super("stampUser", code, args, null);
    }
}
