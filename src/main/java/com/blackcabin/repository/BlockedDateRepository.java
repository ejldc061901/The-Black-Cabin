package com.blackcabin.repository;

import com.blackcabin.domain.entity.BlockedDate;
import com.blackcabin.domain.enums.BlockedDateSource;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BlockedDateRepository extends JpaRepository<BlockedDate, Long> {

    Optional<BlockedDate> findByDate(LocalDate date);

    boolean existsByDate(LocalDate date);

    List<BlockedDate> findByDateBetween(LocalDate start, LocalDate end);

    List<BlockedDate> findByDateGreaterThanEqualOrderByDateAsc(LocalDate start);

    List<BlockedDate> findBySource(BlockedDateSource source);

    void deleteBySource(BlockedDateSource source);
}
