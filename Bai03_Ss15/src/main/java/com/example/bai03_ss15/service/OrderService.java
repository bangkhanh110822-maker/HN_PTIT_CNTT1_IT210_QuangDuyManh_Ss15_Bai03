package com.example.bai03_ss15.service;

import com.example.bai03_ss15.dto.OrderHistoryPage;

public interface OrderService {

    OrderHistoryPage getOrderHistory(
            Long userId,
            String status,
            Integer page,
            Integer size,
            String sortBy,
            String direction
    );
}

