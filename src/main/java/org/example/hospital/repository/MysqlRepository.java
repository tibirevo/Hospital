package org.example.hospital.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import java.lang.reflect.Method;
import java.util.List;

public abstract class MysqlRepository<T> implements CrudRepository<T> {

    protected final JpaRepository<T, String> jpaRepository;

    public MysqlRepository(JpaRepository<T, String> jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    private String extractId(T entity) {
        try {
            Method getIdMethod = entity.getClass().getMethod("getId");
            Object id = getIdMethod.invoke(entity);
            return id != null ? id.toString() : null;
        } catch (Exception e) {
            throw new RuntimeException("Entitatea nu are metoda getId()", e);
        }
    }

    @Override
    public void save(T entity) {
        String id = extractId(entity);
        if(id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("ID-ul nu poate fi gol!");
        }
        if(jpaRepository.existsById(id)) {
            throw new IllegalArgumentException("Exista deja o entitate  cu ID-ul: " + id);
        }
        jpaRepository.save(entity);
    }

    @Override
    public List<T> findAll() {
        return jpaRepository.findAll();
    }

    @Override
    public T findById(String id) {
        if (id == null) return null;
        return jpaRepository.findById(id).orElse(null);
    }

    @Override
    public void update(T oldEntity, T newEntity) {
        jpaRepository.save(newEntity);
    }

    @Override
    public void delete(T entity) {
        String id = extractId(entity);
        if(id != null && jpaRepository.existsById(id)) {
            jpaRepository.deleteById(id);
        }
    }
}