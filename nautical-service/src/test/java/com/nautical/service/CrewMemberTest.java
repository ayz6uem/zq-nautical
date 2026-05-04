package com.nautical.service;

import com.nautical.common.constants.NauticalConstants;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.nautical.entity.CrewMember;
import com.nautical.dao.CrewMemberMapper;
import com.nautical.service.impl.CrewMemberServiceImpl;
import com.nautical.entity.enums.CrewStatus;

@ExtendWith(MockitoExtension.class)
class CrewMemberTest {

    @Mock
    private CrewMemberMapper crewMemberMapper;

    @InjectMocks
    private CrewMemberServiceImpl crewMemberService;

    private final Long crewMemberId = 1L;
    private final Long vesselId = 1L;

    @Test
    void testIsCertificateExpiring_MoreThan90Days_ReturnsFalse() {
        LocalDate expiryDate = LocalDate.now().plusDays(100);
        assertFalse(crewMemberService.isCertificateExpiring(expiryDate));
    }

    @Test
    void testIsCertificateExpiring_Exactly90Days_ReturnsTrue() {
        LocalDate expiryDate = LocalDate.now().plusDays(NauticalConstants.CERTIFICATE_WARNING_DAYS);
        assertTrue(crewMemberService.isCertificateExpiring(expiryDate));
    }

    @Test
    void testIsCertificateExpiring_LessThan90Days_ReturnsTrue() {
        LocalDate expiryDate = LocalDate.now().plusDays(30);
        assertTrue(crewMemberService.isCertificateExpiring(expiryDate));
    }

    @Test
    void testIsCertificateExpiring_AlreadyExpired_ReturnsTrue() {
        LocalDate expiryDate = LocalDate.now().minusDays(10);
        assertTrue(crewMemberService.isCertificateExpiring(expiryDate));
    }

    @Test
    void testIsCertificateExpiring_NullDate_ReturnsFalse() {
        assertFalse(crewMemberService.isCertificateExpiring(null));
    }

    @Test
    void testCertificateWarningDaysConstant() {
        assertEquals(90, NauticalConstants.CERTIFICATE_WARNING_DAYS);
    }

    @Test
    void testCrewMember_Create() {
        CrewMember crew = new CrewMember();
        crew.setId(1L);
        crew.setVesselId(1L);
        crew.setName("John Smith");
        crew.setRank("CAPTAIN");
        crew.setCertificateNo("CERT-001");
        crew.setCertificateExpiry(LocalDate.now().plusDays(365));
        crew.setNationality("China");
        crew.setPassportNo("PASSPORT-001");
        crew.setJoinedDate(LocalDate.now().minusDays(100));
        crew.setStatus(CrewStatus.ON_BOARD.name());
        
        assertNotNull(crew);
        assertEquals("John Smith", crew.getName());
        assertEquals("CAPTAIN", crew.getRank());
        assertEquals("CERT-001", crew.getCertificateNo());
        assertEquals(CrewStatus.ON_BOARD.name(), crew.getStatus());
    }

    @Test
    void testDaysUntilExpiry_Positive() {
        LocalDate expiryDate = LocalDate.now().plusDays(45);
        long days = java.time.temporal.ChronoUnit.DAYS.between(LocalDate.now(), expiryDate);
        assertTrue(days > 0 && days <= 90);
    }

    @Test
    void testDaysUntilExpiry_Negative() {
        LocalDate expiryDate = LocalDate.now().minusDays(10);
        long days = java.time.temporal.ChronoUnit.DAYS.between(LocalDate.now(), expiryDate);
        assertTrue(days < 0);
    }

    @Test
    void testOnBoardStatus() {
        CrewMember crew = new CrewMember();
        crew.setStatus(CrewStatus.ON_BOARD.name());
        assertEquals(CrewStatus.ON_BOARD.name(), crew.getStatus());
    }

    @Test
    void testOnLeaveStatus() {
        CrewMember crew = new CrewMember();
        crew.setStatus(CrewStatus.ON_LEAVE.name());
        assertEquals(CrewStatus.ON_LEAVE.name(), crew.getStatus());
    }

    @Test
    void testTransferredStatus() {
        CrewMember crew = new CrewMember();
        crew.setStatus(CrewStatus.TRANSFERRED.name());
        assertEquals(CrewStatus.TRANSFERRED.name(), crew.getStatus());
    }
}
