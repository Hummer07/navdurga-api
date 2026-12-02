package com.navdurga.billing.web;

import com.navdurga.billing.dto.ProductDto;
import com.navdurga.billing.dto.ProductRequest;
import com.navdurga.billing.dto.RateRequest;
import com.navdurga.billing.dto.StockAddRequest;
import com.navdurga.billing.dto.StockSetRequest;
import com.navdurga.billing.service.ProductService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService service;

    public ProductController(ProductService service) {
        this.service = service;
    }

    @GetMapping
    public List<ProductDto> list() {
        return service.listProducts();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProductDto create(@Valid @RequestBody ProductRequest req) {
        return service.createProduct(req);
    }

    @PatchMapping("/{id}/rate")
    public ProductDto changeRate(@PathVariable Long id, @Valid @RequestBody RateRequest req) {
        return service.updateRate(id, req.rate());
    }

    /** New stock received (purchase). */
    @PostMapping("/{id}/stock/add")
    public ProductDto addStock(@PathVariable Long id, @Valid @RequestBody StockAddRequest req) {
        return service.addStock(id, req.qty(), req.note());
    }

    /** Set the stock to an exact count (manual correction). */
    @PutMapping("/{id}/stock")
    public ProductDto setStock(@PathVariable Long id, @Valid @RequestBody StockSetRequest req) {
        return service.setStock(id, req.stockQty(), req.note());
    }
}
