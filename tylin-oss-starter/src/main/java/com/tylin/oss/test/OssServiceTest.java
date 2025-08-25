package com.tylin.oss.test;

import com.tylin.oss.service.OssService;
import com.tylin.oss.util.OssUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * OSS服务测试类
 * 用于验证配置和基本功能
 */
@Slf4j
@Component
public class OssServiceTest implements CommandLineRunner {

    @Autowired
    private OssService ossService;

    @Autowired
    private OssUtil ossUtil;

    @Override
    public void run(String... args) throws Exception {
        log.info("=== OSS服务测试开始 ===");
        
        try {
            // 测试获取OSS类型
            String ossType = ossService.getOssType();
            log.info("当前OSS类型: {}", ossType);
            
            // 测试工具类
            String utilOssType = ossUtil.getCurrentOssType();
            log.info("工具类获取的OSS类型: {}", utilOssType);
            
            // 验证类型一致性
            if (!ossType.equals(utilOssType)) {
                log.warn("OSS类型不一致: {} vs {}", ossType, utilOssType);
            } else {
                log.info("OSS类型验证通过");
            }
            
            log.info("=== OSS服务测试完成 ===");
            
        } catch (Exception e) {
            log.error("OSS服务测试失败", e);
        }
    }
}
