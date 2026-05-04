package com.zq.nautical.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zq.nautical.common.constant.NauticalConstants;
import com.zq.nautical.common.exception.BusinessException;
import com.zq.nautical.common.exception.ErrorCode;
import com.zq.nautical.common.util.DateUtils;
import com.zq.nautical.entity.CrewMember;
import com.zq.nautical.entity.enums.CrewStatus;
import com.zq.nautical.mapper.CrewMemberMapper;
import com.zq.nautical.service.CrewMemberService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CrewMemberServiceImpl implements CrewMemberService {

    private final CrewMemberMapper crewMemberMapper;

    @Override
    public CrewMember getById(Long id) {
        CrewMember crew = crewMemberMapper.selectById(id);
        if (crew == null) {
            throw new BusinessException(ErrorCode.CREW_NOT_FOUND);
        }
        return crew;
    }

    @Override
    public Page<CrewMember> listPage(int page, int size, Long vesselId, CrewStatus status) {
        Page<CrewMember> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<CrewMember> wrapper = new LambdaQueryWrapper<>();
        if (vesselId != null) {
            wrapper.eq(CrewMember::getVesselId, vesselId);
        }
        if (status != null) {
            wrapper.eq(CrewMember::getStatus, status);
        }
        wrapper.orderByAsc(CrewMember::getRank);
        return crewMemberMapper.selectPage(pageParam, wrapper);
    }

    @Override
    public List<CrewMember> listByVesselId(Long vesselId) {
        return crewMemberMapper.findByVesselId(vesselId);
    }

    @Override
    public List<CrewMember> listCertificateExpiring() {
        LocalDate today = DateUtils.todayUtc();
        LocalDate warningStart = today.plusDays(NauticalConstants.CERTIFICATE_EXPIRY_WARNING_DAYS);
        return crewMemberMapper.findCertificateExpiringBetween(today, warningStart);
    }

    @Override
    @Transactional
    public CrewMember create(CrewMember crew) {
        crewMemberMapper.insert(crew);
        return crew;
    }

    @Override
    @Transactional
    public CrewMember update(CrewMember crew) {
        getById(crew.getId());
        crewMemberMapper.updateById(crew);
        return crew;
    }

    @Override
    @Transactional
    public void delete(Long id) {
        getById(id);
        crewMemberMapper.deleteById(id);
    }

    @Override
    public boolean isCertificateExpiring(CrewMember crew) {
        if (crew.getCertificateExpiry() == null) {
            return false;
        }
        LocalDate today = DateUtils.todayUtc();
        LocalDate expiryDate = crew.getCertificateExpiry();
        long daysUntilExpiry = DateUtils.daysBetween(today, expiryDate);
        return daysUntilExpiry <= NauticalConstants.CERTIFICATE_EXPIRY_WARNING_DAYS && daysUntilExpiry >= 0;
    }
}
