package com.blackcabin.repository;

import com.blackcabin.domain.entity.Booking;
import com.blackcabin.domain.enums.BookingStatus;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;

public interface BookingRepository extends JpaRepository<Booking, UUID> {

    Optional<Booking> findByRef(String ref);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select b from Booking b where b.ref = :ref")
    Optional<Booking> findByRefForUpdate(@Param("ref") String ref);

    boolean existsByRef(String ref);

    List<Booking> findAllByOrderByCreatedAtDesc();

    List<Booking> findByStatusOrderByCheckInAsc(BookingStatus status);

    List<Booking> findByStatusAndCheckInLessThanAndCheckOutGreaterThan(
            BookingStatus status, LocalDate checkOut, LocalDate checkIn);

    List<Booking> findByStatusAndCheckInGreaterThanEqualOrderByCheckInAsc(
            BookingStatus status, LocalDate from);
}
