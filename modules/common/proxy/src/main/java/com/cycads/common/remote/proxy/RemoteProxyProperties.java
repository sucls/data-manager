package com.cycads.common.remote.proxy;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.Map;

@Data
@ConfigurationProperties(prefix = "web.proxy")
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
