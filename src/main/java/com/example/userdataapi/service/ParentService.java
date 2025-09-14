package com.example.userdataapi.service;

import com.example.userdataapi.model.Parent;
import com.example.userdataapi.repository.ParentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ParentService {
    
    @Autowired
    private ParentRepository parentRepository;
    
    public List<Parent> getAllParents() {
        return parentRepository.findAll();
    }
    
    public Optional<Parent> getParentById(Long id) {
        return parentRepository.findById(id);
    }
    
    public Parent createParent(Parent parent) {
        return parentRepository.save(parent);
    }
    
    public Parent updateParent(Long id, Parent parentDetails) {
        Optional<Parent> optionalParent = parentRepository.findById(id);
        if (optionalParent.isPresent()) {
            Parent parent = optionalParent.get();
            parent.setFirstName(parentDetails.getFirstName());
            parent.setLastName(parentDetails.getLastName());
            parent.setStreet(parentDetails.getStreet());
            parent.setCity(parentDetails.getCity());
            parent.setState(parentDetails.getState());
            parent.setZipCode(parentDetails.getZipCode());
            return parentRepository.save(parent);
        }
        return null;
    }
    
    public boolean deleteParent(Long id) {
        Optional<Parent> optionalParent = parentRepository.findById(id);
        if (optionalParent.isPresent()) {
            Parent parent = optionalParent.get();
            
            // With JPA cascade configuration, children will be automatically deleted
            // when the parent is deleted due to orphanRemoval = true
            parentRepository.delete(parent);
            return true;
        }
        return false;
    }
}
