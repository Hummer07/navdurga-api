package com.navdurga.billing.web;

import com.navdurga.billing.dto.BillDto;
import com.navdurga.billing.dto.BillRequest;
import com.navdurga.billing.dto.BillSummaryDto;
import com.navdurga.billing.service.BillService;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/bills")
public class BillController {

    private final BillService service;

    public BillController(BillService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BillDto create(@Valid @RequestBody BillRequest req) {
        return service.create(req);
    }

    @GetMapping
    public List<BillSummaryDto> search(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return service.search(q, date);
    }

    @GetMapping("/{id}")
    public BillDto get(@PathVariable Long id) {
        return service.get(id);
    }

    @PostMapping("/{id}/cancel")
    public BillDto cancel(@PathVariable Long id) {
        return service.cancel(id);
    }
}
