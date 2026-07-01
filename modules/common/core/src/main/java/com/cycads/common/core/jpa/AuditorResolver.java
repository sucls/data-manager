package com.cycads.common.core.jpa;

import org.springframework.data.domain.AuditorAware;

import java.util.Optional;

/**
 * Auditor 解析器 SPI
 *
 * @see AuditorAware
 */
@FunctionalInterface
public interface AuditorResolver {

    /**
     * 从认证信息中解析 auditor（操作者标识）
     *
     * @return 解析出的 auditor，如果此 resolver 不适用于该认证类型则返回 empty
     */
    Optional<String> resolveAuditor();
}
