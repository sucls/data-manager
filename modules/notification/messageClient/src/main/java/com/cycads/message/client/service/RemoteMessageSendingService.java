package com.cycads.message.client.service;

import com.cycads.message.client.MessageClient;
import com.cycads.message.model.NoticeMessage;
import com.cycads.message.service.MessageSendingService;
import lombok.RequiredArgsConstructor;

/**
 * 远程消息服务实现（通过 OpenFeign 调用 server-notification）
 */
@RequiredArgsConstructor
public class RemoteMessageSendingService implements MessageSendingService {

    private final MessageClient messageClient;

    @Override
    public void send(NoticeMessage noticeMessage) {
        messageClient.send(noticeMessage);
    }
}
