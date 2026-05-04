package com.nautical.service;

import com.nautical.common.exception.BusinessException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.nautical.entity.Voyage;
import com.nautical.dao.VoyageMapper;
import com.nautical.service.impl.VoyageServiceImpl;
import com.nautical.entity.enums.VoyageStatus;

@ExtendWith(MockitoExtension.class)
class VoyageStatusTest {

    @Mock
    private VoyageMapper voyageMapper;

    @InjectMocks
    private VoyageServiceImpl voyageService;

    private final Long voyageId = 1L;

    @Test
    void testValidateStatusTransition_PlannedToInProgress_Success() {
        Voyage voyage = new Voyage();
        voyage.setStatus(VoyageStatus.PLANNED.name());
        
        when(voyageMapper.selectById(voyageId)).thenReturn(voyage);
        
        assertDoesNotThrow(() -> {
            voyageService.validateStatusTransition(voyageId, VoyageStatus.IN_PROGRESS);
        });
    }

    @Test
    void testValidateStatusTransition_PlannedToCompleted_Success() {
        Voyage voyage = new Voyage();
        voyage.setStatus(VoyageStatus.PLANNED.name());
        
        when(voyageMapper.selectById(voyageId)).thenReturn(voyage);
        
        assertDoesNotThrow(() -> {
            voyageService.validateStatusTransition(voyageId, VoyageStatus.COMPLETED);
        });
    }

    @Test
    void testValidateStatusTransition_PlannedToCancelled_Success() {
        Voyage voyage = new Voyage();
        voyage.setStatus(VoyageStatus.PLANNED.name());
        
        when(voyageMapper.selectById(voyageId)).thenReturn(voyage);
        
        assertDoesNotThrow(() -> {
            voyageService.validateStatusTransition(voyageId, VoyageStatus.CANCELLED);
        });
    }

    @Test
    void testValidateStatusTransition_InProgressToCompleted_Success() {
        Voyage voyage = new Voyage();
        voyage.setStatus(VoyageStatus.IN_PROGRESS.name());
        
        when(voyageMapper.selectById(voyageId)).thenReturn(voyage);
        
        assertDoesNotThrow(() -> {
            voyageService.validateStatusTransition(voyageId, VoyageStatus.COMPLETED);
        });
    }

    @Test
    void testValidateStatusTransition_InProgressToCancelled_Success() {
        Voyage voyage = new Voyage();
        voyage.setStatus(VoyageStatus.IN_PROGRESS.name());
        
        when(voyageMapper.selectById(voyageId)).thenReturn(voyage);
        
        assertDoesNotThrow(() -> {
            voyageService.validateStatusTransition(voyageId, VoyageStatus.CANCELLED);
        });
    }

