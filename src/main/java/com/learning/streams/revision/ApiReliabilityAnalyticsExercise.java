package com.learning.streams.revision;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.stream.Collectors;
import java.util.stream.Stream;

enum Environment {
    PRODUCTION,
    STAGING,
    DEVELOPMENT
}

record ApiRequest(String service, String endpoint, Environment environment, int statusCode, long latencyMs) {
    static List<ApiRequest> dummApiRequests() {
        return List.of(

                // Catalog service
                new ApiRequest("Catalog", "GET /products", Environment.PRODUCTION, 200, 120),
                new ApiRequest("Catalog", "GET /products", Environment.PRODUCTION, 200, 150),
                new ApiRequest("Catalog", "GET /products", Environment.PRODUCTION, 500, 90),
                new ApiRequest("Catalog", "GET /products", Environment.PRODUCTION, 200, 140),
                new ApiRequest("Catalog", "GET /products/{id}", Environment.PRODUCTION, 200, 80),
                new ApiRequest("Catalog", "GET /products/{id}", Environment.PRODUCTION, 404, 95),
                new ApiRequest("Catalog", "GET /products/{id}", Environment.PRODUCTION, 200, 110),
                new ApiRequest("Catalog", "GET /products/{id}", Environment.PRODUCTION, 200, 105),
                new ApiRequest("Catalog", "GET /categories", Environment.PRODUCTION, 200, 60),
                new ApiRequest("Catalog", "GET /categories", Environment.PRODUCTION, 200, 70),
                new ApiRequest("Catalog", "GET /categories", Environment.PRODUCTION, 200, 65),
                new ApiRequest("Catalog", "GET /categories", Environment.PRODUCTION, 200, 85),

                // Checkout service
                new ApiRequest("Checkout", "POST /orders", Environment.PRODUCTION, 201, 240),
                new ApiRequest("Checkout", "POST /orders", Environment.PRODUCTION, 201, 310),
                new ApiRequest("Checkout", "POST /orders", Environment.PRODUCTION, 503, 280),
                new ApiRequest("Checkout", "POST /orders", Environment.PRODUCTION, 201, 270),
                new ApiRequest("Checkout", "POST /payments", Environment.PRODUCTION, 200, 420),
                new ApiRequest("Checkout", "POST /payments", Environment.PRODUCTION, 502, 390),
                new ApiRequest("Checkout", "POST /payments", Environment.PRODUCTION, 200, 450),
                new ApiRequest("Checkout", "POST /payments", Environment.PRODUCTION, 200, 410),
                new ApiRequest("Checkout", "GET /orders/{id}", Environment.PRODUCTION, 200, 130),
                new ApiRequest("Checkout", "GET /orders/{id}", Environment.PRODUCTION, 200, 145),
                new ApiRequest("Checkout", "GET /orders/{id}", Environment.PRODUCTION, 404, 125),
                new ApiRequest("Checkout", "GET /orders/{id}", Environment.PRODUCTION, 200, 160),

                // These records should not influence the analytics
                new ApiRequest("Catalog", "GET /products", Environment.STAGING, 500, 900),
                new ApiRequest("Checkout", "GET /health", Environment.PRODUCTION, 200, 5));
    }
}

record EndpointMetrics(
        String endPoint,
        long totalRequests,
        long successfulRequests,
        long clientErrors,
        long serverErrors,
        double averageLatencyMs) {}

record RequestMetrics(long success, long clientErrors, long failure, double averageLatencyMs) {}

record RequestMetricsWithTotalRequest(long totalRequests, RequestMetrics requestMetrics) {}

record SuccessClientMetrics(long successCount, long clientErrorCount) {}

record ServerLatencyMetrics(long serverErrorCount, double averageLatency) {}

public class ApiReliabilityAnalyticsExercise {
    public static void main(String[] args) {
        generateEndpointMetrics();
    }

    static Map<String, List<EndpointMetrics>> generateEndpointMetrics() {
        Stream<ApiRequest> prodRequest = ApiRequest.dummApiRequests().stream()
                .filter(apiRequest -> apiRequest.environment() == Environment.PRODUCTION);
        Stream<ApiRequest> endPoints =
                prodRequest.filter(apiRequest -> !apiRequest.endpoint().contains("/health"));
        var result = endPoints
                .collect(Collectors.groupingBy(
                        apiRequest -> apiRequest.service(),
                        Collectors.collectingAndThen(
                                Collectors.groupingBy(
                                        apiRequest -> apiRequest.endpoint(),
                                        Collectors.teeing(
                                                Collectors.counting(),
                                                Collectors.teeing(
                                                        Collectors.teeing(
                                                                Collectors.filtering(
                                                                        apiRequest -> apiRequest.statusCode() >= 200
                                                                                && apiRequest.statusCode() < 300,
                                                                        Collectors.counting()),
                                                                Collectors.filtering(
                                                                        apiRequest -> apiRequest.statusCode() >= 400
                                                                                && apiRequest.statusCode() < 500,
                                                                        Collectors.counting()),
                                                                (successRequestCount, clientErrorRequestCount) ->
                                                                        new SuccessClientMetrics(
                                                                                successRequestCount,
                                                                                clientErrorRequestCount)),
                                                        Collectors.teeing(
                                                                Collectors.averagingLong(
                                                                        apiRequest -> apiRequest.latencyMs()),
                                                                Collectors.filtering(
                                                                        apiRequest -> apiRequest.statusCode() >= 500,
                                                                        Collectors.counting()),
                                                                (averageLatencyMs, failedRequestCount) ->
                                                                        new ServerLatencyMetrics(
                                                                                failedRequestCount, averageLatencyMs)),
                                                        (successClientMetrics, serverLatencyMetrics) -> {
                                                            return new RequestMetrics(
                                                                    successClientMetrics.successCount(),
                                                                    successClientMetrics.clientErrorCount(),
                                                                    serverLatencyMetrics.serverErrorCount(),
                                                                    serverLatencyMetrics.averageLatency());
                                                        }),
                                                (totalRequests, requestMetrics) -> new RequestMetricsWithTotalRequest(
                                                        totalRequests, requestMetrics))),
                                (entry) -> {
                                    return entry.entrySet().stream()
                                            .sorted(
                                                    Comparator
                                                            .<Entry<String, RequestMetricsWithTotalRequest>>
                                                                    comparingDouble(metrics -> metrics.getValue()
                                                                    .requestMetrics()
                                                                    .averageLatencyMs())
                                                            .reversed()
                                                            .thenComparing(metrics -> metrics.getKey()))
                                            .limit(2)
                                            .collect(Collectors.mapping(
                                                    e -> {
                                                        var requestMetrics =
                                                                e.getValue().requestMetrics();
                                                        var totalRequests =
                                                                e.getValue().totalRequests();
                                                        return new EndpointMetrics(
                                                                e.getKey(),
                                                                totalRequests,
                                                                requestMetrics.success(),
                                                                requestMetrics.clientErrors(),
                                                                requestMetrics.failure(),
                                                                requestMetrics.averageLatencyMs());
                                                    },
                                                    Collectors.toList()));
                                })))
                .entrySet()
                .stream()
                .sorted(Comparator.comparing(entry -> entry.getKey()))
                .collect(Collectors.toMap(
                        Entry::getKey, Entry::getValue, (existing, replacement) -> replacement, LinkedHashMap::new));
        System.out.println(result);
        return result;
    }
}
