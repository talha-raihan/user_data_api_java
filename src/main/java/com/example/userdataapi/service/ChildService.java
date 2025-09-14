package com.example.userdataapi.service;

import com.example.userdataapi.model.Child;
import com.example.userdataapi.model.Parent;
import com.example.userdataapi.repository.ChildRepository;
import com.example.userdataapi.repository.ParentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ChildService {
    
    @Autowired
    private ChildRepository childRepository;
    
    @Autowired
    private ParentRepository parentRepository;
    
    public List<Child> getAllChildren() {
        return childRepository.findAll();
    }
    
    public Optional<Child> getChildById(Long id) {
        return childRepository.findById(id);
    }
    
    public Child createChild(Child child) {
        // Validate that parent exists
        if (child.getParent() == null || child.getParent().getId() == null) {
            throw new IllegalArgumentException("Parent ID is required");
        }
        
        Optional<Parent> parent = parentRepository.findById(child.getParent().getId());
        if (parent.isEmpty()) {
            throw new IllegalArgumentException("Parent not found with ID: " + child.getParent().getId());
        }
        
        child.setParent(parent.get());
        return childRepository.save(child);
    }
    
    public Child updateChild(Long id, Child childDetails) {
        Optional<Child> optionalChild = childRepository.findById(id);
        if (optionalChild.isPresent()) {
            Child child = optionalChild.get();
            child.setFirstName(childDetails.getFirstName());
            child.setLastName(childDetails.getLastName());
            
            // Update parent if provided
            if (childDetails.getParent() != null && childDetails.getParent().getId() != null) {
                Optional<Parent> parent = parentRepository.findById(childDetails.getParent().getId());
                if (parent.isEmpty()) {
                    throw new IllegalArgumentException("Parent not found with ID: " + childDetails.getParent().getId());
                }
                child.setParent(parent.get());
            }
            
            return childRepository.save(child);
        }
        return null;
    }
    
    public boolean deleteChild(Long id) {
        if (childRepository.existsById(id)) {
            childRepository.deleteById(id);
            return true;
        }
        return false;
    }
    
    public List<Child> getChildrenByParentId(Long parentId) {
        return childRepository.findAll().stream().filter(child -> child.getParent().getId().equals(parentId)).toList();
    }
}
