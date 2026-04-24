package com.eventdriven.order.service;

import com.eventdriven.common.dto.OrderCreatedEvent;
import com.eventdriven.common.enums.OrderStatus;
import com.eventdriven.order.dto.CreateOrderRequest;
import com.eventdriven.order.dto.OrderResponse;
import com.eventdriven.order.entity.Order;
import com.eventdriven.order.repository.OrderRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class OrderService {

	private static final Logger logger = LoggerFactory.getLogger(OrderService.class);

	@Autowired
	private OrderRepository orderRepository;

	@Autowired
	private KafkaProducerService kafkaProducerService;

	@Transactional
	public OrderResponse createOrder(CreateOrderRequest request) {
		// Idempotency check: if transactionId already exists, return existing order
		Order existingOrder = orderRepository.findByTransactionId(request.getTransactionId()).orElse(null);
		if (existingOrder != null) {
			logger.info("Duplicate request detected for transactionId={}, returning existing orderId={}",
					request.getTransactionId(), existingOrder.getOrderId());
			return convertToResponse(existingOrder);
		}

		// Generate unique orderId
		String orderId = "ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

		Order order = new Order();
		order.setOrderId(orderId);
		order.setTransactionId(request.getTransactionId());
		order.setCustomerId(request.getCustomerId());
		order.setAmount(request.getAmount());
		order.setCurrency(request.getCurrency() != null ? request.getCurrency() : "USD");
		order.setItems(request.getItems());
		order.setStatus(OrderStatus.PENDING);

		Order savedOrder = orderRepository.save(order);
		logger.info("Order created: orderId={}, transactionId={}", orderId, request.getTransactionId());

		// Publish Kafka event
		OrderCreatedEvent.OrderData eventData = new OrderCreatedEvent.OrderData();
		eventData.setOrderId(orderId);
		eventData.setTransactionId(request.getTransactionId());
		eventData.setCustomerId(request.getCustomerId());
		eventData.setAmount(request.getAmount());
		eventData.setCurrency(order.getCurrency());
		eventData.setItems(request.getItems());

		// Use orderId as correlationId for simplicity; in real world use request header
		OrderCreatedEvent event = new OrderCreatedEvent(orderId, eventData);
		kafkaProducerService.sendOrderCreatedEvent(event);

		return convertToResponse(savedOrder);
	}

	public OrderResponse getOrder(String orderId) {
		Order order = orderRepository.findByOrderId(orderId)
				.orElseThrow(() -> new RuntimeException("Order not found: " + orderId));
		return convertToResponse(order);
	}

	public OrderResponse getOrderStatus(String orderId) {
		// Same as getOrder, but could return minimal fields
		return getOrder(orderId);
	}

	@Transactional
	public void updateOrderStatus(String orderId, OrderStatus status) {
		Order order = orderRepository.findByOrderId(orderId)
				.orElseThrow(() -> new RuntimeException("Order not found: " + orderId));
		order.setStatus(status);
		orderRepository.save(order);
		logger.info("Order status updated: orderId={}, status={}", orderId, status);
	}

	private OrderResponse convertToResponse(Order order) {
		OrderResponse response = new OrderResponse();
		response.setOrderId(order.getOrderId());
		response.setTransactionId(order.getTransactionId());
		response.setCustomerId(order.getCustomerId());
		response.setAmount(order.getAmount());
		response.setCurrency(order.getCurrency());
		response.setItems(order.getItems());
		response.setStatus(order.getStatus());
		response.setCreatedAt(order.getCreatedAt());
		response.setUpdatedAt(order.getUpdatedAt());
		return response;
	}

	public List<OrderResponse> getAllOrders() {
		return orderRepository.findAll().stream().map(this::convertToResponse).collect(Collectors.toList());
	}
}