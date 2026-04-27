package com.example.bai03_ss15.service;

import com.example.bai03_ss15.dto.OrderHistoryPage;
import com.example.bai03_ss15.model.Order;
import com.example.bai03_ss15.model.OrderStatus;
import com.example.bai03_ss15.repository.OrderRepository;
import java.util.Locale;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private static final int DEFAULT_PAGE = 0;
    private static final int DEFAULT_SIZE = 10;
    private static final int MAX_SIZE = 100;
    private static final String DEFAULT_SORT_BY = "createdAt";
    private static final String DEFAULT_DIRECTION = "desc";
    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of("createdAt", "totalAmount");

    private final OrderRepository orderRepository;

    @Override
    public OrderHistoryPage getOrderHistory(
            Long userId,
            String status,
            Integer page,
            Integer size,
            String sortBy,
            String direction
    ) {
        int safePage = normalizePage(page);
        int safeSize = normalizeSize(size);
        String safeSortBy = normalizeSortBy(sortBy);
        String safeDirection = normalizeDirection(direction);
        OrderStatus selectedStatus = normalizeStatus(status);

        Pageable pageable = buildPageable(safePage, safeSize, safeSortBy, safeDirection);
        Page<Order> resultPage = queryOrders(userId, selectedStatus, pageable);

        if (safePage >= resultPage.getTotalPages() && resultPage.getTotalPages() > 0) {
            safePage = resultPage.getTotalPages() - 1;
            pageable = buildPageable(safePage, safeSize, safeSortBy, safeDirection);
            resultPage = queryOrders(userId, selectedStatus, pageable);
        }

        return new OrderHistoryPage(resultPage, safePage, safeSize, safeSortBy, safeDirection, selectedStatus);
    }

    private Page<Order> queryOrders(Long userId, OrderStatus status, Pageable pageable) {
        if (status == null) {
            return orderRepository.findByUserId(userId, pageable);
        }
        return orderRepository.findByUserIdAndStatus(userId, status, pageable);
    }

    private Pageable buildPageable(int page, int size, String sortBy, String direction) {
        Sort sort = "asc".equalsIgnoreCase(direction)
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();
        return PageRequest.of(page, size, sort);
    }

    private int normalizePage(Integer page) {
        if (page == null || page < 0) {
            return DEFAULT_PAGE;
        }
        return page;
    }

    private int normalizeSize(Integer size) {
        if (size == null || size <= 0) {
            return DEFAULT_SIZE;
        }
        return Math.min(size, MAX_SIZE);
    }

    private String normalizeSortBy(String sortBy) {
        if (sortBy == null || !ALLOWED_SORT_FIELDS.contains(sortBy)) {
            return DEFAULT_SORT_BY;
        }
        return sortBy;
    }

    private String normalizeDirection(String direction) {
        if (direction == null) {
            return DEFAULT_DIRECTION;
        }
        String normalized = direction.toLowerCase(Locale.ROOT);
        if (!"asc".equals(normalized) && !"desc".equals(normalized)) {
            return DEFAULT_DIRECTION;
        }
        return normalized;
    }

    private OrderStatus normalizeStatus(String status) {
        if (status == null || status.isBlank() || "ALL".equalsIgnoreCase(status)) {
            return null;
        }
        try {
            return OrderStatus.valueOf(status.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }
}

