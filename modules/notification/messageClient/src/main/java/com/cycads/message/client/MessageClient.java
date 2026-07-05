package com.cycads.message.client;

import com.cycads.message.model.NoticeMessage;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * 消息服务内部接口 Feign 客户端
 */
@FeignClient(name = "${message.client.server:server-notification}", path = "/internal/message", contextId = "messageClient")
public interface MessageClient {

    @PostMapping("/send")
    void send(@RequestBody NoticeMessage noticeMessage);
}
