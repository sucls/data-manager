package com.cycads.common.remote.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.Map;

/**
 * RemoteProxy属性
 */
@Getter
@Setter
@ConfigurationProperties(prefix = "remote.proxy")
public class RemoteProxyProperties {

    private Map<String, Server> servers;

    @Getter
    @Setter
    public static class Server {
        /**
         * 正则
         */
        private String path;

        private String target;

        private String name;

    }

}
