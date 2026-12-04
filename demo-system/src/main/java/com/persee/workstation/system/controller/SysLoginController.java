package com.persee.workstation.system.controller;

import com.persee.workstation.common.exception.BusinessException;
import com.persee.workstation.common.result.Result;
import com.persee.workstation.infra.audit.AuditLog;
import com.persee.workstation.system.dto.LoginRequest;
import com.persee.workstation.system.service.SysLoginService;
import com.persee.workstation.system.vo.LoginUserInfoVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/system")
@RequiredArgsConstructor
public class SysLoginController {

    private final SysLoginService loginService;

    @PostMapping("/login")
    @AuditLog(value = "用户登录", module = "system")
    public Result<LoginUserInfoVO> login(@RequestBody @Valid LoginRequest body) throws BusinessException {
        return Result.ok(loginService.login(body));
    }


}
