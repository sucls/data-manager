package com.cycads.message.service.impl;


import com.cycads.message.model.NoticeMessage;
import com.cycads.message.service.MessageSender;
import com.cycads.message.service.MessageSendingService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author sucl
 * @date 2026/7/5 13:58
 * @since 1.0.0
 */
@Component
@Slf4j
public class MessageSendingDispatcher implements MessageSendingService {

    private List<MessageSender> messageSenders;

    @Autowired(required = false)
    public MessageSendingDispatcher(List<MessageSender> messageSenders) {
        this.messageSenders = messageSenders;
    }

    @Override
    public void send(NoticeMessage noticeMessage) {
        if( messageSenders == null || messageSenders.isEmpty() ){
            log.warn("No MessageSender found, please check your configuration.");
            return;
        }

        for (MessageSender messageSender : messageSenders) {
            if( messageSender.support(noticeMessage) ){
                messageSender.send(noticeMessage);
                return;
            }
        }
        log.warn("No MessageSender found for message: {}", noticeMessage.getChannel());
    }

}
