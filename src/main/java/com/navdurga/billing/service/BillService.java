package com.navdurga.billing.service;

import com.navdurga.billing.dto.BillDto;
import com.navdurga.billing.dto.BillItemRequest;
import com.navdurga.billing.dto.BillRequest;
import com.navdurga.billing.dto.BillSummaryDto;
import com.navdurga.billing.entity.Bill;
import com.navdurga.billing.entity.BillItem;
import com.navdurga.billing.entity.BillStatus;
import com.navdurga.billing.entity.MovementType;
import com.navdurga.billing.entity.Product;
import com.navdurga.billing.entity.StockMovement;
import com.navdurga.billing.repo.BillRepository;
import com.navdurga.billing.repo.ProductRepository;
import com.navdurga.billing.repo.StockMovementRepository;
import com.navdurga.billing.web.ApiException;
import jakarta.persistence.criteria.Predicate;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BillService {

    private static final int LIST_LIMIT = 200;

    private final BillRepository bills;
    private final ProductRepository products;
    private final StockMovementRepository movements;
    private final JdbcTemplate jdbc;

    public BillService(BillRepository bills, ProductRepository products, StockMovementRepository movements,
                       JdbcTemplate jdbc) {
        this.bills = bills;
        this.products = products;
        this.movements = movements;
        this.jdbc = jdbc;
    }

    /**
     * Saves a bill and deducts stock in ONE transaction: either both happen or neither does.
     * Product rows are locked while we check and deduct, so two people billing at the same moment
     * cannot both sell the last piece.
     */
    @Transactional
    public BillDto create(BillRequest req) {
        BigDecimal subtotal = BigDecimal.ZERO;
        List<BillItem> lines = new ArrayList<>();
        Map<Long, BigDecimal> needed = new TreeMap<>(); // productId -> total qty across all lines

        for (BillItemRequest r : req.items()) {
            BigDecimal qty = r.qty().setScale(2, RoundingMode.HALF_UP);
            BigDecimal rate = r.rate().setScale(2, RoundingMode.HALF_UP);
            BigDecimal amount = qty.multiply(rate).setScale(2, RoundingMode.HALF_UP);
            subtotal = subtotal.add(amount);
            lines.add(new BillItem(r.productId(), clean(r.category()), r.description().trim(), qty, rate, amount));
            if (r.productId() != null) {
                needed.merge(r.productId(), qty, BigDecimal::add);
            }
        }

        BigDecimal discount = req.discount() == null
                ? BigDecimal.ZERO.setScale(2)
                : req.discount().setScale(2, RoundingMode.HALF_UP);
        if (discount.compareTo(subtotal) > 0) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Discount cannot be more than the subtotal.");
        }

        // Lock the products, then verify stock BEFORE changing anything.
        Map<Long, Product> locked = lockProducts(needed.keySet());
        for (Map.Entry<Long, BigDecimal> e : needed.entrySet()) {
            Product p = locked.get(e.getKey());
            if (p.getStockQty().compareTo(e.getValue()) < 0) {
                throw new ApiException(HttpStatus.CONFLICT, "Not enough stock for \"" + p.getName()
                        + "\": need " + e.getValue().stripTrailingZeros().toPlainString()
                        + ", available " + p.getStockQty().stripTrailingZeros().toPlainString() + ".");
            }
        }

        String billNo = nextBillNo();
        Bill bill = new Bill(
                billNo,
                req.date() == null ? LocalDate.now() : req.date(),
                clean(req.customerName()),
                clean(req.mobile()),
                clean(req.address()),
                req.paymentMode() == null || req.paymentMode().isBlank() ? "Cash" : req.paymentMode().trim(),
                subtotal,
                discount,
                subtotal.subtract(discount));
        lines.forEach(bill::addItem);
        bills.save(bill);

        for (Map.Entry<Long, BigDecimal> e : needed.entrySet()) {
            Product p = locked.get(e.getKey());
            p.setStockQty(p.getStockQty().subtract(e.getValue()));
            movements.save(new StockMovement(p, MovementType.SALE, e.getValue().negate(), billNo, null));
        }

        return BillDto.from(bill);
    }

    /** Cancels a bill and puts its stock back. */
    @Transactional
    public BillDto cancel(Long id) {
        Bill bill = bills.findWithItemsById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Bill not found."));
        if (bill.getStatus() == BillStatus.CANCELLED) {
            throw new ApiException(HttpStatus.CONFLICT, "This bill is already cancelled.");
        }

        Map<Long, BigDecimal> back = new TreeMap<>();
        for (BillItem item : bill.getItems()) {
            if (item.getProductId() != null) {
                back.merge(item.getProductId(), item.getQty(), BigDecimal::add);
            }
        }

        Map<Long, Product> locked = lockProducts(back.keySet());
        for (Map.Entry<Long, BigDecimal> e : back.entrySet()) {
            Product p = locked.get(e.getKey());
            p.setStockQty(p.getStockQty().add(e.getValue()));
            movements.save(new StockMovement(p, MovementType.CANCEL_RETURN, e.getValue(), bill.getBillNo(), null));
        }

        bill.setStatus(BillStatus.CANCELLED);
        return BillDto.from(bill);
    }

    @Transactional(readOnly = true)
    public BillDto get(Long id) {
        return bills.findWithItemsById(id)
                .map(BillDto::from)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Bill not found."));
    }

    /** Newest first. Search matches bill number, customer name or mobile; optional exact bill date. */
    @Transactional(readOnly = true)
    public List<BillSummaryDto> search(String q, LocalDate date) {
        Specification<Bill> spec = (root, query, cb) -> {
            List<Predicate> parts = new ArrayList<>();
            if (q != null && !q.isBlank()) {
                String like = "%" + q.trim().toLowerCase() + "%";
                parts.add(cb.or(
                        cb.like(cb.lower(root.<String>get("billNo")), like),
                        cb.like(cb.lower(root.<String>get("customerName")), like),
                        cb.like(root.<String>get("mobile"), like)));
            }
            if (date != null) {
                parts.add(cb.equal(root.get("billDate"), date));
            }
            return cb.and(parts.toArray(new Predicate[0]));
        };
        return bills.findAll(spec, PageRequest.of(0, LIST_LIMIT, Sort.by(Sort.Direction.DESC, "createdAt", "id")))
                .getContent().stream().map(BillSummaryDto::from).toList();
    }

    // ---------- helpers ----------

    private Map<Long, Product> lockProducts(Collection<Long> ids) {
        if (ids.isEmpty()) {
            return Map.of();
        }
        Map<Long, Product> map = new HashMap<>();
        for (Product p : products.findAllForUpdate(ids)) {
            map.put(p.getId(), p);
        }
        if (map.size() != ids.size()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "A selected product no longer exists.");
        }
        return map;
    }

    private String nextBillNo() {
        Long n = jdbc.queryForObject("select nextval('bill_no_seq')", Long.class);
        return String.format("NV-%04d", n);
    }

    private static String clean(String s) {
        return s == null ? "" : s.trim();
    }
}
