package citic.famc.evaluation.entity;

import lombok.Data;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

/**
 * 用户实体类
 * 支持Spring Security认证
 */
@Entity
@Table(name = "users")
@Data
@EntityListeners(AuditingEntityListener.class)
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 用户名（唯一）
     */
    @Column(nullable = false, unique = true, length = 50)
    private String username;

    /**
     * 密码（BCrypt加密）
     */
    @Column(nullable = false, length = 100)
    private String password;

    /**
     * 邮箱
     */
    @Column(length = 100)
    private String email;

    /**
     * 手机号
     */
    @Column(length = 20)
    private String phone;

    /**
     * 真实姓名
     */
    @Column(length = 50)
    private String realName;

    /**
     * 状态（ACTIVE-启用，LOCKED-锁定）
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Status status = Status.ACTIVE;

    /**
     * 角色（ADMIN-管理员，USER-普通用户）
     */
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "user_roles", joinColumns = @JoinColumn(name = "user_id"))
    @Column(name = "role")
    private Set<String> roles = new HashSet<>();

    /**
     * 登录失败次数
     */
    @Column(nullable = false)
    private Integer loginFailedCount = 0;

    /**
     * 最后登录时间
     */
    private LocalDateTime lastLoginTime;

    /**
     * 锁定时间
     */
    private LocalDateTime lockTime;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Version
    private Long version;

    public enum Status {
        ACTIVE,    // 启用
        LOCKED     // 锁定
    }

    /**
     * 账户是否未锁定
     */
    public boolean isAccountNonLocked() {
        return status != Status.LOCKED;
    }

    /**
     * 账户是否启用
     */
    public boolean isEnabled() {
        return status == Status.ACTIVE;
    }

    /**
     * 是否有指定角色
     */
    public boolean hasRole(String role) {
        return roles.contains(role);
    }

    /**
     * 添加角色
     */
    public void addRole(String role) {
        roles.add(role);
    }

    /**
     * 移除角色
     */
    public void removeRole(String role) {
        roles.remove(role);
    }
}
