package com.skillbank.repository;
import com.skillbank.entity.Review;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.List;
public interface ReviewRepository extends JpaRepository<Review,Long> {
    List<Review> findByTeacherIdOrderByIdDesc(Long teacherId);
    boolean existsByBookingId(Long bookingId);
    @Query("select coalesce(avg(r.rating),0),count(r) from Review r where r.teacher.id=:id")
    List<Object[]> stats(@Param("id") Long teacherId);
}
