package com.cycads.notification.repository;

import com.cycads.notification.entity.NotificationRecord;
import com.cycads.notification.model.NotificationScope;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface NotificationRecordRepository extends JpaRepository<NotificationRecord, Long> {

    /**
     * 查询用户的未读通知（广播 + 用户 + 角色）
     */
    @Query("""
            SELECT r FROM NotificationRecord r
            WHERE r.deleted = 0
              AND (r.expireTime IS NULL OR r.expireTime > :now)
              AND (
                  r.scope = 'ALL'
                  OR (r.scope = 'USER' AND r.target = :userId)
                  OR (r.scope = 'ROLE' AND r.target IN :roles)
              )
              AND NOT EXISTS (
                  SELECT un FROM UserNotification un
                  WHERE un.notificationRecordId = r.id
                    AND un.userId = :userId
                    AND un.readStatus = 1
              )
            ORDER BY r.createTime DESC
            """)
    List<NotificationRecord> findUnreadByUser(@Param("userId") String userId,
                                              @Param("roles") List<String> roles,
                                              @Param("now") LocalDateTime now);

    /**
     * 统计未读数量
     */
    @Query("""
            SELECT COUNT(r) FROM NotificationRecord r
            WHERE r.deleted = 0
              AND (r.expireTime IS NULL OR r.expireTime > :now)
              AND (
                  r.scope = 'ALL'
                  OR (r.scope = 'USER' AND r.target = :userId)
                  OR (r.scope = 'ROLE' AND r.target IN :roles)
              )
              AND NOT EXISTS (
                  SELECT un FROM UserNotification un
                  WHERE un.notificationRecordId = r.id
                    AND un.userId = :userId
                    AND un.readStatus = 1
              )
            """)
    long countUnreadByUser(@Param("userId") String userId,
                           @Param("roles") List<String> roles,
                           @Param("now") LocalDateTime now);

    List<NotificationRecord> findByScopeAndDeleted(NotificationScope scope, Integer deleted);
}
