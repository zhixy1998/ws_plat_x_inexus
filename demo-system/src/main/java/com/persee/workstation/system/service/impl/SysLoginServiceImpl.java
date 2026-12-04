package com.persee.workstation.system.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.persee.workstation.common.exception.BusinessException;
import com.persee.workstation.common.utils.PasswordUtils;
import com.persee.workstation.infra.security.JwtTokenService;
import com.persee.workstation.system.dto.LoginRequest;
import com.persee.workstation.system.entity.SysUser;
import com.persee.workstation.system.mapper.SysUserMapper;
import com.persee.workstation.system.service.SysLoginService;
import com.persee.workstation.system.vo.LoginUserInfoVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Set;

@Service
@RequiredArgsConstructor
public class SysLoginServiceImpl implements SysLoginService {

    private final SysUserMapper sysUserMapper;

    /** JWT 服务由 demo-infra 自动装配提供，负责生成签名 token */
    private final JwtTokenService jwtTokenService;

    @Override
    public LoginUserInfoVO login(LoginRequest req) throws BusinessException {
        String userName = req.userName();
        if (req.isFastLogin() != null && req.isFastLogin() == 1) {
            userName = "kh-admin";
        }

        SysUser user = sysUserMapper.selectOne(
                Wrappers.<SysUser>lambdaQuery().eq(SysUser::getUserName, userName));

        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        if (user.getStatus() == null || user.getStatus() != 1) {
            throw new BusinessException("用户已被禁用");
        }
        if (req.password() != null && !req.password().isEmpty()
                && !passwordMatches(req.password(), user.getPassword())) {
            throw new BusinessException("用户名或密码错误");
        }

        // 登录成功后签发真正的 JWT。
        // 权限集合暂时为空：当前 SysUser 没有角色/权限字段，
        // 等后续补了 sys_role / sys_permission 表，再把查询到的权限传进来。
        String token = jwtTokenService.generateToken(
                String.valueOf(user.getId()),
                user.getUserName(),
                Set.of("system:user:profile")
        );
        return new LoginUserInfoVO(token, user.getUserName(), user.getNickName());
    }

    /**
     * 优先复用 demo-common 的 BCrypt 工具；同时兼容 demo-legacy 遗留的明文密码。
     */
    private boolean passwordMatches(String rawPassword, String storedPassword) {
        if (storedPassword == null || storedPassword.isBlank()) {
            return false;
        }
        if (storedPassword.startsWith("$2a$") || storedPassword.startsWith("$2b$")
                || storedPassword.startsWith("$2y$")) {
            return PasswordUtils.matches(rawPassword, storedPassword);
        }
        return rawPassword.equals(storedPassword);
    }
}
