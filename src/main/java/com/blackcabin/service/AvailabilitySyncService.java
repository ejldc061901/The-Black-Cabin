package com.blackcabin.service;

import com.blackcabin.domain.entity.BlockedDate;
import com.blackcabin.domain.enums.BlockedDateSource;
import com.blackcabin.repository.BlockedDateRepository;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Calendar mutations for admin use (ISP: separate from read-only availability queries).
 */
@Service
public class AvailabilitySyncService {

    private final BlockedDateRepository repository;
    private final Clock clock;

    public AvailabilitySyncService(BlockedDateRepository repository, Clock clock) {
        this.repository = repository;
        this.clock = clock;
    }

    @Transactional
    public void block(LocalDate date, String reason) {
        if (date == null) {
            throw new IllegalArgumentException("Choose a date to block.");
        }
        if (!repository.existsByDate(date)) {
            repository.save(new BlockedDate(date, reason, BlockedDateSource.ADMIN));
        }
    }

    @Transactional
    public void unblock(LocalDate date) {
        if (date == null) {
            return;
        }
        repository.findByDate(date).ifPresent(repository::delete);
    }

    @Transactional(readOnly = true)
    public List<BlockedDate> upcoming() {
        return repository.findByDateGreaterThanEqualOrderByDateAsc(LocalDate.now(clock));
    }
}
