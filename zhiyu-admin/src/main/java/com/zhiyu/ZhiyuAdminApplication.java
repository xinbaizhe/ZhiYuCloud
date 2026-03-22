package com.zhiyu;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.data.elasticsearch.ElasticsearchDataAutoConfiguration;
import org.springframework.boot.autoconfigure.elasticsearch.ElasticsearchRestClientAutoConfiguration;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * 智舆云 - 舆情监测分析系统 - 主应用
 */
@SpringBootApplication(scanBasePackages = "com.zhiyu",
        exclude = {
                ElasticsearchDataAutoConfiguration.class,
                ElasticsearchRestClientAutoConfiguration.class
        })
@EnableAsync
@EnableScheduling
@EnableTransactionManagement
@EnableMongoRepositories(basePackages = "com.zhiyu.mapper")
public class ZhiyuAdminApplication {

    public static void main(String[] args) {
        SpringApplication.run(ZhiyuAdminApplication.class, args);
    }
}
