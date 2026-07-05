package com.cycads.message.repository;

import com.cycads.common.base.repository.IRepository;
import com.cycads.message.entity.Message;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface MessageRepository extends IRepository<Message, Long> {

    /**
     * 查询用户的未读消息（广播 + 指定用户 + 指定角色）
     */
    @Query("""
            SELECT r FROM Message r
            WHERE r.deleted = 0
              AND (r.expireTime IS NULL OR r.expireTime > :now)
              AND (
                  NOT EXISTS (
                      SELECT t FROM MessageReceiver t
                      WHERE t.messageId = r.id AND t.deleted = 0
                  )
                  OR EXISTS (
                      SELECT t FROM MessageReceiver t
                      WHERE t.messageId = r.id AND t.deleted = 0
                        AND (
                            (t.targetType = 'USER' AND t.targetValue = :userId)
                            OR (t.targetType = 'ROLE' AND t.targetValue IN :roles)
                        )
                  )
              )
              AND NOT EXISTS (
                  SELECT un FROM MessageUser un
                  WHERE un.messageId = r.id
                    AND un.userId = :userId
                    AND un.readStatus = 1
              )
            ORDER BY r.createTime DESC
            """)
    List<Message> findUnreadByUser(@Param("userId") String userId,
                                   @Param("roles") List<String> roles,
                                   @Param("now") LocalDateTime now);

    /**
     * 统计未读数量
     */
    @Query("""
            SELECT COUNT(r) FROM Message r
            WHERE r.deleted = 0
              AND (r.expireTime IS NULL OR r.expireTime > :now)
              AND (
                  NOT EXISTS (
                      SELECT t FROM MessageReceiver t
                      WHERE t.messageId = r.id AND t.deleted = 0
                  )
                  OR EXISTS (
                      SELECT t FROM MessageReceiver t
                      WHERE t.messageId = r.id AND t.deleted = 0
                        AND (
                            (t.targetType = 'USER' AND t.targetValue = :userId)
                            OR (t.targetType = 'ROLE' AND t.targetValue IN :roles)
                        )
                  )
              )
              AND NOT EXISTS (
                  SELECT un FROM MessageUser un
                  WHERE un.messageId = r.id
                    AND un.userId = :userId
                    AND un.readStatus = 1
              )
            """)
    long countUnreadByUser(@Param("userId") String userId,
                           @Param("roles") List<String> roles,
                           @Param("now") LocalDateTime now);
}
