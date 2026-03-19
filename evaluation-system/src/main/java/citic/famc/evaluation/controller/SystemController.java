package citic.famc.evaluation.controller;

import citic.famc.evaluation.common.ResponseResult;
import citic.famc.evaluation.dto.SystemDTO;
import citic.famc.evaluation.entity.System;
import citic.famc.evaluation.service.SystemService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

/**
 * 系统管理控制器
 * 提供系统CRUD操作接口
 */
@Slf4j
@RestController
@RequestMapping("/api/systems")
@RequiredArgsConstructor
public class SystemController {

    private final SystemService systemService;

    /**
     * 获取系统列表 (GET)
     * URL: GET /api/systems?page=1&pageSize=20
     */
    @GetMapping
    public ResponseResult<Page<System>> getSystemList(@RequestParam(defaultValue = "1") int page,
                                                      @RequestParam(defaultValue = "20") int pageSize,
                                                      @RequestParam(required = false) String name,
                                                      @RequestParam(required = false) String code,
                                                      @RequestParam(required = false) String status) {
        log.info("收到获取系统列表请求，参数: page={}, pageSize={}", page, pageSize);

        Page<System> systemPage = systemService.getSystemList(page, pageSize, name, code, status);

        return ResponseResult.success(systemPage);
    }

    /**
     * 获取单个系统详情 (GET)
     * URL: GET /api/systems/{id}
     */
    @GetMapping("/{id}")
    public ResponseResult<System> getSystem(@PathVariable Long id) {
        log.info("收到获取系统详情请求，ID: {}", id);

        System system = systemService.getSystemById(id);

        return ResponseResult.success(system);
    }

    /**
     * 创建系统 (POST)
     * URL: POST /api/systems
     * Body: {"code": "system1", "name": "系统1", "description": "描述"}
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseResult<System> createSystem(@Valid @RequestBody SystemDTO systemDTO) {
        log.info("收到创建系统请求，数据: {}", systemDTO);

        System createdSystem = systemService.createSystem(systemDTO);

        return ResponseResult.success(createdSystem);
    }

    /**
     * 更新系统 (PUT)
     * URL: PUT /api/systems/{id}
     * Body: {"name": "新名称", "description": "新描述"}
     */
    @PutMapping("/{id}")
    public ResponseResult<System> updateSystem(@PathVariable Long id, @Valid @RequestBody SystemDTO systemDTO) {
        log.info("收到更新系统请求，ID: {}, 数据: {}", id, systemDTO);

        System updatedSystem = systemService.updateSystem(id, systemDTO);

        return ResponseResult.success(updatedSystem);
    }

    /**
     * 删除系统 (DELETE)
     * URL: DELETE /api/systems/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseResult<Void> deleteSystem(@PathVariable Long id) {
        log.info("收到删除系统请求，ID: {}", id);

        systemService.deleteSystem(id);

        return ResponseResult.success();
    }
}