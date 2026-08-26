// package com.service.customer.loyalty_point.entity;

// import com.service.customer.customer.entity.CustomerEntity;

// import jakarta.persistence.Column;
// import jakarta.persistence.Entity;
// import jakarta.persistence.GeneratedValue;
// import jakarta.persistence.GenerationType;
// import jakarta.persistence.Id;
// import jakarta.persistence.JoinColumn;
// import jakarta.persistence.ManyToOne;
// import jakarta.persistence.Table;
// import lombok.AllArgsConstructor;
// import lombok.Builder;
// import lombok.Data;
// import lombok.NoArgsConstructor;

// @Entity
// @Table(name = "loyalty_points")
// @Data @AllArgsConstructor @NoArgsConstructor @Builder
// public class LoyaltyPointEntity {
//     @Id
//     @GeneratedValue(strategy = GenerationType.IDENTITY)
//     private Long id;

//     @ManyToOne
//     @JoinColumn(name = "customer_id", nullable = false)
//     private CustomerEntity customer;

//     @Column
//     private int point;
// }
