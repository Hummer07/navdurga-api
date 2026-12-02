package com.navdurga.billing.web;

import com.navdurga.billing.dto.MovementDto;
import com.navdurga.billing.service.ProductService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/stock")
public class StockController {

    private final ProductService service;

    public StockController(ProductService service) {
        this.service = service;
    }

    @GetMapping("/movements")
    public List<MovementDto> movements(@RequestParam(defaultValue = "100") int limit) {
        return service.recentMovements(limit);
    }
}
