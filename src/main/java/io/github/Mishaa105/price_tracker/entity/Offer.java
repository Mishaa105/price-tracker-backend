package io.github.Mishaa105.price_tracker.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Entity
@Table(name = "offers")
@Getter
@Setter
@NoArgsConstructor
public class Offer
{
    public Offer(String offerName, String startDate, String endDate)
    {
        this.offerName = offerName;
        this.startDate = startDate;
        this.endDate = endDate;
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column
    private String offerName;

    @Column
    private String startDate;

    @Column
    private String endDate; // offerAvailability

    @OneToMany(mappedBy = "offer")
    private List<CurrentPrice> currentPrices;

    @OneToMany(mappedBy = "offer")
    private List<Price> allPrices;
}
