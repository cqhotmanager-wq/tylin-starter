package com.tylin.common.exception.user;

/**
 * 用户不存在异常类
 * 
 * @author reagan
 */
public class UserUsernameExistsException extends UserException
{
    private static final long serialVersionUID = 1L;

    public UserUsernameExistsException()
    {
        super("user.not.exists", null);
    }


}
