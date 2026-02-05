package com.greenko.util;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.Collectors;

import com.greenko.model.AnalyticsResult;
import com.greenko.model.Order;
import com.greenko.model.OrderStatus;

public class OrderAnalytics {

	public double getTotalRevenueForDeliveredOrders(List<Order> orders) {
		if (orders == null || orders.isEmpty()) {
			return 0.0;
		}

		return orders.stream().filter(o -> o != null && o.getStatus() == OrderStatus.DELIVERED)
				.mapToDouble(Order::getAmount).sum();
	}

	public Map<String, Double> getRevenuePerCity(List<Order> orders) {
		if (orders == null || orders.isEmpty()) {
			return Collections.emptyMap();
		}

		return orders.stream().filter(o -> o != null && o.getCity() != null)
				.collect(Collectors.groupingBy(Order::getCity, Collectors.summingDouble(Order::getAmount)));
	}

	public Map<String, Double> getTop3CategoriesByRevenue(List<Order> orders) {
		if (orders == null || orders.isEmpty()) {
			return Collections.emptyMap();
		}

		return orders.stream().filter(o -> o != null && o.getCategory() != null)
				.collect(Collectors.groupingBy(Order::getCategory, Collectors.summingDouble(Order::getAmount)))
				.entrySet().stream().sorted(Map.Entry.<String, Double>comparingByValue().reversed()).limit(3)
				.collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (a, b) -> a, LinkedHashMap::new));
	}

	public AnalyticsResult computeAllAnalyticsInParallel(List<Order> orders) {

		if (orders == null || orders.isEmpty()) {
			return new AnalyticsResult(0.0, Collections.emptyMap(), Collections.emptyMap());
		}

		ExecutorService executor = Executors.newFixedThreadPool(3);

		try {
			Callable<Double> totalRevenueTask = () -> getTotalRevenueForDeliveredOrders(orders);

			Callable<Map<String, Double>> revenuePerCityTask = () -> getRevenuePerCity(orders);

			Callable<Map<String, Double>> topCategoriesTask = () -> getTop3CategoriesByRevenue(orders);

			Future<Double> totalRevenueFuture = executor.submit(totalRevenueTask);
			Future<Map<String, Double>> cityFuture = executor.submit(revenuePerCityTask);
			Future<Map<String, Double>> categoryFuture = executor.submit(topCategoriesTask);

			return new AnalyticsResult(totalRevenueFuture.get(), cityFuture.get(), categoryFuture.get());

		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
			throw new RuntimeException("Parallel execution interrupted", e);
		} catch (ExecutionException e) {
			throw new RuntimeException("Error during analytics computation", e);
		} finally {
			executor.shutdown();
		}
	}

}
