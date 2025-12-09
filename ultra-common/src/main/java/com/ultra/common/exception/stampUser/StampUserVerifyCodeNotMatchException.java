package com.ultra.common.exception.stampUser;

/**
 * 用户验证码不匹配
 */
public class StampUserVerifyCodeNotMatchException extends StampUserException{
    public StampUserVerifyCodeNotMatchException() {
        super("User.verification.code.not.match", null);
    }
}
