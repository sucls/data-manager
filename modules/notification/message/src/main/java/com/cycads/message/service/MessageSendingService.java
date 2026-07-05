package com.cycads.message.service;

import com.cycads.message.model.NoticeMessage;

/**
 * 消息发送服务
 */
public interface MessageSendingService {

    /**
     * 发送消息。
     * <p>
     * 根据 {@link NoticeMessage#getChannel()} 路由到对应通道实现，
     * 根据 {@link NoticeMessage#getTargets()} 决定接收对象；列表为空时表示广播。
     */
    void send(NoticeMessage noticeMessage);
}
