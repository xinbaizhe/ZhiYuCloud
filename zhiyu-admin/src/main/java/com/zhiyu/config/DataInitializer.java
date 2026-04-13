package com.zhiyu.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zhiyu.entity.config.SysPermission;
import com.zhiyu.entity.config.SysRole;
import com.zhiyu.entity.config.SysRolePermission;
import com.zhiyu.entity.config.SysUser;
import com.zhiyu.entity.config.SysUserRole;
import com.zhiyu.mapper.SysPermissionMapper;
import com.zhiyu.mapper.SysRoleMapper;
import com.zhiyu.mapper.SysRolePermissionMapper;
import com.zhiyu.mapper.SysUserMapper;
import com.zhiyu.mapper.SysUserRoleMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 数据初始化器 - 应用启动时初始化基础数据
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements ApplicationRunner {

    private final SysUserMapper sysUserMapper;
    private final SysRoleMapper sysRoleMapper;
    private final SysPermissionMapper sysPermissionMapper;
    private final SysUserRoleMapper sysUserRoleMapper;
    private final SysRolePermissionMapper sysRolePermissionMapper;
    private final PasswordEncoder passwordEncoder;

    @Value("${security.login.default-password}")
    private String defaultAdminPassword;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        log.info("========== 开始初始化数据 ==========");
        initializeRoles();
        initializePermissions();
        initializeAdminUser();
        initializeUserRoles();
        initializeRolePermissions();
        log.info("========== 数据初始化完成 ==========");
    }

    private void initializeRoles() {
        // 检查是否已初始化
        long count = sysRoleMapper.selectCount(null);
        if (count > 0) {
            log.info("角色数据已存在，跳过初始化");
            return;
        }

        log.info("初始化角色数据...");

        // 批量插入角色
        SysRole superAdmin = SysRole.builder().roleCode("SUPER_ADMIN").roleName("超级管理员").description("系统超级管理员，拥有所有权限").status(1).build();
        SysRole admin = SysRole.builder().roleCode("ADMIN").roleName("管理员").description("系统管理员，拥有大部分权限").status(1).build();
        SysRole user = SysRole.builder().roleCode("USER").roleName("普通用户").description("普通用户，仅有查看权限").status(1).build();

        sysRoleMapper.insert(superAdmin);
        sysRoleMapper.insert(admin);
        sysRoleMapper.insert(user);

        log.info("角色数据初始化完成");
    }

    private void initializePermissions() {
        // 检查是否已初始化
        long count = sysPermissionMapper.selectCount(null);
        if (count > 0) {
            log.info("权限数据已存在，跳过初始化");
            return;
        }

        log.info("初始化权限数据...");

        // 使用Map来跟踪permission_code和ID的映射关系
        Map<String, Long> permissionIdMap = new HashMap<>();

        // 第一批：顶级菜单（不依赖其他权限）
        SysPermission dashboard = SysPermission.builder().permissionCode("dashboard").permissionName("监控大屏").parentId(0L).permissionType("menu").path("/").component("dashboard/index").icon("Monitor").sortOrder(1).status(1).build();
        sysPermissionMapper.insert(dashboard);
        permissionIdMap.put("dashboard", dashboard.getId());

        SysPermission sentiment = SysPermission.builder().permissionCode("sentiment").permissionName("舆情管理").parentId(0L).permissionType("menu").path("/sentiment").component("sentiment/index").icon("Document").sortOrder(2).status(1).build();
        sysPermissionMapper.insert(sentiment);
        permissionIdMap.put("sentiment", sentiment.getId());

        SysPermission report = SysPermission.builder().permissionCode("report").permissionName("报告管理").parentId(0L).permissionType("menu").path("/report").component("report/index").icon("DocumentCopy").sortOrder(3).status(1).build();
        sysPermissionMapper.insert(report);
        permissionIdMap.put("report", report.getId());

        SysPermission crawler = SysPermission.builder().permissionCode("crawler").permissionName("爬虫管理").parentId(0L).permissionType("menu").path("/crawler").component("crawler/index").icon("Connection").sortOrder(4).status(1).build();
        sysPermissionMapper.insert(crawler);
        permissionIdMap.put("crawler", crawler.getId());

        SysPermission alert = SysPermission.builder().permissionCode("alert").permissionName("告警管理").parentId(0L).permissionType("menu").path("/alert").component("alert/index").icon("Bell").sortOrder(4).status(1).build();
        sysPermissionMapper.insert(alert);
        permissionIdMap.put("alert", alert.getId());

        SysPermission system = SysPermission.builder().permissionCode("system").permissionName("系统管理").parentId(0L).permissionType("menu").path("/system").component("system/index").icon("Setting").sortOrder(6).status(1).build();
        sysPermissionMapper.insert(system);
        permissionIdMap.put("system", system.getId());

        // 第二批：子菜单（依赖父菜单的ID）
        // 舆情子菜单
        Long sentimentId = permissionIdMap.get("sentiment");
        SysPermission sentimentList = SysPermission.builder().permissionCode("sentiment:list").permissionName("舆情列表").parentId(sentimentId).permissionType("menu").path("/sentiment/list").component("sentiment/list").sortOrder(1).status(1).build();
        sysPermissionMapper.insert(sentimentList);

        SysPermission sentimentDetail = SysPermission.builder().permissionCode("sentiment:detail").permissionName("舆情详情").parentId(sentimentId).permissionType("menu").path("/sentiment/detail").component("sentiment/detail").sortOrder(2).status(1).build();
        sysPermissionMapper.insert(sentimentDetail);

        // 报告子菜单（按钮权限）
        Long reportId = permissionIdMap.get("report");
        SysPermission reportGenerate = SysPermission.builder().permissionCode("report:generate").permissionName("生成报告").parentId(reportId).permissionType("button").sortOrder(1).status(1).build();
        sysPermissionMapper.insert(reportGenerate);

        SysPermission reportDownload = SysPermission.builder().permissionCode("report:download").permissionName("下载报告").parentId(reportId).permissionType("button").sortOrder(2).status(1).build();
        sysPermissionMapper.insert(reportDownload);

        // 爬虫子菜单
        Long crawlerId = permissionIdMap.get("crawler");
        SysPermission crawlerStart = SysPermission.builder().permissionCode("crawler:start").permissionName("启动爬虫").parentId(crawlerId).permissionType("button").sortOrder(1).status(1).build();
        sysPermissionMapper.insert(crawlerStart);

        SysPermission crawlerStop = SysPermission.builder().permissionCode("crawler:stop").permissionName("停止爬虫").parentId(crawlerId).permissionType("button").sortOrder(2).status(1).build();
        sysPermissionMapper.insert(crawlerStop);

        SysPermission crawlerConfig = SysPermission.builder().permissionCode("crawler:config").permissionName("爬虫配置").parentId(crawlerId).permissionType("menu").path("/crawler/config").component("crawler/config").sortOrder(3).status(1).build();
        sysPermissionMapper.insert(crawlerConfig);

        // 系统管理子菜单
        Long systemId = permissionIdMap.get("system");
        SysPermission systemUser = SysPermission.builder().permissionCode("system:user").permissionName("用户管理").parentId(systemId).permissionType("menu").path("/system/user").component("system/user").sortOrder(1).status(1).build();
        sysPermissionMapper.insert(systemUser);
        permissionIdMap.put("system:user", systemUser.getId());

        SysPermission systemRole = SysPermission.builder().permissionCode("system:role").permissionName("角色管理").parentId(systemId).permissionType("menu").path("/system/role").component("system/role").sortOrder(2).status(1).build();
        sysPermissionMapper.insert(systemRole);
        permissionIdMap.put("system:role", systemRole.getId());

        SysPermission systemMenu = SysPermission.builder().permissionCode("system:menu").permissionName("菜单管理").parentId(systemId).permissionType("menu").path("/system/menu").component("system/menu").sortOrder(3).status(1).build();
        sysPermissionMapper.insert(systemMenu);
        permissionIdMap.put("system:menu", systemMenu.getId());

        SysPermission systemConfig = SysPermission.builder().permissionCode("system:config").permissionName("系统配置").parentId(systemId).permissionType("menu").path("/system/config").component("system/config").sortOrder(4).status(1).build();
        sysPermissionMapper.insert(systemConfig);

        SysPermission systemLog = SysPermission.builder().permissionCode("system:log").permissionName("操作日志").parentId(systemId).permissionType("menu").path("/system/log").component("system/log").sortOrder(5).status(1).build();
        sysPermissionMapper.insert(systemLog);

        log.info("权限数据初始化完成，共 {} 条", sysPermissionMapper.selectCount(null));
    }

    private void initializeAdminUser() {
        // 检查admin用户是否已存在
        SysUser existingAdmin = sysUserMapper.selectByUsername("admin");
        if (existingAdmin != null) {
            log.info("管理员用户已存在，跳过初始化");
            return;
        }

        log.info("初始化管理员用户...");

        SysUser admin = SysUser.builder()
                .username("admin")
                .password(passwordEncoder.encode(defaultAdminPassword))
                .nickname("系统管理员")
                .email("admin@zhiyucloud.com")
                .status(1)
                .build();

        sysUserMapper.insert(admin);
        log.info("管理员用户初始化完成");
    }

    private void initializeUserRoles() {
        // 检查是否已分配角色
        long count = sysUserRoleMapper.selectCount(null);
        if (count > 0) {
            log.info("用户角色关联数据已存在，跳过初始化");
            return;
        }

        log.info("初始化用户角色关联...");

        // 获取admin用户和SUPER_ADMIN角色
        SysUser admin = sysUserMapper.selectByUsername("admin");
        if (admin == null) {
            log.warn("admin用户不存在，跳过用户角色关联初始化");
            return;
        }

        SysRole superAdmin = sysRoleMapper.selectOne(new LambdaQueryWrapper<SysRole>().eq(SysRole::getRoleCode, "SUPER_ADMIN"));
        if (superAdmin == null) {
            log.warn("SUPER_ADMIN角色不存在，跳过用户角色关联初始化");
            return;
        }

        SysUserRole userRole = SysUserRole.builder()
                .userId(admin.getId())
                .roleId(superAdmin.getId())
                .build();

        sysUserRoleMapper.insert(userRole);
        log.info("用户角色关联初始化完成");
    }

    private void initializeRolePermissions() {
        // 检查是否已分配权限
        long count = sysRolePermissionMapper.selectCount(null);
        if (count > 0) {
            log.info("角色权限关联数据已存在，跳过初始化");
            return;
        }

        log.info("初始化角色权限关联...");

        // 获取SUPER_ADMIN角色
        SysRole superAdmin = sysRoleMapper.selectOne(new LambdaQueryWrapper<SysRole>().eq(SysRole::getRoleCode, "SUPER_ADMIN"));
        if (superAdmin == null) {
            log.warn("SUPER_ADMIN角色不存在，跳过角色权限关联初始化");
            return;
        }

        // 获取所有权限
        List<SysPermission> allPermissions = sysPermissionMapper.selectList(null);

        // 超级管理员拥有所有权限
        for (SysPermission permission : allPermissions) {
            SysRolePermission rolePermission = SysRolePermission.builder()
                    .roleId(superAdmin.getId())
                    .permissionId(permission.getId())
                    .build();
            sysRolePermissionMapper.insert(rolePermission);
        }

        // 获取ADMIN角色（除system管理外的权限）
        SysRole admin = sysRoleMapper.selectOne(new LambdaQueryWrapper<SysRole>().eq(SysRole::getRoleCode, "ADMIN"));
        if (admin != null) {
            for (SysPermission permission : allPermissions) {
                if (!permission.getPermissionCode().startsWith("system:")) {
                    SysRolePermission rolePermission = SysRolePermission.builder()
                            .roleId(admin.getId())
                            .permissionId(permission.getId())
                            .build();
                    sysRolePermissionMapper.insert(rolePermission);
                }
            }
        }

        // 获取USER角色（仅有查看权限）
        SysRole user = sysRoleMapper.selectOne(new LambdaQueryWrapper<SysRole>().eq(SysRole::getRoleCode, "USER"));
        if (user != null) {
            for (SysPermission permission : allPermissions) {
                String code = permission.getPermissionCode();
                if (code.equals("dashboard") || code.equals("sentiment") || code.equals("sentiment:list") ||
                    code.equals("sentiment:detail") || code.equals("report") || code.equals("report:download")) {
                    SysRolePermission rolePermission = SysRolePermission.builder()
                            .roleId(user.getId())
                            .permissionId(permission.getId())
                            .build();
                    sysRolePermissionMapper.insert(rolePermission);
                }
            }
        }

        log.info("角色权限关联初始化完成");
    }
}
