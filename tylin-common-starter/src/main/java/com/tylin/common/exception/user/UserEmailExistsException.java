package com.tylin.common.exception.user;

/**
 * 用户不存在异常类
 * 
 * @author reagan
 */
public class UserEmailExistsException extends UserException
{
    private static final long serialVersionUID = 1L;

    public UserEmailExistsException()
    {
        super("user.not.exists", null);
    }


}
