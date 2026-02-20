package com.receiptflow.backend.closing;

import java.time.LocalDate;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClosingPeriodRepository extends JpaRepository<ClosingPeriod, Long> {
    Optional<ClosingPeriod> findFirstByStartDateLessThanEqualAndEndDateGreaterThanEqual(LocalDate start, LocalDate end);
}
