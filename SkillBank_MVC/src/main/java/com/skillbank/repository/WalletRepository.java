package com.skillbank.repository;
import com.skillbank.entity.WalletEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface WalletRepository extends JpaRepository<WalletEntry,Long> {
    List<WalletEntry> findByUserIdOrderByIdDesc(Long userId);
}
