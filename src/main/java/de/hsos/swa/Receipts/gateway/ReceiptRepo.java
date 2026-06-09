package de.hsos.swa.Receipts.gateway;

import java.util.List;

import de.hsos.swa.Receipts.entity.Receipt;
import de.hsos.swa.Receipts.controller.ReceiptManager;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import jakarta.transaction.Transactional;

/**
 * @author Zülal Bilgin
 * @author Jona Kipke
 */

@ApplicationScoped
public class ReceiptRepo implements ReceiptManager{

    @Inject
    EntityManager em;

    @Transactional
    public List<Receipt> getAll() {
        TypedQuery<Receipt> query = em.createQuery("SELECT r FROM Receipt r WHERE r.journal IS NULL",Receipt.class);
        return query.getResultList();
    }

    @Transactional
    public Receipt getById(Long id) {
        return em.find(Receipt.class, id);
    }

    @Transactional
    public Receipt createByPhotoPath(Receipt receipt) {
        em.persist(receipt);
        return receipt;
    }

    @Transactional
    public Receipt createByInput(Receipt receipt) {
        em.persist(receipt);
       return receipt;
    }

    @Transactional
    public Receipt update(Receipt receipt) {
        return em.merge(receipt);
    }

    @Transactional
    public void remove(Receipt receipt) {
        em.remove(receipt);
    }

    
}
