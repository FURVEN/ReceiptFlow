package com.receiptflow.backend.closing;

import jakarta.validation.Valid;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/closing-periods")
public class ClosingPeriodController {
    private final ClosingPeriodService service;

    public ClosingPeriodController(ClosingPeriodService service) {
        this.service = service;
    }

    @GetMapping
    public List<ClosingPeriodResponse> list() {
        return service.getAll().stream()
                .map(ClosingPeriodResponse::from)
                .collect(Collectors.toList());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ClosingPeriodResponse create(@Valid @RequestBody ClosingPeriodRequest request) {
        return ClosingPeriodResponse.from(service.create(request));
    }

    @PostMapping("/{id}/lock")
    public ClosingPeriodResponse lock(@PathVariable Long id) {
        return ClosingPeriodResponse.from(service.lock(id));
    }
}
