package de.hsos.swa.Journals.entity;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import de.hsos.swa.AppUser.entity.AppUser;
import de.hsos.swa.Receipts.entity.Receipt;
import io.smallrye.common.constraint.NotNull;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OneToMany;
import jakarta.validation.constraints.NotBlank;

/**
 * @author Zülal Bilgin
 */

@Entity
public class Journal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    @Column(nullable = false)
    @NotBlank
    String name;

    @Column(nullable = false)
    @NotNull
    LocalDate start_date;

    @Column(nullable = false)
    @NotNull
    LocalDate end_date;
    
    @OneToMany(mappedBy = "journal", fetch = FetchType.EAGER, cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Receipt> receipt;

    private String ownerUsername;

    @ManyToMany
    @JoinTable(
    name = "journal_shared_users",
    joinColumns = @JoinColumn(name = "journal_id"),
    inverseJoinColumns = @JoinColumn(name = "user_username", referencedColumnName = "username")
    )
    private Set<AppUser> sharedWithUsers = new HashSet<>();

    public Journal(Long id, String name, LocalDate start_date, LocalDate end_date, String ownerUsername, Set<AppUser> sharedWithUsers){
        this.id = id;
        this.name = name;
        this.start_date = start_date;
        this.end_date = end_date;
        this.ownerUsername = ownerUsername;
        this.sharedWithUsers = sharedWithUsers;
    }
    
    public Journal(){}

    public void removeReceipt(Receipt r){
        receipt.remove(r);
        r.setJournal(null);
    }

    public Long getId(){
        return id;
    }

    public void setId(Long id){
        this.id = id;
    }

    public String getName(){return name;}
    public void setName(String name){this.name = name;}

    public LocalDate getStart(){return start_date;}
    public void setStart(LocalDate start_date){this.start_date = start_date;}

    public LocalDate getEnd(){return end_date;}
    public void setEnd(LocalDate end_date){this.end_date = end_date;}

    public String getOwnerUsername() { return ownerUsername; }
    public void setOwnerUsername(String ownerUsername) { this.ownerUsername = ownerUsername; }

    public Set<AppUser> getSharedWithUsers() { return sharedWithUsers; }
    public void setSharedWithUsers(Set<AppUser> sharedWithUsers) { this.sharedWithUsers = sharedWithUsers; }

    public void shareWith(AppUser user) {this.sharedWithUsers.add(user);}

    public List<Receipt> getReceipt() {return receipt;}
    public void setReceipt(List<Receipt> receipt) {this.receipt = receipt;}
}

//https://docs.hibernate.org/orm/6.6/userguide/html_single/#fetching-fetch-annotation 
    //12.10. FetchMode.SELECT
    //3.8.2. @OneToMany
        //cascade:The @OneToMany association is by definition a parent association, regardless of whether it’s a unidirectional or a bidirectional one. Only the parent side of an association makes sense to cascade its entity state transitions to children.
        //orphanremoval: When persisting the Person entity, the cascade will propagate the persist operation to the underlying Phone children as well. Upon removing a Phone from the phones collection, the association row is deleted from the link table, and the orphanRemoval attribute will trigger a Phone removal as well.