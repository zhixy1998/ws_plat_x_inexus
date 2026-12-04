package com.persee.workstation.system.vo;

public record LoginUserInfoVO(
        String token,
        String userName,
        String nickName
) {}
