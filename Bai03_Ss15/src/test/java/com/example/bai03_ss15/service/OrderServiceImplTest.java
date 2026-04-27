package com.example.bai03_ss15.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import com.example.bai03_ss15.dto.OrderHistoryPage;
import com.example.bai03_ss15.model.Order;
import com.example.bai03_ss15.model.OrderStatus;
import com.example.bai03_ss15.repository.OrderRepository;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

class OrderServiceImplTest {

    @Mock
    private OrderRepository orderRepository;

    private OrderServiceImpl orderService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        orderService = new OrderServiceImpl(orderRepository);
    }

    @Test
    void shouldFallbackToFirstPageWhenNegativePage() {
        Page<Order> emptyPage = new PageImpl<>(List.of(), PageRequest.of(0, 10), 0);
        when(orderRepository.findByUserId(eq(1L), any())).thenReturn(emptyPage);

        OrderHistoryPage result = orderService.getOrderHistory(1L, "ALL", -5, 10, "createdAt", "desc");

        assertEquals(0, result.currentPage());
    }

    @Test
    void shouldFallbackToLastPageWhenPageExceedsRange() {
        Page<Order> firstLookup = new PageImpl<>(List.of(), PageRequest.of(99, 10), 15);
        Page<Order> lastLookup = new PageImpl<>(List.of(), PageRequest.of(1, 10), 15);

        when(orderRepository.findByUserId(eq(1L), any()))
                .thenReturn(firstLookup)
                .thenReturn(lastLookup);

        OrderHistoryPage result = orderService.getOrderHistory(1L, "ALL", 99, 10, "createdAt", "desc");

        assertEquals(1, result.currentPage());
    }

    @Test
    void shouldUseDefaultSortWhenSortByIsInvalid() {
        Page<Order> page = new PageImpl<>(List.of(), PageRequest.of(0, 10), 0);
        when(orderRepository.findByUserId(eq(1L), any())).thenReturn(page);

        OrderHistoryPage result = orderService.getOrderHistory(1L, "ALL", 0, 10, "cot_linh_tinh", "asc");

        assertEquals("createdAt", result.sortBy());
    }

    @Test
    void shouldFilterByStatusWhenStatusIsValid() {
        Page<Order> page = new PageImpl<>(List.of(), PageRequest.of(0, 10), 0);
        when(orderRepository.findByUserIdAndStatus(eq(1L), eq(OrderStatus.SHIPPING), any())).thenReturn(page);

        OrderHistoryPage result = orderService.getOrderHistory(1L, "SHIPPING", 0, 10, "createdAt", "desc");

        assertEquals(OrderStatus.SHIPPING, result.selectedStatus());
    }
}

