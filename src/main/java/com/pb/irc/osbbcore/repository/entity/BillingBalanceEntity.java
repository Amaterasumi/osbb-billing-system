package com.pb.irc.osbbcore.repository.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;

@Entity
@Table(name = "billing_balances")
@Getter @Setter
public class BillingBalanceEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "period_id", nullable = false)
    private Integer periodId;

    @Column(name = "apartment_id", nullable = false)
    private Integer apartmentId;

    @Column(name = "opening_balance", nullable = false)
    private BigDecimal openingBalance;

    @Column(name = "accrued_total", nullable = false)
    private BigDecimal accruedTotal;

    @Column(name = "paid_total", nullable = false)
    private BigDecimal paidTotal;

    @Column(name = "closing_balance", nullable = false)
    private BigDecimal closingBalance;
}