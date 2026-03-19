package citic.famc.evaluation.security;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;

/**
 * Spring Security配置
 * 提供认证、授权、密码加密等安全配置
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true, securedEnabled = true)
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtTokenProvider jwtTokenProvider;
    private final CustomUserDetailsService customUserDetailsService;

    /**
     * 密码编码器
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * 认证管理器
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    /**
     * CORS配置
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOriginPatterns(Arrays.asList("*")); // 允许所有来源
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(Arrays.asList("*"));
        configuration.setAllowCredentials(true);
        configuration.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    /**
     * Security过滤器链
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                // 禁用CSRF（使用JWT）
                .csrf().disable()

                // 配置CORS
                .cors().configurationSource(corsConfigurationSource()).and()

                // 配置session管理（无状态）
                .sessionManagement()
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS).and()

                // 配置请求授权
                .authorizeHttpRequests(auth -> auth
                        // 公开接口（无需认证）
                        .requestMatchers("/api/auth/ **").permitAll()
                        .requestMatchers("/swagger-ui/**").permitAll()
                        .requestMatchers("/v3/api-docs/**").permitAll()
                        .requestMatchers("/actuator/health").permitAll()

                        // 系统管理（需要ADMIN角色）
                        .requestMatchers(HttpMethod.POST, "/api/systems").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/systems/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/systems/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/systems/**").hasAnyRole("ADMIN", "USER")

                        // 指标管理（需要ADMIN角色）
                        .requestMatchers(HttpMethod.POST, "/api/indicators").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/indicators/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/indicators/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/indicators/**").hasAnyRole("ADMIN", "USER")

                        // 维度管理（需要ADMIN角色）
                        .requestMatchers(HttpMethod.POST, "/api/dimensions").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/dimensions/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/dimensions/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/dimensions/**").hasAnyRole("ADMIN", "USER")

                        // 数据管理（ADMIN可增删改查，USER仅可查询）
                        .requestMatchers(HttpMethod.POST, "/api/data/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/data/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/data/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/data/**").hasAnyRole("ADMIN", "USER")

                        // 计算和对比（需要认证）
                        .requestMatchers("/api/calculation/**").authenticated()
                        .requestMatchers("/api/dashboard/**").authenticated()
                        .requestMatchers("/api/compare/**").authenticated()
                        .requestMatchers("/actuator/**").hasRole("ADMIN")

                        // 其他所有请求需要认证
                        .anyRequest().authenticated()
                )

                // 添加JWT过滤器
                .addFilterBefore(jwtAuthenticationFilter(), UsernamePasswordAuthenticationFilter.class)

                // 配置异常处理
                .exceptionHandling()
                .authenticationEntryPoint((request, response, authException) -> {
                    response.setStatus(401);
                    response.setContentType("application/json;charset=UTF-8");
                    response.getWriter().write("{\"code\":401,\"message\":\"未认证，请先登录\",\"timestamp\": " + System.currentTimeMillis() + "}");
                })
                .accessDeniedHandler((request, response, accessDeniedException) -> {
                    response.setStatus(403);
                    response.setContentType("application/json;charset=UTF-8");
                    response.getWriter().write("{\"code\":403,\"message\":\"权限不足\",\"timestamp\": " + System.currentTimeMillis() + "}");
                });

        return http.build();
    }

    /**
     * JWT认证过滤器
     */
    @Bean
    public JwtAuthenticationFilter jwtAuthenticationFilter() {
        return new JwtAuthenticationFilter(jwtTokenProvider, customUserDetailsService);
    }
}
