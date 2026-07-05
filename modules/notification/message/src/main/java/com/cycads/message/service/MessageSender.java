package com.cycads.message.service;


import com.cycads.message.model.NoticeMessage;

/**
 * @author sucl
 * @date 2026/7/5 13:59
 * @since 1.0.0
 */
public interface MessageSender {

    boolean support(NoticeMessage noticeMessage);

    void send(NoticeMessage noticeMessage);
}
