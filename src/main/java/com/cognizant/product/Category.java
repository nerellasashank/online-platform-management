package com.cognizant.product;

/**
 * Category — Model class
 */
public class Category {

    private final Long   id;
    private final String name;
    private final String description;
    private final boolean isActive;

    private Category(Builder b) {
        this.id          = b.id;
        this.name        = b.name;
        this.description = b.description;
        this.isActive    = b.isActive;
    }

    public Long    getId()          { return id; }
    public String  getName()        { return name; }
    public String  getDescription() { return description; }
    public boolean isActive()       { return isActive; }

    @Override
    public String toString() {
        return id + ". " + name;
    }

    public static class Builder {
        private Long    id;
        private String  name;
        private String  description;
        private boolean isActive = true;

        public Builder id(Long id)                { this.id = id; return this; }
        public Builder name(String name)          { this.name = name; return this; }
        public Builder description(String desc)   { this.description = desc; return this; }
        public Builder isActive(boolean active)   { this.isActive = active; return this; }

        public Category build() {
            if (name == null || name.isBlank())
                throw new IllegalStateException("Category name is required");
            return new Category(this);
        }
    }
}
