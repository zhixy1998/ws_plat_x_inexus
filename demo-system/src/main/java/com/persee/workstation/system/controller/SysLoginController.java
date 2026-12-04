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
import com.persee.workstation.infra.security.LoginUser;
import com.persee.workstation.infra.security.LoginUserContext;
import com.persee.workstation.infra.security.RequirePermission;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.Map;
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
    /**
     * 获取当前登录用户信息。
     * 必须携带有效 JWT：Authorization: Bearer <token>
     * 没 token / token 无效 / token 里没有对应权限，都会被统一拦截。
     */
    @GetMapping("/profile")
    @RequirePermission("system:user:profile")
    @AuditLog(value = "查询当前用户信息", module = "system")
    public Result<Map<String, Object>> profile() {
        LoginUser user = LoginUserContext.get();
        return Result.ok(Map.of(
                "userId", user.getUserId(),
                "userName", user.getUserName()
        ));
    }
}
