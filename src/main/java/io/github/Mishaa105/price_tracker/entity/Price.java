package io.github.Mishaa105.price_tracker.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "all_prices", indexes = {
        @Index(name = "product_id_price_index", columnList = "product_id, saving_time DESC")})
@Getter
@Setter
@NoArgsConstructor
public class Price
{
    public Price(Integer originalPrice, Integer discountPrice)
    {
        this.originalPrice = originalPrice;
        this.discountPrice = discountPrice;
    }

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private Long id;

    @Column
    private Integer originalPrice;

    @Column
    private Integer discountPrice;

    @ManyToOne
    @JoinColumn(name = "branding_id")
    private Brand offerBrand;

    @ManyToOne
    @JoinColumn(name = "currency_id")
    private Currency priceCurrencyCode;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime savingTime;

    @ManyToOne
    @JoinColumn(name = "offer_id")
    private Offer offer;

    @ManyToOne
    @JoinColumn(name = "product_id")
    private Product product;
}