    @Test
    void testValidateStatusTransition_InProgressToPlanned_ThrowsException() {
        Voyage voyage = new Voyage();
        voyage.setStatus(VoyageStatus.IN_PROGRESS.name());
        
        when(voyageMapper.selectById(voyageId)).thenReturn(voyage);
        
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            voyageService.validateStatusTransition(voyageId, VoyageStatus.PLANNED);
        });
        
        assertTrue(exception.getMessage().contains("状态") || exception.getMessage().contains("无法"));
    }

    @Test
    void testValidateStatusTransition_CompletedToPlanned_ThrowsException() {
        Voyage voyage = new Voyage();
        voyage.setStatus(VoyageStatus.COMPLETED.name());
        
        when(voyageMapper.selectById(voyageId)).thenReturn(voyage);
        
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            voyageService.validateStatusTransition(voyageId, VoyageStatus.PLANNED);
        });
        
        assertTrue(exception.getMessage().contains("状态") || exception.getMessage().contains("无法"));
    }

    @Test
    void testValidateStatusTransition_CompletedToInProgress_ThrowsException() {
        Voyage voyage = new Voyage();
        voyage.setStatus(VoyageStatus.COMPLETED.name());
        
        when(voyageMapper.selectById(voyageId)).thenReturn(voyage);
        
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            voyageService.validateStatusTransition(voyageId, VoyageStatus.IN_PROGRESS);
        });
        
        assertTrue(exception.getMessage().contains("状态") || exception.getMessage().contains("无法"));
    }

    @Test
    void testValidateStatusTransition_CancelledToAny_ThrowsException() {
        Voyage voyage = new Voyage();
        voyage.setStatus(VoyageStatus.CANCELLED.name());
        
        when(voyageMapper.selectById(voyageId)).thenReturn(voyage);
        
        for (VoyageStatus target : VoyageStatus.values()) {
            if (target != VoyageStatus.CANCELLED) {
                assertThrows(BusinessException.class, () -> {
                    voyageService.validateStatusTransition(voyageId, target);
                });
            }
        }
    }

    @Test
    void testIsValidTransition_PlannedToInProgress() {
        assertTrue(voyageService.isValidTransition(VoyageStatus.PLANNED, VoyageStatus.IN_PROGRESS));
    }

    @Test
    void testIsValidTransition_PlannedToCompleted() {
        assertTrue(voyageService.isValidTransition(VoyageStatus.PLANNED, VoyageStatus.COMPLETED));
    }

    @Test
    void testIsValidTransition_PlannedToCancelled() {
        assertTrue(voyageService.isValidTransition(VoyageStatus.PLANNED, VoyageStatus.CANCELLED));
    }

    @Test
    void testIsValidTransition_InProgressToCompleted() {
        assertTrue(voyageService.isValidTransition(VoyageStatus.IN_PROGRESS, VoyageStatus.COMPLETED));
    }

    @Test
    void testIsValidTransition_InProgressToCancelled() {
        assertTrue(voyageService.isValidTransition(VoyageStatus.IN_PROGRESS, VoyageStatus.CANCELLED));
    }

    @Test
    void testIsValidTransition_InProgressToPlanned() {
        assertFalse(voyageService.isValidTransition(VoyageStatus.IN_PROGRESS, VoyageStatus.PLANNED));
    }

    @Test
    void testIsValidTransition_CompletedToAnyExceptItself() {
        assertFalse(voyageService.isValidTransition(VoyageStatus.COMPLETED, VoyageStatus.PLANNED));
        assertFalse(voyageService.isValidTransition(VoyageStatus.COMPLETED, VoyageStatus.IN_PROGRESS));
        assertFalse(voyageService.isValidTransition(VoyageStatus.COMPLETED, VoyageStatus.CANCELLED));
        assertTrue(voyageService.isValidTransition(VoyageStatus.COMPLETED, VoyageStatus.COMPLETED));
    }

    @Test
    void testIsValidTransition_CancelledToAnyExceptItself() {
        assertFalse(voyageService.isValidTransition(VoyageStatus.CANCELLED, VoyageStatus.PLANNED));
        assertFalse(voyageService.isValidTransition(VoyageStatus.CANCELLED, VoyageStatus.IN_PROGRESS));
        assertFalse(voyageService.isValidTransition(VoyageStatus.CANCELLED, VoyageStatus.COMPLETED));
        assertTrue(voyageService.isValidTransition(VoyageStatus.CANCELLED, VoyageStatus.CANCELLED));
    }

    @Test
    void testVoyage_Create() {
        Voyage voyage = new Voyage();
        voyage.setId(1L);
        voyage.setVesselId(1L);
        voyage.setVoyageNo("VOY-2024-001");
        voyage.setDeparturePort("Shanghai");
        voyage.setArrivalPort("Ningbo");
        voyage.setStatus(VoyageStatus.PLANNED.name());
        voyage.setDistance(150.0);
        
        assertNotNull(voyage);
        assertEquals("VOY-2024-001", voyage.getVoyageNo());
        assertEquals("Shanghai", voyage.getDeparturePort());
        assertEquals("Ningbo", voyage.getArrivalPort());
        assertEquals(VoyageStatus.PLANNED.name(), voyage.getStatus());
        assertEquals(150.0, voyage.getDistance());
    }

    @Test
    void testVoyageStatusEnum_Values() {
        assertNotNull(VoyageStatus.PLANNED);
        assertNotNull(VoyageStatus.IN_PROGRESS);
        assertNotNull(VoyageStatus.COMPLETED);
        assertNotNull(VoyageStatus.CANCELLED);
        assertEquals(4, VoyageStatus.values().length);
    }
}
