package com.cycads.message.controller;

import com.cycads.message.model.NoticeMessage;
import com.cycads.message.service.MessageSendingService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 消息内部接口（供 messageClient 调用）
 */
@RestController
@RequestMapping("/internal/message")
public class MessageInternalController{

    private final MessageSendingService messageSendingService;

    public MessageInternalController(MessageSendingService messageSendingService) {
        this.messageSendingService = messageSendingService;
    }

    @PostMapping("/send")
    public void send(@RequestBody NoticeMessage noticeMessage) {
        messageSendingService.send(noticeMessage);
    }
}
