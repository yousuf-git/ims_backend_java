package com.project.ims.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Entity
@Table(name = "items")
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
public class Item extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "item_id")
    private Long itemId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "item_group_id", nullable = false)
    private ItemGroup itemGroup;

    @Column(name = "item_name", nullable = false)
    private String itemName;

    @Column(name = "model_no")
    private String modelNo;

    @Column(name = "requires_installation", nullable = false)
    private Boolean requiresInstallation = false;

    @Column(name = "requires_serial_number_management", nullable = false)
    private Boolean requiresSerialNumberManagement = false;

    @Column(name = "description")
    private String description;
}
