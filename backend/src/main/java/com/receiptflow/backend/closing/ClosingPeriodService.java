package com.receiptflow.backend.closing;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class ClosingPeriodService {
    private final ClosingPeriodRepository repository;

    public ClosingPeriodService(ClosingPeriodRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<ClosingPeriod> getAll() {
        return repository.findAll();
    }

    public ClosingPeriod create(ClosingPeriodRequest request) {
        ClosingPeriod period = new ClosingPeriod(request.startDate(), request.endDate());
        return repository.save(period);
    }

    public ClosingPeriod lock(Long id) {
        ClosingPeriod period = repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Closing period not found"));
        period.lock();
        return period;
    }
}
