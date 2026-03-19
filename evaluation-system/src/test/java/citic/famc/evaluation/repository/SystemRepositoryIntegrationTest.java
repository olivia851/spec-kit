package citic.famc.evaluation.repository;

import citic.famc.evaluation.entity.System;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.test.context.ActiveProfiles;

import jakarta.persistence.criteria.Predicate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("evaluation")
class SystemRepositoryIntegrationTest {

    @Autowired
    private SystemRepository systemRepository;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    void testSaveAndFind() {
        System system = new System();
        system.setSystemName("测试系统");
        system.setSystemCode("TEST-001");
        system.setDescription("测试描述");
        system.setOwner("测试负责人");
        system.setBusinessType("测试业务");
        system.setCreateTime(LocalDateTime.now());
        system.setUpdateTime(LocalDateTime.now());

        System saved = systemRepository.save(system);
        assertThat(saved.getId()).isNotNull();

        Optional<System> found = systemRepository.findById(saved.getId());
        assertThat(found).isPresent();
        assertThat(found.get().getSystemName()).isEqualTo("测试系统");
    }

    @Test
    void testFindBySystemName() {
        System system = new System();
        system.setSystemName("查询测试系统");
        system.setSystemCode("QUERY-001");
        system.setCreateTime(LocalDateTime.now());
        system.setUpdateTime(LocalDateTime.now());
        entityManager.persist(system);
        entityManager.flush();

        Optional<System> found = systemRepository.findBySystemName("查询测试系统");
        assertThat(found).isPresent();
        assertThat(found.get().getSystemCode()).isEqualTo("QUERY-001");
    }

    @Test
    void testFindBySystemCode() {
        System system = new System();
        system.setSystemName("编码查询系统");
        system.setSystemCode("CODE-001");
        system.setCreateTime(LocalDateTime.now());
        system.setUpdateTime(LocalDateTime.now());
        entityManager.persist(system);
        entityManager.flush();

        Optional<System> found = systemRepository.findBySystemCode("CODE-001");
        assertThat(found).isPresent();
        assertThat(found.get().getSystemName()).isEqualTo("编码查询系统");
    }

    @Test
    void testFindAllWithSpecification() {
        System system1 = new System();
        system1.setSystemName("系统A");
        system1.setSystemCode("SYS-A");
        system1.setCreateTime(LocalDateTime.now());
        system1.setUpdateTime(LocalDateTime.now());
        entityManager.persist(system1);

        System system2 = new System();
        system2.setSystemName("系统B");
        system2.setSystemCode("SYS-B");
        system2.setCreateTime(LocalDateTime.now());
        system2.setUpdateTime(LocalDateTime.now());
        entityManager.persist(system2);
        entityManager.flush();

        Specification<System> spec = (root, query, cb) -> {
            Predicate predicate = cb.like(root.get("systemName"), "%系统%");
            return predicate;
        };

        List<System> results = systemRepository.findAll(spec);
        assertThat(results).hasSize(2);
        assertThat(results).extracting("systemName")
                .containsExactlyInAnyOrder("系统A", "系统B");
    }

    @Test
    void testFindAllWithPagination() {
        for (int i = 1; i <= 15; i++) {
            System system = new System();
            system.setSystemName("分页测试系统" + i);
            system.setSystemCode("PAGE-" + String.format("%03d", i));
            system.setCreateTime(LocalDateTime.now());
            system.setUpdateTime(LocalDateTime.now());
            entityManager.persist(system);
        }
        entityManager.flush();

        Pageable pageable = PageRequest.of(0, 10);
        Page<System> page = systemRepository.findAll(pageable);

        assertThat(page.getContent()).hasSize(10);
        assertThat(page.getTotalElements()).isGreaterThanOrEqualTo(15);
        assertThat(page.getTotalPages()).isGreaterThanOrEqualTo(2);
    }

    @Test
    void testExistsBySystemName() {
        System system = new System();
        system.setSystemName("存在性测试系统");
        system.setSystemCode("EXIST-001");
        system.setCreateTime(LocalDateTime.now());
        system.setUpdateTime(LocalDateTime.now());
        entityManager.persist(system);
        entityManager.flush();

        boolean exists = systemRepository.existsBySystemName("存在性测试系统");
        assertThat(exists).isTrue();

        boolean notExists = systemRepository.existsBySystemName("不存在的系统");
        assertThat(notExists).isFalse();
    }

    @Test
    void testDeleteById() {
        System system = new System();
        system.setSystemName("删除测试系统");
        system.setSystemCode("DELETE-001");
        system.setCreateTime(LocalDateTime.now());
        system.setUpdateTime(LocalDateTime.now());
        System saved = entityManager.persist(system);
        entityManager.flush();

        Long id = saved.getId();
        systemRepository.deleteById(id);
        entityManager.flush();

        Optional<System> deleted = systemRepository.findById(id);
        assertThat(deleted).isNotPresent();
    }
}
