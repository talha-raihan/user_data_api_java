package com.example.userdataapi.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.validation.constraints.NotNull;
import com.fasterxml.jackson.annotation.JsonBackReference;

@Entity
@Table(name = "children")
public class Child extends User {
    
    @NotNull(message = "Parent is required")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id", nullable = false)
    @JsonBackReference
    private Parent parent;
    
    public Child() {
        super.setUserType(UserType.CHILD);
    }
    
    public Child(String firstName, String lastName, Parent parent) {
        super(firstName, lastName, UserType.CHILD);
        this.parent = parent;
    }
    
    // Getters and Setters
    public Parent getParent() {
        return parent;
    }
    
    public void setParent(Parent parent) {
        this.parent = parent;
    }
}
