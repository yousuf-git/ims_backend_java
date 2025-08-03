package com.project.ims.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDate;
import java.math.BigDecimal;

@Entity
@Table(name = "stock_ins")
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
public class StockIn extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "stock_in_id")
    private Long stockInId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "item_id", nullable = false)
    private Item item;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "party_id", nullable = false)
    private Party party;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "warehouse_id", nullable = false)
    private Warehouse warehouse;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "stock_in_category_id", nullable = false)
    private StockInCategory stockInCategory;

    @Column(name = "date", nullable = false)
    private LocalDate date;

    @Column(name = "opening", precision = 10, scale = 2)
    private BigDecimal opening;

    @Column(name = "closing", precision = 10, scale = 2)
    private BigDecimal closing;

    @Column(name = "stock_added", precision = 10, scale = 2, nullable = false)
    private BigDecimal stockAdded;

    @Column(name = "stock_remaining", precision = 10, scale = 2)
    private BigDecimal stockRemaining;

    @Column(name = "invoice_no")
    private String invoiceNo;

    @Column(name = "note")
    private String note;
}
