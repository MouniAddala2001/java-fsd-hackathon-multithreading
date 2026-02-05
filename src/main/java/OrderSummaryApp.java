import java.util.List;
import java.util.Map;

import com.greenko.model.AnalyticsResult;
import com.greenko.model.Order;
import com.greenko.util.OrderAnalytics;
import com.greenko.util.OrderLoader;

public class OrderSummaryApp {

	public static void main(String[] args) {

		System.out.println("Order Summary Application\n");

		System.out.println("Loading orders from the csv file");
		List<Order> orders = OrderLoader.loadOrders("orders.csv");

		if (orders.isEmpty()) {
			System.err.println("No orders were loaded from the file so the application is stopping");
			return;
		}

		OrderAnalytics analytics = new OrderAnalytics();

		System.out.println("Calculating total revenue for delivered orders");
		double totalRevenue = analytics.getTotalRevenueForDeliveredOrders(orders);
		System.out.printf("Total revenue %.2f\n\n", totalRevenue);

		System.out.println("Calculating revenue for each city");
		Map<String, Double> revenuePerCity = analytics.getRevenuePerCity(orders);
		System.out.println("Revenue by city");
		revenuePerCity.forEach((city, revenue) -> System.out.printf("City %s Revenue %.2f\n", city, revenue));

		System.out.println("\nCalculating top three categories by revenue");
		Map<String, Double> top3Categories = analytics.getTop3CategoriesByRevenue(orders);
		int rank = 1;
		for (Map.Entry<String, Double> entry : top3Categories.entrySet()) {
			System.out.printf("Rank %d Category %s Revenue %.2f\n", rank++, entry.getKey(), entry.getValue());
		}
		System.out.println("\nStarting parallel analytics computation");
		System.out.println("Computing all analytics using executor service");

		long startTime = System.currentTimeMillis();
		AnalyticsResult result = analytics.computeAllAnalyticsInParallel(orders);
		long endTime = System.currentTimeMillis();

		System.out.println("\nResults from parallel computation");
		System.out.printf("Total revenue for delivered orders %.2f\n", result.getTotalRevenueForDelivered());
		System.out.println("Revenue by city " + result.getRevenuePerCity());
		System.out.println("Top three categories " + result.getTop3Categories());
		System.out.printf("Parallel execution time %d milliseconds\n", endTime - startTime);
	}
}
