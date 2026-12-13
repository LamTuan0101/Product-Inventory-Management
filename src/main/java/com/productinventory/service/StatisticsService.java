package com.productinventory.service;

import com.productinventory.dto.response.StatisticsResponse;

public interface StatisticsService {

    StatisticsResponse getStatistics(int lowStockThreshold, int top);
}
