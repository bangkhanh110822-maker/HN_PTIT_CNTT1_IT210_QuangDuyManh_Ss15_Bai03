package com.example.bai03_ss15.dto;

import com.example.bai03_ss15.model.Order;
import com.example.bai03_ss15.model.OrderStatus;
import org.springframework.data.domain.Page;

public record OrderHistoryPage(
        Page<Order> orderPage,
        int currentPage,
        int pageSize,
        String sortBy,
        String direction,
        OrderStatus selectedStatus
) {
}

