package com.shulv.auth;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

public class AuthRequest {

    @NotBlank(message = "请填写用户名")
    @Size(min = 2, max = 20, message = "用户名需要 2 到 20 位")
    @Pattern(regexp = "^[\\u4e00-\\u9fa5A-Za-z0-9_]+$", message = "用户名只能包含中文、字母、数字和下划线")
    public String username;

    @NotBlank(message = "请填写密码")
    @Size(min = 6, max = 32, message = "密码需要 6 到 32 位")
    public String password;
}
