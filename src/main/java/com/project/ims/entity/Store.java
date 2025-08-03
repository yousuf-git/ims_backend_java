package com.project.ims.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Entity
@Table(name = "stores")
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
public class Store extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "store_id")
    private Long storeId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "party_id", nullable = false)
    private Party party;

    @Column(name = "store_name", nullable = false)
    private String storeName;

    @Column(name = "store_city")
    private String storeCity;

    @Column(name = "store_state")
    private String storeState;

    @Column(name = "store_address")
    private String storeAddress;

    @Column(name = "store_pincode")
    private String storePincode;

    @Column(name = "store_manager_name")
    private String storeManagerName;

    @Column(name = "store_manager_contact")
    private String storeManagerContact;
}
