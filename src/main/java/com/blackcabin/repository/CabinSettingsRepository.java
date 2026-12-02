package com.blackcabin.repository;

import com.blackcabin.domain.entity.CabinSettings;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CabinSettingsRepository extends JpaRepository<CabinSettings, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from CabinSettings s where s.id = :id")
    Optional<CabinSettings> findByIdForUpdate(@Param("id") Long id);
}
