package com.example.userdataapi.controller;

import com.example.userdataapi.model.Child;
import com.example.userdataapi.service.ChildService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/children")
@Validated
public class ChildController {
    
    @Autowired
    private ChildService childService;
    
    @GetMapping
    public ResponseEntity<List<Child>> getAllChildren() {
        List<Child> children = childService.getAllChildren();
        return ResponseEntity.ok(children);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Child> getChildById(@PathVariable Long id) {
        Optional<Child> child = childService.getChildById(id);
        return child.map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/parent/{parentId}")
    public ResponseEntity<List<Child>> getChildrenByParentId(@PathVariable Long parentId) {
        List<Child> children = childService.getChildrenByParentId(parentId);
        return ResponseEntity.ok(children);
    }
    
    @PostMapping
    public ResponseEntity<?> createChild(@Valid @RequestBody Child child) {
        try {
            Child createdChild = childService.createChild(child);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdChild);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<?> updateChild(@PathVariable Long id, @Valid @RequestBody Child childDetails) {
        try {
            Child updatedChild = childService.updateChild(id, childDetails);
            if (updatedChild != null) {
                return ResponseEntity.ok(updatedChild);
            }
            return ResponseEntity.notFound().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteChild(@PathVariable Long id) {
        boolean deleted = childService.deleteChild(id);
        if (deleted) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}
