package com.example.userdataapi.service;

import com.example.userdataapi.model.Parent;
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
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ParentServiceTest {
    
    @Mock
    private ParentRepository parentRepository;
    
    @InjectMocks
    private ParentService parentService;
    
    private Parent parent;
    
    @BeforeEach
    void setUp() {
        parent = new Parent("John", "Doe", "123 Main St", "New York", "NY", "10001");
        parent.setId(1L);
    }
    
    @Test
    void testGetAllParents() {
        // Given
        Parent parent2 = new Parent("Jane", "Smith", "456 Oak Ave", "Los Angeles", "CA", "90001");
        parent2.setId(2L);
        
        List<Parent> parents = Arrays.asList(parent, parent2);
        when(parentRepository.findAll()).thenReturn(parents);
        
        // When
        List<Parent> result = parentService.getAllParents();
        
        // Then
        assertEquals(2, result.size());
        verify(parentRepository, times(1)).findAll();
    }
    
    @Test
    void testGetParentByIdFound() {
        // Given
        when(parentRepository.findById(1L)).thenReturn(Optional.of(parent));
        
        // When
        Optional<Parent> result = parentService.getParentById(1L);
        
        // Then
        assertTrue(result.isPresent());
        assertEquals("John", result.get().getFirstName());
        assertEquals("Doe", result.get().getLastName());
        verify(parentRepository, times(1)).findById(1L);
    }
    
    @Test
    void testGetParentByIdNotFound() {
        // Given
        when(parentRepository.findById(999L)).thenReturn(Optional.empty());
        
        // When
        Optional<Parent> result = parentService.getParentById(999L);
        
        // Then
        assertFalse(result.isPresent());
        verify(parentRepository, times(1)).findById(999L);
    }
    
    @Test
    void testCreateParent() {
        // Given
        when(parentRepository.save(any(Parent.class))).thenReturn(parent);
        
        // When
        Parent result = parentService.createParent(parent);
        
        // Then
        assertNotNull(result);
        assertEquals("John", result.getFirstName());
        assertEquals("Doe", result.getLastName());
        verify(parentRepository, times(1)).save(parent);
    }
    
    @Test
    void testUpdateParentSuccess() {
        // Given
        Parent updatedParent = new Parent("John", "Updated", "123 Main St", "New York", "NY", "10001");
        when(parentRepository.findById(1L)).thenReturn(Optional.of(parent));
        when(parentRepository.save(any(Parent.class))).thenReturn(updatedParent);
        
        // When
        Parent result = parentService.updateParent(1L, updatedParent);
        
        // Then
        assertNotNull(result);
        assertEquals("Updated", result.getLastName());
        verify(parentRepository, times(1)).findById(1L);
        verify(parentRepository, times(1)).save(any(Parent.class));
    }
    
    @Test
    void testUpdateParentNotFound() {
        // Given
        Parent updatedParent = new Parent("John", "Updated", "123 Main St", "New York", "NY", "10001");
        when(parentRepository.findById(999L)).thenReturn(Optional.empty());
        
        // When
        Parent result = parentService.updateParent(999L, updatedParent);
        
        // Then
        assertNull(result);
        verify(parentRepository, times(1)).findById(999L);
        verify(parentRepository, never()).save(any(Parent.class));
    }
    
    @Test
    void testDeleteParentSuccess() {
        // Given
        when(parentRepository.findById(1L)).thenReturn(Optional.of(parent));
        doNothing().when(parentRepository).delete(parent);
        
        // When
        boolean result = parentService.deleteParent(1L);
        
        // Then
        assertTrue(result);
        verify(parentRepository, times(1)).findById(1L);
        verify(parentRepository, times(1)).delete(parent);
    }
    
    @Test
    void testDeleteParentNotFound() {
        // Given
        when(parentRepository.findById(999L)).thenReturn(Optional.empty());
        
        // When
        boolean result = parentService.deleteParent(999L);
        
        // Then
        assertFalse(result);
        verify(parentRepository, times(1)).findById(999L);
        verify(parentRepository, never()).delete(any(Parent.class));
    }
}
