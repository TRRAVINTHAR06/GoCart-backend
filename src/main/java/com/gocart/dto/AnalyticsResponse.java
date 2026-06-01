package com.gocart.dto;

import lombok.*;
import java.math.BigDecimal;
import java.util.Map;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class AnalyticsResponse {
    private BigDecimal totalRevenue;
    private BigDecimal todayRevenue;
    private Long totalOrders;
    private Long todayOrders;
    private Long totalProducts;
    private Long lowStockProducts;
    private Long totalCustomers;
    private Map<String, BigDecimal> revenueByCategory;
}
