package com.tylin.security.domain.param;

import lombok.Data;

@Data
public class UserLoginParam {
        private String username;
        private String password;
}