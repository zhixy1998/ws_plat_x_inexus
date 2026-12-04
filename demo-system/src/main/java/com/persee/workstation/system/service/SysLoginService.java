package com.persee.workstation.system.service;

import com.persee.workstation.common.exception.BusinessException;
import com.persee.workstation.system.dto.LoginRequest;
import com.persee.workstation.system.vo.LoginUserInfoVO;

public interface SysLoginService {
    LoginUserInfoVO login(LoginRequest request) throws BusinessException;
}
