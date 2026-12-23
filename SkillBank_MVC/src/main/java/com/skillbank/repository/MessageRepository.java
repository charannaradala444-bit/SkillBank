package com.skillbank.repository;
import com.skillbank.entity.Message;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface MessageRepository extends JpaRepository<Message,Long> {
    List<Message> findByBookingIdOrderByIdAsc(Long bookingId);
}
