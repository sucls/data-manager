package com.cycads.message.service;

import com.cycads.common.base.service.BaseService;
import com.cycads.message.entity.Message;
import com.cycads.message.entity.MessageReceiver;
import com.cycads.message.model.NoticeMessage;

import java.util.List;

/**
 * 消息记录基础服务
 */
public interface MessageService extends BaseService<Message, Long> {

    List<MessageReceiver> saveMessageRecordTargets(List<MessageReceiver> recordTargets);

    NoticeMessage asNoticeMessage(Message record);
}
