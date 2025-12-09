package com.ultra.common.exception.stampUser;

/**
 * 用户验证码失效
 */
public class StampUserVerifyCodeInvalidException extends StampUserException{
    public StampUserVerifyCodeInvalidException() {
        super("User.verification.code.invalid", null);
    }
}
