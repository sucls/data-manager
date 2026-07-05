package com.cycads.message.repository;

import com.cycads.common.base.repository.IRepository;
import com.cycads.message.entity.MessageUser;

import java.util.Optional;

public interface MessageUserRepository extends IRepository<MessageUser, Long> {

    Optional<MessageUser> findByUserIdAndMessageId(String userId, Long messageId);
}
