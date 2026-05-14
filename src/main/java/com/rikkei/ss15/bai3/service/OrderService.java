package com.rikkei.ss15.bai3.service;

import com.rikkei.ss15.bai3.entity.Order;
import com.rikkei.ss15.bai3.entity.OrderStatus;
import com.rikkei.ss15.bai3.repository.OrderRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Set;

@Service
public class OrderService {

    private static final int DEFAULT_PAGE_SIZE = 10;
    private static final String DEFAULT_SORT_BY = "createdAt";
    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of("createdAt", "totalAmount");
    private static final Map<String, Sort.Direction> ALLOWED_DIRECTIONS = Map.of(
            "asc", Sort.Direction.ASC,
            "desc", Sort.Direction.DESC
    );

    private final OrderRepository orderRepository;

    public OrderService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    public Page<Order> getOrderHistory(Long userId, String status, int page, String sortBy, String direction) {
        int safePage = Math.max(page, 0);
        String safeSortBy = ALLOWED_SORT_FIELDS.contains(sortBy) ? sortBy : DEFAULT_SORT_BY;
        Sort.Direction safeDirection = ALLOWED_DIRECTIONS.getOrDefault(
                direction == null ? "desc" : direction.toLowerCase(),
                Sort.Direction.DESC
        );

        Pageable pageable = PageRequest.of(safePage, DEFAULT_PAGE_SIZE, Sort.by(safeDirection, safeSortBy));
        Page<Order> result = queryOrders(userId, status, pageable);

        if (result.getTotalPages() > 0 && safePage >= result.getTotalPages()) {
            pageable = PageRequest.of(result.getTotalPages() - 1, DEFAULT_PAGE_SIZE, Sort.by(safeDirection, safeSortBy));
            result = queryOrders(userId, status, pageable);
        }

        return result;
    }

    private Page<Order> queryOrders(Long userId, String status, Pageable pageable) {
        OrderStatus orderStatus = parseStatus(status);
        if (orderStatus == null) {
            return orderRepository.findByUserId(userId, pageable);
        }
        return orderRepository.findByUserIdAndStatus(userId, orderStatus, pageable);
    }

    private OrderStatus parseStatus(String status) {
        if (status == null || status.isBlank() || "ALL".equalsIgnoreCase(status)) {
            return null;
        }

        try {
            return OrderStatus.valueOf(status.toUpperCase());
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }
}
