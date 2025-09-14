package com.example.userdataapi.service;

import com.example.userdataapi.model.Child;
import com.example.userdataapi.model.Parent;
import com.example.userdataapi.repository.ChildRepository;
import com.example.userdataapi.repository.ParentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ChildServiceTest {
    
    @Mock
    private ChildRepository childRepository;
    
    @Mock
    private ParentRepository parentRepository;
    
    @InjectMocks
    private ChildService childService;
    
    private Parent parent;
    private Child child;
    
    @BeforeEach
    void setUp() {
        parent = new Parent("John", "Doe", "123 Main St", "New York", "NY", "10001");
        parent.setId(1L);
        
        child = new Child("Alice", "Doe", parent);
        child.setId(1L);
    }
    
    @Test
    void testGetAllChildren() {
        // Given
        Child child2 = new Child("Bob", "Doe", parent);
        child2.setId(2L);
        
        List<Child> children = Arrays.asList(child, child2);
        when(childRepository.findAll()).thenReturn(children);
        
        // When
        List<Child> result = childService.getAllChildren();
        
        // Then
        assertEquals(2, result.size());
        verify(childRepository, times(1)).findAll();
    }
    
    @Test
    void testGetChildByIdFound() {
        // Given
        when(childRepository.findById(1L)).thenReturn(Optional.of(child));
        
        // When
        Optional<Child> result = childService.getChildById(1L);
        
        // Then
        assertTrue(result.isPresent());
        assertEquals("Alice", result.get().getFirstName());
        assertEquals("Doe", result.get().getLastName());
        verify(childRepository, times(1)).findById(1L);
    }
    
    @Test
    void testGetChildByIdNotFound() {
        // Given
        when(childRepository.findById(999L)).thenReturn(Optional.empty());
        
        // When
        Optional<Child> result = childService.getChildById(999L);
        
        // Then
        assertFalse(result.isPresent());
        verify(childRepository, times(1)).findById(999L);
    }
    
    @Test
    void testCreateChildSuccess() {
        // Given
        Child newChild = new Child("Charlie", "Doe", parent);
        when(parentRepository.findById(1L)).thenReturn(Optional.of(parent));
        when(childRepository.save(any(Child.class))).thenReturn(newChild);
        
        // When
        Child result = childService.createChild(newChild);
        
        // Then
        assertNotNull(result);
        assertEquals("Charlie", result.getFirstName());
        verify(parentRepository, times(1)).findById(1L);
        verify(childRepository, times(1)).save(newChild);
    }
    
    @Test
    void testCreateChildParentNotFound() {
        // Given
        Child newChild = new Child("Charlie", "Doe", parent);
        when(parentRepository.findById(1L)).thenReturn(Optional.empty());
        
        // When & Then
        assertThrows(IllegalArgumentException.class, () -> {
            childService.createChild(newChild);
        });
        
        verify(parentRepository, times(1)).findById(1L);
        verify(childRepository, never()).save(any(Child.class));
    }
    
    @Test
    void testCreateChildParentIdRequired() {
        // Given
        Child newChild = new Child("Charlie", "Doe", null);
        
        // When & Then
        assertThrows(IllegalArgumentException.class, () -> {
            childService.createChild(newChild);
        });
        
        verify(parentRepository, never()).findById(anyLong());
        verify(childRepository, never()).save(any(Child.class));
    }
    
    @Test
    void testUpdateChildSuccess() {
        // Given
        Child updatedChild = new Child("Alice", "Updated", parent);
        when(childRepository.findById(1L)).thenReturn(Optional.of(child));
        when(parentRepository.findById(1L)).thenReturn(Optional.of(parent));
        when(childRepository.save(any(Child.class))).thenReturn(updatedChild);
        
        // When
        Child result = childService.updateChild(1L, updatedChild);
        
        // Then
        assertNotNull(result);
        assertEquals("Updated", result.getLastName());
        verify(childRepository, times(1)).findById(1L);
        verify(parentRepository, times(1)).findById(1L);
        verify(childRepository, times(1)).save(any(Child.class));
    }
    
    @Test
    void testUpdateChildWithNewParent() {
        // Given
        Parent newParent = new Parent("Jane", "Smith", "456 Oak Ave", "Los Angeles", "CA", "90001");
        newParent.setId(2L);
        
        Child updatedChild = new Child("Alice", "Doe", newParent);
        when(childRepository.findById(1L)).thenReturn(Optional.of(child));
        when(parentRepository.findById(2L)).thenReturn(Optional.of(newParent));
        when(childRepository.save(any(Child.class))).thenReturn(updatedChild);
        
        // When
        Child result = childService.updateChild(1L, updatedChild);
        
        // Then
        assertNotNull(result);
        verify(parentRepository, times(1)).findById(2L);
        verify(childRepository, times(1)).save(any(Child.class));
    }
    
    @Test
    void testUpdateChildNotFound() {
        // Given
        Child updatedChild = new Child("Alice", "Updated", parent);
        when(childRepository.findById(999L)).thenReturn(Optional.empty());
        
        // When
        Child result = childService.updateChild(999L, updatedChild);
        
        // Then
        assertNull(result);
        verify(childRepository, times(1)).findById(999L);
        verify(childRepository, never()).save(any(Child.class));
    }
    
    @Test
    void testDeleteChildSuccess() {
        // Given
        when(childRepository.existsById(1L)).thenReturn(true);
        doNothing().when(childRepository).deleteById(1L);
        
        // When
        boolean result = childService.deleteChild(1L);
        
        // Then
        assertTrue(result);
        verify(childRepository, times(1)).existsById(1L);
        verify(childRepository, times(1)).deleteById(1L);
    }
    
    @Test
    void testDeleteChildNotFound() {
        // Given
        when(childRepository.existsById(999L)).thenReturn(false);
        
        // When
        boolean result = childService.deleteChild(999L);
        
        // Then
        assertFalse(result);
        verify(childRepository, times(1)).existsById(999L);
        verify(childRepository, never()).deleteById(anyLong());
    }
    
    @Test
    void testGetChildrenByParentId() {
        // Given
        Child child2 = new Child("Bob", "Doe", parent);
        child2.setId(2L);
        
        List<Child> children = Arrays.asList(child, child2);
        when(childRepository.findAll()).thenReturn(children);
        
        // When
        List<Child> result = childService.getChildrenByParentId(1L);
        
        // Then
        assertEquals(2, result.size());
        verify(childRepository, times(1)).findAll();
    }
}
