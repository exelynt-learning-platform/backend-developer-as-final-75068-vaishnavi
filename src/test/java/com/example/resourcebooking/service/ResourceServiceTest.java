package com.example.resourcebooking.service;

import com.example.resourcebooking.dto.resource.ResourceRequest;
import com.example.resourcebooking.dto.resource.ResourceResponse;
import com.example.resourcebooking.dto.resource.ResourceUpdateRequest;
import com.example.resourcebooking.entity.Resource;
import com.example.resourcebooking.exception.ResourceNotFoundException;
import com.example.resourcebooking.repository.ResourceRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ResourceServiceTest {

    @Mock
    private ResourceRepository resourceRepository;

    @InjectMocks
    private ResourceService resourceService;

    private Resource resource;

    @BeforeEach
    void setUp() {
        resource = new Resource(1L, "Conference Room A", "Large room", "ROOM", true);
    }

    @Test
    void getAllResources_ReturnsList() {
        when(resourceRepository.findAll()).thenReturn(List.of(resource));

        List<ResourceResponse> responses = resourceService.getAllResources();

        assertEquals(1, responses.size());
        assertEquals("Conference Room A", responses.get(0).getName());
    }

    @Test
    void getResourceById_Success() {
        when(resourceRepository.findById(1L)).thenReturn(Optional.of(resource));

        ResourceResponse response = resourceService.getResourceById(1L);

        assertNotNull(response);
        assertEquals("Conference Room A", response.getName());
    }

    @Test
    void getResourceById_NotFound_ThrowsException() {
        when(resourceRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> resourceService.getResourceById(99L));
    }

    @Test
    void createResource_Success() {
        ResourceRequest request = new ResourceRequest("Projector", "4K HD", "EQUIPMENT", true);
        Resource savedResource = new Resource(2L, "Projector", "4K HD", "EQUIPMENT", true);

        when(resourceRepository.save(any(Resource.class))).thenReturn(savedResource);

        ResourceResponse response = resourceService.createResource(request);

        assertNotNull(response);
        assertEquals("Projector", response.getName());
    }

    @Test
    void updateResource_Success() {
        ResourceUpdateRequest request = new ResourceUpdateRequest("Updated Room A", null, null, false);
        when(resourceRepository.findById(1L)).thenReturn(Optional.of(resource));
        when(resourceRepository.save(any(Resource.class))).thenReturn(resource);

        ResourceResponse response = resourceService.updateResource(1L, request);

        assertNotNull(response);
        assertEquals("Updated Room A", resource.getName());
        assertEquals(false, resource.getAvailable());
    }

    @Test
    void deleteResource_Success() {
        when(resourceRepository.findById(1L)).thenReturn(Optional.of(resource));

        resourceService.deleteResource(1L);

        verify(resourceRepository).delete(resource);
    }
}
