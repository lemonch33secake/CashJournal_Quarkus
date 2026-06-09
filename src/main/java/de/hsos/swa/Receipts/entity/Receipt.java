package de.hsos.swa.Receipts.entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;

import de.hsos.swa.Journals.entity.Journal;
import io.smallrye.common.constraint.NotNull;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.NotBlank;

/**
 * @author Zülal Bilgin
 */

@Entity
public class Receipt {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    @Column(nullable = false)
    @NotNull
    LocalDate date;

    @Column(nullable = false)
    @NotBlank
    String name;

    @Column(nullable = false, scale = 2)
    BigDecimal amount;
    
    @CreationTimestamp
    LocalDateTime timestamp;
    
    String photoPath;

    @ManyToOne
    @JoinColumn(name = "journal_id", nullable = true)
    private Journal journal;
    
    public Receipt(Long id, LocalDate date, String name, BigDecimal amount, LocalDateTime timestamp, Journal journal){
        this.id = id;
        this.date = date;
        this.name = name;
        this.amount = amount;
        this.timestamp = timestamp;
        this.journal = journal;
    }
    public Receipt(){}

    public Long getId(){return id;}
    public void setId(Long id){this.id = id;}

    public LocalDate getDate(){return date;}
    public void setDate(LocalDate date){this.date = date;}

    public String getName(){return name;}
    public void setName(String name){this.name = name;}

    public BigDecimal getAmount(){return amount;}
    public void setAmount(BigDecimal amount){this.amount = amount;}

    public LocalDateTime getTimestamp(){return timestamp;}
    public void setTimestamp(LocalDateTime timestamp){this.timestamp = timestamp;}

    public String getPhotoPath(){return photoPath;}
    public void setPhotoPath(String photoPath){this.photoPath = photoPath;}

    public Journal getJournal(){return journal;}
    public void setJournal(Journal journal){this.journal = journal;}

}
