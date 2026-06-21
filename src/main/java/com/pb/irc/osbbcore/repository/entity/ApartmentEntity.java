package com.pb.irc.osbbcore.repository.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.util.Set;

@Entity
@Table(name = "apartments")
@Getter @Setter
public class ApartmentEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "osbb_id", nullable = false)
    private Integer osbbId;

    @Column(name = "address_id", nullable = false)
    private Integer addressId;

    private String entrance;
    private String number;

    @Column(name = "account_number", nullable = false, unique = true)
    private String accountNumber;

    @Column(name = "area_total", nullable = false)
    private BigDecimal areaTotal;

    @Column(name = "area_heated") // То, что просили в п.5
    private BigDecimal areaHeated;

    private String category = "RESIDENTIAL";

    @ManyToMany(mappedBy = "apartments")
    private Set<ResidentEntity> residents;
}
