package edu.unam.repositorio;

import java.util.List;
import java.util.Map;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;

/**
 * Implementación genérica de un repositorio usando un EntityManager (JPA).
 * Encapsula las operaciones de persistencia: transacciones, alta, baja,
 * modificación y consultas.
 */
public class Repositorio {

    private final EntityManager em;

    public Repositorio(EntityManagerFactory emf) {
        this.em = emf.createEntityManager();
    }

    public void iniciarTransaccion() {
        if (!em.getTransaction().isActive()) {
            em.getTransaction().begin();
        }
    }

    public void confirmarTransaccion() {
        if (em.getTransaction().isActive()) {
            em.getTransaction().commit();
        }
    }

    public void descartarTransaccion() {
        if (em.getTransaction().isActive()) {
            em.getTransaction().rollback();
        }
    }

    public void insertar(Object o) {
        em.persist(o);
    }

    public void modificar(Object o) {
        em.merge(o);
    }

    public void eliminar(Object o) {
        Object gestionado = em.contains(o) ? o : em.merge(o);
        em.remove(gestionado);
    }

    public void refrescar(Object o) {
        em.refresh(o);
    }

    public <T> T buscar(Class<T> clase, Object id) {
        return em.find(clase, id);
    }

    public <T> List<T> buscarTodos(Class<T> clase) {
        CriteriaBuilder cb = em.getCriteriaBuilder();
        CriteriaQuery<T> consulta = cb.createQuery(clase);
        Root<T> origen = consulta.from(clase);
        consulta.select(origen);
        return em.createQuery(consulta).getResultList();
    }

    public <T> List<T> buscarLista(String jpql, Class<T> clase, Map<String, Object> parametros) {
        TypedQuery<T> query = em.createQuery(jpql, clase);
        if (parametros != null) {
            for (Map.Entry<String, Object> entrada : parametros.entrySet()) {
                query.setParameter(entrada.getKey(), entrada.getValue());
            }
        }
        return query.getResultList();
    }

    public void cerrar() {
        if (em.isOpen()) {
            em.close();
        }
    }
}
