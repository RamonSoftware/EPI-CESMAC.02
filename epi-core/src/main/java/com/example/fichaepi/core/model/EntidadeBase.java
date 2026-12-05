package com.example.fichaepi.core.model;

import java.util.Objects;

/**
 * Classe abstrata base para todas as entidades persistidas no banco (herança e encapsulamento).
 */
public abstract class EntidadeBase {

    private int id;

    protected EntidadeBase() {
    }

    protected EntidadeBase(int id) {
        this.id = id;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        EntidadeBase that = (EntidadeBase) o;
        return id != 0 && id == that.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(getClass(), id);
    }
}
