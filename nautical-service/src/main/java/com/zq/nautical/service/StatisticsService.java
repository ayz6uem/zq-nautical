package com.zq.nautical.service;

import com.zq.nautical.dto.StatisticsDTO;

public interface StatisticsService {

    StatisticsDTO getOverallStatistics();

    byte[] exportVoyageReport(Long voyageId);
}
