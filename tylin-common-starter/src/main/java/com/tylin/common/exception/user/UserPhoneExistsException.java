package com.tylin.common.exception.user;

/**
 * 用户不存在异常类
 * 
 * @author reagan
 */
public class UserPhoneExistsException extends UserException
{
    private static final long serialVersionUID = 1L;

    public UserPhoneExistsException()
    {
        super("user.not.exists", null);
    }


}
