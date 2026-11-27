package com.airtribe.meditrack.interfaces;

import java.util.Objects;

/**
 * Searchable interface for entities that can be searched by ID.
 */
public interface Searchable {
    /**
     * Get the unique identifier of the entity.
     * @return the ID
     */
    String getId();

    default boolean hasId(String candidateId) {
        return Objects.equals(getId(), candidateId);
    }
}
