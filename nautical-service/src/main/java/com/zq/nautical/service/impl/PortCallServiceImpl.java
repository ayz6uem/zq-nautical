package com.zq.nautical.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zq.nautical.common.exception.BusinessException;
import com.zq.nautical.common.exception.ErrorCode;
import com.zq.nautical.dto.PortCallDTO;
import com.zq.nautical.entity.PortCall;
import com.zq.nautical.entity.enums.PortCallStatus;
import com.zq.nautical.mapper.PortCallMapper;
import com.zq.nautical.service.PortCallService;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PortCallServiceImpl implements PortCallService {

    private final PortCallMapper portCallMapper;

    @Override
    public PortCall getById(Long id) {
        PortCall portCall = portCallMapper.selectById(id);
        if (portCall == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND);
        }
        return portCall;
    }

    @Override
    public Page<PortCall> listPage(int page, int size, Long voyageId) {
        Page<PortCall> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<PortCall> wrapper = new LambdaQueryWrapper<>();
        if (voyageId != null) {
            wrapper.eq(PortCall::getVoyageId, voyageId);
        }
        wrapper.orderByDesc(PortCall::getArrivalTime);
        return portCallMapper.selectPage(pageParam, wrapper);
    }

    @Override
    public List<PortCall> listByVoyageId(Long voyageId) {
        return portCallMapper.findByVoyageId(voyageId);
    }

    @Override
    @Transactional
    public PortCall create(PortCallDTO dto) {
        PortCall portCall = new PortCall();
        portCall.setVoyageId(dto.getVoyageId());
        portCall.setPortName(dto.getPortName());
        portCall.setPortCode(dto.getPortCode());
        portCall.setCallType(dto.getCallType());
        portCall.setArrivalTime(dto.getArrivalTime() != null ? dto.getArrivalTime() : LocalDateTime.now());
        portCall.setDepartureTime(dto.getDepartureTime());
        portCall.setCargoLoaded(dto.getCargoLoaded());
        portCall.setCargoDischarged(dto.getCargoDischarged());
        portCall.setBunkerQuantity(dto.getBunkerQuantity());
        portCall.setPortExpenses(dto.getPortExpenses());
        portCall.setAgentName(dto.getAgentName());
        portCall.setStatus(dto.getStatus() != null ? dto.getStatus() : PortCallStatus.ARRIVED);
        portCallMapper.insert(portCall);
        return portCall;
    }

    @Override
    @Transactional
    public PortCall recordDeparture(Long id, LocalDateTime departureTime) {
        PortCall portCall = getById(id);
        if (portCall.getStatus() == PortCallStatus.DEPARTED) {
            throw new BusinessException("该港口停靠已记录离港");
        }
        portCall.setDepartureTime(departureTime != null ? departureTime : LocalDateTime.now());
        portCall.setStatus(PortCallStatus.DEPARTED);
        portCallMapper.updateById(portCall);
        return portCall;
    }

    @Cacheable(value = "ports", key = "'frequency'")
    public List<java.util.Map<String, Object>> getPortCallFrequency() {
        return portCallMapper.findPortCallFrequency();
    }
}
