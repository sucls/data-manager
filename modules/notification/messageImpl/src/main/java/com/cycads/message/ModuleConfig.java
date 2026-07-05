package com.cycads.message;

import com.cycads.common.base.repository.BaseRepository;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.TaskDecorator;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * 消息模块统一配置：负责 JPA 扫描、Repository 扫描、组件扫描以及加载其他模块相关 Bean
 */
@Configuration("message.config")
@EnableJpaRepositories(basePackages = "com.cycads.message.repository", repositoryBaseClass = BaseRepository.class)
@EntityScan(basePackages = "com.cycads.message.entity")
@ComponentScan(basePackages = "com.cycads.message")
public class ModuleConfig {

    /**
     *
     * @return
     */
    @Bean
    public ThreadPoolTaskExecutor messageThreadPoolTaskExecutor(){
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setThreadNamePrefix("message-");
        executor.setCorePoolSize(10);
        executor.setMaxPoolSize(50);
        executor.setQueueCapacity(200);
        executor.setKeepAliveSeconds(60);
        executor.setTaskDecorator(new TaskDecorator() {
            @Override
            public Runnable decorate(Runnable runnable) {
                // 1. 捕获主线程当前安全上下文
                SecurityContext context = SecurityContextHolder.getContext();
                return () -> {
                    try {
                        // 2. 子线程绑定主线程上下文
                        SecurityContextHolder.setContext(context);
                        runnable.run();
                    } finally {
                        // 3. 清理，防止线程复用上下文污染
                        SecurityContextHolder.clearContext();
                    }
                };
            }
        });
        return executor;
    }
}
