package com.cycads.notification.repository;

import com.cycads.notification.entity.UserNotification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserNotificationRepository extends JpaRepository<UserNotification, Long> {

    Optional<UserNotification> findByUserIdAndNotificationRecordId(String userId, Long notificationRecordId);
}
