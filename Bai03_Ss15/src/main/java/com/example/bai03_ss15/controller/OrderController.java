package com.example.bai03_ss15.controller;

import com.example.bai03_ss15.dto.OrderHistoryPage;
import com.example.bai03_ss15.model.OrderStatus;
import com.example.bai03_ss15.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequiredArgsConstructor
public class OrderController {

    private static final Long DEMO_LOGGED_IN_USER_ID = 1L;

    private final OrderService orderService;

    @GetMapping("/orders")
    public String getOrderHistory(
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String direction,
            @RequestParam(required = false) Long userId,
            Model model
    ) {
        Long effectiveUserId = userId != null ? userId : DEMO_LOGGED_IN_USER_ID;
        OrderHistoryPage historyPage = orderService.getOrderHistory(
                effectiveUserId,
                status,
                page,
                size,
                sortBy,
                direction
        );

        model.addAttribute("orders", historyPage.orderPage().getContent());
        model.addAttribute("orderPage", historyPage.orderPage());
        model.addAttribute("currentPage", historyPage.currentPage());
        model.addAttribute("selectedStatus", historyPage.selectedStatus() == null ? "ALL" : historyPage.selectedStatus().name());
        model.addAttribute("sortBy", historyPage.sortBy());
        model.addAttribute("direction", historyPage.direction());
        model.addAttribute("statuses", OrderStatus.values());
        model.addAttribute("userId", effectiveUserId);

        return "order-history";
    }
}

