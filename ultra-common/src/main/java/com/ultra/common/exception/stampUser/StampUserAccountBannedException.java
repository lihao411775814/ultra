package com.ultra.common.exception.stampUser;

/**
 * 用户账号已被禁用
 */
public class StampUserAccountBannedException extends StampUserException{
    public StampUserAccountBannedException() {
        super("User.account.banned", null);
    }
}
