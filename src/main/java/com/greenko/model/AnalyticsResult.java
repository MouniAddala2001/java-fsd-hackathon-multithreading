package com.greenko.model;

import java.util.Map;

public class AnalyticsResult {

	private final double totalRevenueForDelivered;
	private final Map<String, Double> revenuePerCity;
	private final Map<String, Double> top3Categories;

	public AnalyticsResult(double totalRevenueForDelivered, Map<String, Double> revenuePerCity,
			Map<String, Double> top3Categories) {
		this.totalRevenueForDelivered = totalRevenueForDelivered;
		this.revenuePerCity = revenuePerCity;
		this.top3Categories = top3Categories;
	}

	public double getTotalRevenueForDelivered() {
		return totalRevenueForDelivered;
	}

	public Map<String, Double> getRevenuePerCity() {
		return revenuePerCity;
	}

	public Map<String, Double> getTop3Categories() {
		return top3Categories;
	}

	@Override
	public String toString() {
		return String.format("AnalyticsResult{totalRevenue=%.2f, revenuePerCity=%s, top3Categories=%s}",
				totalRevenueForDelivered, revenuePerCity, top3Categories);
	}

}
