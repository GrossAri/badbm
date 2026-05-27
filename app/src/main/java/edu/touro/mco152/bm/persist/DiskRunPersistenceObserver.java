package edu.touro.mco152.bm.persist;

import edu.touro.mco152.bm.observer.BenchmarkObserver;
import jakarta.persistence.EntityManager;

/**
 * Observer that saves completed benchmark disk runs to the database.
 */
public class DiskRunPersistenceObserver implements BenchmarkObserver {

    /**
     * Persists the completed disk run.
     *
     * @param run the completed disk run
     */
    @Override
    public void benchmarkCompleted(DiskRun run) {
        EntityManager em = EM.getEntityManager();
        em.getTransaction().begin();
        em.persist(run);
        em.getTransaction().commit();
    }
}
