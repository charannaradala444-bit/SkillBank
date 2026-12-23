package com.skillbank.repository;
import com.skillbank.entity.Notification;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.List;
public interface NotificationRepository extends JpaRepository<Notification,Long> {
    List<Notification> findTop100ByUserIdOrderByIdDesc(Long userId);
    long countByUserIdAndSeenFalse(Long userId);
    @Modifying
    @Query("update Notification n set n.seen=true where n.user.id=:id")
    int markRead(@Param("id") Long userId);
}
