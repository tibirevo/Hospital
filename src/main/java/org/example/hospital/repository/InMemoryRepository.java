package org.example.hospital.repository;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

public abstract class InMemoryRepository<T> implements CrudRepository<T> {

    protected final List<T> items = new ArrayList<>();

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
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("ID-ul nu poate fi gol!");
        }
        if (findById(id) != null) {
            throw new IllegalArgumentException("Exista deja o entitate cu ID-ul: " + id);
        }
        items.add(entity);
    }

    @Override
    public List<T> findAll() {
        return new ArrayList<>(items);
    }

    @Override
    public T findById(String id) {
        if (id == null) return null;
        for (T current : items) {
            if (id.equals(extractId(current))) {
                return current;
            }
        }
        return null;
    }

    @Override
    public void update(T oldEntity, T newEntity) {
        String id = extractId(oldEntity);
        for (int i = 0; i < items.size(); i++) {
            if (id.equals(extractId(items.get(i)))) {
                items.set(i, newEntity);
                return;
            }
        }
    }

    @Override
    public void delete(T entity) {
        String id = extractId(entity);
        for (int i = 0; i < items.size(); i++) {
            if (id.equals(extractId(items.get(i)))) {
                items.remove(i);
                return;
            }
        }
    }
}