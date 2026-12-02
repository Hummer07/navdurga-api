package com.navdurga.billing.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "bill")
public class Bill {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "bill_no", nullable = false, unique = true, length = 20)
    private String billNo;

    @Column(name = "bill_date", nullable = false)
    private LocalDate billDate;

    @Column(name = "customer_name", nullable = false, length = 150)
    private String customerName;

    @Column(nullable = false, length = 15)
    private String mobile;

    @Column(nullable = false, length = 300)
    private String address;

    @Column(name = "payment_mode", nullable = false, length = 30)
    private String paymentMode;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal subtotal;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal discount;

    @Column(name = "grand_total", nullable = false, precision = 12, scale = 2)
    private BigDecimal grandTotal;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private BillStatus status = BillStatus.ACTIVE;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @OneToMany(mappedBy = "bill", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id ASC")
    private List<BillItem> items = new ArrayList<>();

    protected Bill() {
    }

    public Bill(String billNo, LocalDate billDate, String customerName, String mobile, String address,
                String paymentMode, BigDecimal subtotal, BigDecimal discount, BigDecimal grandTotal) {
        this.billNo = billNo;
        this.billDate = billDate;
        this.customerName = customerName;
        this.mobile = mobile;
        this.address = address;
        this.paymentMode = paymentMode;
        this.subtotal = subtotal;
        this.discount = discount;
        this.grandTotal = grandTotal;
    }

    @PrePersist
    void onCreate() {
        if (createdAt == null) {
            createdAt = Instant.now();
        }
    }

    public void addItem(BillItem item) {
        item.setBill(this);
        items.add(item);
    }

    public Long getId() {
        return id;
    }

    public String getBillNo() {
        return billNo;
    }

    public LocalDate getBillDate() {
        return billDate;
    }

    public String getCustomerName() {
        return customerName;
    }

    public String getMobile() {
        return mobile;
    }

    public String getAddress() {
        return address;
    }

    public String getPaymentMode() {
        return paymentMode;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public BigDecimal getDiscount() {
        return discount;
    }

    public BigDecimal getGrandTotal() {
        return grandTotal;
    }

    public BillStatus getStatus() {
        return status;
    }

    public void setStatus(BillStatus status) {
        this.status = status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public List<BillItem> getItems() {
        return items;
    }
}
