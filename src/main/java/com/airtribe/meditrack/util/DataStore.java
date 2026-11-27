package com.airtribe.meditrack.util;

import com.airtribe.meditrack.interfaces.Searchable;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * Generic in-memory store with insertion-ordered snapshots and ID lookup.
 *
 * @param <T> the entity type
 */
public class DataStore<T extends Searchable> implements Serializable, Iterable<T> {
    private static final long serialVersionUID = 1L;

    private final List<T> entities = new ArrayList<>();
    private final Map<String, T> entitiesById = new HashMap<>();
    private transient Object lock = new Object();

    public void add(T entity) {
        Objects.requireNonNull(entity, "entity");
        String id = requireId(entity);
        synchronized (lock) {
            if (entitiesById.containsKey(id)) {
                throw new IllegalArgumentException("Entity already exists with ID: " + id);
            }
            entities.add(entity);
            entitiesById.put(id, entity);
        }
    }

    public boolean remove(String id) {
        synchronized (lock) {
            T removed = entitiesById.remove(id);
            return removed != null && entities.remove(removed);
        }
    }

    public Optional<T> findById(String id) {
        synchronized (lock) {
            return Optional.ofNullable(entitiesById.get(id));
        }
    }

    public List<T> getAll() {
        synchronized (lock) {
            return new ArrayList<>(entities);
        }
    }

    public int size() {
        synchronized (lock) {
            return entities.size();
        }
    }

    public void clear() {
        synchronized (lock) {
            entities.clear();
            entitiesById.clear();
        }
    }

    public boolean isEmpty() {
        return size() == 0;
    }

    public List<T> filter(Predicate<T> predicate) {
        Objects.requireNonNull(predicate, "predicate");
        return getAll().stream()
                .filter(predicate)
                .collect(Collectors.toList());
    }

    public boolean exists(String id) {
        synchronized (lock) {
            return entitiesById.containsKey(id);
        }
    }

    public boolean update(String id, T entity) {
        Objects.requireNonNull(entity, "entity");
        if (!Objects.equals(id, requireId(entity))) {
            throw new IllegalArgumentException("Updated entity ID must match key: " + id);
        }
        synchronized (lock) {
            T existing = entitiesById.get(id);
            if (existing == null) {
                return false;
            }
            int index = entities.indexOf(existing);
            if (index < 0) {
                throw new IllegalStateException("DataStore index is inconsistent for ID: " + id);
            }
            entities.set(index, entity);
            entitiesById.put(id, entity);
            return true;
        }
    }

    @Override
    public Iterator<T> iterator() {
        return getAll().iterator();
    }

    public void serialize(String filePath) throws IOException {
        try (ObjectOutputStream output = new ObjectOutputStream(new FileOutputStream(filePath))) {
            output.writeObject(getAll());
        }
    }

    public void deserialize(String filePath) throws IOException, ClassNotFoundException {
        List<?> data;
        try (ObjectInputStream input = new ObjectInputStream(new FileInputStream(filePath))) {
            Object value = input.readObject();
            if (!(value instanceof List<?> list)) {
                throw new IOException("Serialized data is not a list: " + filePath);
            }
            data = list;
        }

        List<T> validatedEntities = new ArrayList<>(data.size());
        Map<String, T> validatedById = new HashMap<>();
        for (Object value : data) {
            if (!(value instanceof Searchable searchable)) {
                throw new IOException("Serialized entry is not searchable: " + filePath);
            }
            @SuppressWarnings("unchecked")
            T entity = (T) searchable;
            String id = requireId(entity);
            if (validatedById.putIfAbsent(id, entity) != null) {
                throw new IOException("Duplicate entity ID in serialized data: " + id);
            }
            validatedEntities.add(entity);
        }

        synchronized (lock) {
            entities.clear();
            entities.addAll(validatedEntities);
            entitiesById.clear();
            entitiesById.putAll(validatedById);
        }
    }

    private static String requireId(Searchable entity) {
        String id = entity.getId();
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Entity ID must not be blank");
        }
        return id;
    }

    private void readObject(ObjectInputStream input) throws IOException, ClassNotFoundException {
        input.defaultReadObject();
        lock = new Object();
    }
}
