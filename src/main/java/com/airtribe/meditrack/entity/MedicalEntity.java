package com.airtribe.meditrack.entity;

import com.airtribe.meditrack.interfaces.Searchable;
import java.io.Serializable;
import java.util.Objects;

/**
 * Abstract base class for all medical entities.
 * Demonstrates abstraction with common medical entity behavior.
 */
public abstract class MedicalEntity implements Searchable, Serializable {
    private static final long serialVersionUID = 1L;

    private final String id;
    private final long createdTimestamp;
    private long lastModifiedTimestamp;

    /**
     * Constructor for MedicalEntity.
     * @param id the unique identifier
     */
    protected MedicalEntity(String id) {
        this.id = id;
        this.createdTimestamp = System.currentTimeMillis();
        this.lastModifiedTimestamp = System.currentTimeMillis();
    }

    @Override
    public String getId() {
        return id;
    }

    /**
     * Get creation timestamp.
     * @return creation timestamp in milliseconds
     */
    public long getCreatedTimestamp() {
        return createdTimestamp;
    }

    /**
     * Get last modification timestamp.
     * @return last modified timestamp in milliseconds
     */
    public long getLastModifiedTimestamp() {
        return lastModifiedTimestamp;
    }

    /**
     * Update the last modified timestamp.
     * Called whenever entity is modified.
     */
    protected void updateModifiedTimestamp() {
        this.lastModifiedTimestamp = System.currentTimeMillis();
    }

    /**
     * Abstract method for creating a copy of the entity.
     * @return a copy of this entity
     */
    public abstract Object clone() throws CloneNotSupportedException;

    @Override
    public final boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (other == null || getClass() != other.getClass()) {
            return false;
        }
        MedicalEntity that = (MedicalEntity) other;
        return Objects.equals(id, that.id);
    }

    @Override
    public final int hashCode() {
        return Objects.hash(getClass(), id);
    }
}
