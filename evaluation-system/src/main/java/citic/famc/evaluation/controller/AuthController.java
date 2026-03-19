package citic.famc.evaluation.controller;

import citic.famc.evaluation.common.ResponseResult;
import citic.famc.evaluation.dto.LoginRequest;
import citic.famc.evaluation.dto.LoginResponse;
import citic.famc.evaluation.entity.User;
import citic.famc.evaluation.exception.BusinessException;
import citic.famc.evaluation.exception.ErrorCode;
import citic.famc.evaluation.repository.UserRepository;
import citic.famc.evaluation.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 认证控制器
 * 提供登录、刷新Token等接口
 */
@Slf4j
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;
    private final UserDetailsService userDetailsService;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    private static final int MAX_LOGIN_FAILED_ATTEMPTS = 5;
    private static final long LOCK_TIME_DURATION = 30 * 60; // 30分钟

    /**
     * 用户登录
     */
    @PostMapping("/login")
    public ResponseResult<LoginResponse> login(@Valid @RequestBody LoginRequest loginRequest) {
        log.info("[用户登录] username={}", loginRequest.getUsername());

        User user = userRepository.findByUsername(loginRequest.getUsername())
                .orElseThrow(() -> {
                    log.error("[登录失败] 用户不存在: {}", loginRequest.getUsername());
                    return new BusinessException(ErrorCode.AUTH_ERROR, "用户名或密码错误");
                });

        // 检查账户是否被锁定
        if (!user.isAccountNonLocked()) {
            if (shouldUnlock(user)) {
                // 解锁账户
                unlockUser(user);
            } else {
                log.error("[登录失败] 账户被锁定: {}", loginRequest.getUsername());
                throw new BusinessException(ErrorCode.ACCOUNT_LOCKED, "账户已被锁定，请30分钟后再试");
            }
        }

        try {
            // 验证密码
            if (!passwordEncoder.matches(loginRequest.getPassword(), user.getPassword())) {
                // 密码错误，增加失败次数
                handleLoginFailure(user);
                log.error("[登录失败] 密码错误: {}", loginRequest.getUsername());
                throw new BusinessException(ErrorCode.AUTH_ERROR, "用户名或密码错误");
            }

            // 登录成功
            handleLoginSuccess(user);

            // 认证
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginRequest.getUsername(),
                            loginRequest.getPassword()
                    )
            );

            SecurityContextHolder.getContext().setAuthentication(authentication);

            // 生成Token
            UserDetails userDetails = userDetailsService.loadUserByUsername(loginRequest.getUsername());
            String token = jwtTokenProvider.generateToken(userDetails);
            String refreshToken = jwtTokenProvider.generateRefreshToken(userDetails);

            LoginResponse loginResponse = LoginResponse.builder()
                    .token(token)
                    .tokenType("Bearer")
                    .userId(user.getId())
                    .username(user.getUsername())
                    .realName(user.getRealName())
                    .roles(new ArrayList<>(user.getRoles()))
                    .expiresIn(jwtTokenProvider.getExpiration() / 1000)
                    .build();

            log.info("[登录成功] username={}", loginRequest.getUsername());
            return ResponseResult.success(loginResponse);

        } catch (BadCredentialsException e) {
            handleLoginFailure(user);
            log.error("[登录失败] 认证异常: {}", loginRequest.getUsername(), e);
            throw new BusinessException(ErrorCode.AUTH_ERROR, "用户名或密码错误");
        }
    }

    /**
     * 刷新Token
     */
    @PostMapping("/refresh")
    public ResponseResult<LoginResponse> refreshToken(@RequestHeader("Authorization") String refreshToken) {
        log.info("[刷新Token]");

        if (refreshToken == null || !refreshToken.startsWith("Bearer ")) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "Refresh Token无效");
        }

        String token = refreshToken.substring(7);

        if (!jwtTokenProvider.validateToken(token)) {
            throw new BusinessException(ErrorCode.TOKEN_EXPIRED, "Token已过期");
        }

        String username = jwtTokenProvider.getUsernameFromToken(token);
        UserDetails userDetails = userDetailsService.loadUserByUsername(username);
        String newToken = jwtTokenProvider.refreshToken(token);

        LoginResponse loginResponse = LoginResponse.builder()
                .token(newToken)
                .tokenType("Bearer")
                .expiresIn(jwtTokenProvider.getExpiration() / 1000)
                .build();

        return ResponseResult.success(loginResponse);
    }

    /**
     * 获取当前用户信息
     */
    @GetMapping("/me")
    public ResponseResult<User> getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new BusinessException(ErrorCode.RESOURCE_NOT_FOUND, "用户不存在"));
        
        return ResponseResult.success(user);
    }

    /**
     * 登出
     */
    @PostMapping("/logout")
    public ResponseResult<Void> logout() {
        log.info("[用户登出]");
        SecurityContextHolder.clearContext();
        return ResponseResult.success();
    }

    /**
     * 处理登录失败
     */
    private void handleLoginFailure(User user) {
        user.setLoginFailedCount(user.getLoginFailedCount() + 1);
        
        if (user.getLoginFailedCount() >= MAX_LOGIN_FAILED_ATTEMPTS) {
            user.setStatus(User.Status.LOCKED);
            user.setLockTime(LocalDateTime.now());
            log.warn("[账户锁定] username={}, 失败次数={}", user.getUsername(), user.getLoginFailedCount());
        }
        
        userRepository.save(user);
    }

    /**
     * 处理登录成功
     */
    private void handleLoginSuccess(User user) {
        user.setLoginFailedCount(0);
        user.setStatus(User.Status.ACTIVE);
        user.setLastLoginTime(LocalDateTime.now());
        userRepository.save(user);
    }

    /**
     * 检查是否应该解锁账户
     */
    private boolean shouldUnlock(User user) {
        if (user.getLockTime() == null) {
            return true;
        }
        
        LocalDateTime unlockTime = user.getLockTime().plusSeconds(LOCK_TIME_DURATION);
        return LocalDateTime.now().isAfter(unlockTime);
    }

    /**
     * 解锁用户账户
     */
    private void unlockUser(User user) {
        user.setStatus(User.Status.ACTIVE);
        user.setLoginFailedCount(0);
        user.setLockTime(null);
        userRepository.save(user);
        log.info("[账户解锁] username={}", user.getUsername());
    }
}
