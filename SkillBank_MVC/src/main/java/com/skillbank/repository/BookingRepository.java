package com.skillbank.repository;
import com.skillbank.entity.Booking;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import java.time.LocalDateTime;
import java.util.*;
public interface BookingRepository extends JpaRepository<Booking,Long> {
    List<Booking> findAllByOrderByIdDesc();
    @Query("select b from Booking b where b.learner.id=:id or b.teacher.id=:id order by b.startTime desc,b.id desc")
    List<Booking> forUser(@Param("id") Long id);
    @Query("select b.learner.id,b.teacher.id from Booking b where b.id=:id")
    List<Object[]> participants(@Param("id") Long id);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select b from Booking b where b.id=:id")
    Optional<Booking> lockById(@Param("id") Long id);
    @Query("select count(b) from Booking b where b.status in ('PENDING','ACCEPTED','DISPUTED') and (b.learner.id in :ids or b.teacher.id in :ids) and b.startTime < :end and b.endTime > :start")
    long conflicts(@Param("ids") List<Long> ids,@Param("start") LocalDateTime start,@Param("end") LocalDateTime end);
    @Query("select count(b) from Booking b where b.status in ('PENDING','ACCEPTED','DISPUTED') and (b.learner.id=:id or b.teacher.id=:id)")
    long ongoing(@Param("id") Long id);
    @Query("select b.teacher.id, count(b), sum(b.duration) from Booking b where b.status='COMPLETED' group by b.teacher.id")
    List<Object[]> teachingTotals();
}
