package citic.famc.evaluation.repository;

import citic.famc.evaluation.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * 用户Repository
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * 根据用户名查询
     */
    Optional<User> findByUsername(String username);

    /**
     * 根据邮箱查询
     */
    Optional<User> findByEmail(String email);

    /**
     * 根据手机号查询
     */
    Optional<User> findByPhone(String phone);

    /**
     * 用户名是否存在
     */
    boolean existsByUsername(String username);

    /**
     * 邮箱是否存在
     */
    boolean existsByEmail(String email);
}
