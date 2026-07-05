package com.cycads.message.repository;

import com.cycads.common.base.repository.IRepository;
import com.cycads.message.entity.MessageReceiver;

import java.util.List;

public interface MessageReceiverRepository extends IRepository<MessageReceiver, Long> {

    List<MessageReceiver> findByMessageId(Long messageId);
}
