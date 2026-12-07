package com.learning.streams.revision;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collector;
import java.util.stream.Collectors;

enum MovementType {
    INBOUND,
    OUTBOUND
}

record InventoryMovement(String sku, String warehouse, MovementType type, int quantity, String supplier) {
    static List<InventoryMovement> movements = List.of(
            // SKU A-100
            new InventoryMovement("A-100", "WH-1", MovementType.INBOUND, 50, "North Supplies"),
            new InventoryMovement("A-100", "WH-1", MovementType.OUTBOUND, 20, null),
            new InventoryMovement("A-100", "WH-2", MovementType.INBOUND, 30, "East Supplies"),
            new InventoryMovement("A-100", "WH-2", MovementType.OUTBOUND, 5, null),

            // SKU B-200
            new InventoryMovement("B-200", "WH-1", MovementType.OUTBOUND, 15, null),
            new InventoryMovement("B-200", "WH-1", MovementType.INBOUND, 10, "West Supplies"),
            new InventoryMovement("B-200", "WH-2", MovementType.OUTBOUND, 8, null),
            new InventoryMovement("B-200", "WH-2", MovementType.INBOUND, 12, "West Supplies"),

            // SKU C-300
            new InventoryMovement("C-300", "WH-1", MovementType.INBOUND, 40, "Central Supplies"),
            new InventoryMovement("C-300", "WH-2", MovementType.OUTBOUND, 10, null),
            new InventoryMovement("C-300", "WH-2", MovementType.INBOUND, 4, "Central Supplies"),

            // SKU D-400
            new InventoryMovement("D-400", "WH-3", MovementType.INBOUND, 10, "South Supplies"),
            new InventoryMovement("D-400", "WH-3", MovementType.OUTBOUND, 2, null));
}

record InventorySummary(
        String sku,
        long totalMovements,
        long inboundUnits,
        long outboundUnits,
        long netChange,
        long distinctSuppliers,
        long warehouseCount) {}

record MovementMetrics(
        long totalUnits, long distinctSuppliers, double averageQuantity, long largestMovement, long movementCount) {}

record InboundSupplierAndMovementMetrics(long distinceSuppliers, long movementCount) {}

record MovementMetricsAndWarehouseCount(Map<MovementType, MovementMetrics> movementMetrics, long warehouseCount) {}

public class InventoryMovementAnalysis {

    public static void main(String[] args) {
        var result = generateInventorySummary();
        System.out.println(result);
    }

    /*
        teeing
            IntSummarizing
                totalUnits
                averageQuantity
                largestMovement

            distinceSuppliers
            movementCount

    */

    static Collector<InventoryMovement, ?, MovementMetrics> movementMetricsCollector() {
        return Collectors.teeing(
                Collectors.summarizingLong(InventoryMovement::quantity),
                Collectors.teeing(
                        Collectors.collectingAndThen(
                                Collectors.mapping(inventory -> inventory.supplier(), Collectors.toSet()), Set::size),
                        Collectors.counting(),
                        (distinceSuppliers, movementCount) -> {
                            return new InboundSupplierAndMovementMetrics(distinceSuppliers, movementCount);
                        }),
                (quantityIntSummarizer, supplierAndMovementMetrics) -> {
                    var totalUnits = quantityIntSummarizer.getSum();
                    var averageQuantity = quantityIntSummarizer.getAverage();
                    var largestMovement = quantityIntSummarizer.getCount() > 0 ? quantityIntSummarizer.getMax() : 0;
                    var distinctSuppliers = supplierAndMovementMetrics.distinceSuppliers();
                    var movementCount = supplierAndMovementMetrics.movementCount();
                    return new MovementMetrics(
                            totalUnits, distinctSuppliers, averageQuantity, largestMovement, movementCount);
                });
    }

    static List<InventorySummary> generateInventorySummary() {
        List<InventoryMovement> movements = InventoryMovement.movements;
        return movements.stream()
                .collect(Collectors.groupingBy(
                        inventoryManagement -> inventoryManagement.sku(),
                        Collectors.teeing(
                                Collectors.teeing(
                                        Collectors.filtering(
                                                inventory -> inventory.type() == MovementType.INBOUND,
                                                movementMetricsCollector()),
                                        Collectors.filtering(
                                                inventory -> inventory.type() == MovementType.OUTBOUND,
                                                movementMetricsCollector()),
                                        (inboundMetrics, outboundMetrics) -> {
                                            return Map.of(
                                                    MovementType.INBOUND,
                                                    inboundMetrics,
                                                    MovementType.OUTBOUND,
                                                    outboundMetrics);
                                        }),
                                Collectors.filtering(
                                        inventory -> Objects.nonNull(inventory.warehouse()),
                                        Collectors.collectingAndThen(
                                                Collectors.mapping(InventoryMovement::warehouse, Collectors.toSet()),
                                                Set::size)),
                                (movementMetrics, warehouseCount) -> {
                                    return new MovementMetricsAndWarehouseCount(movementMetrics, warehouseCount);
                                })))
                .entrySet()
                .stream()
                .map(entry -> {
                    var movementMetricsAndWarehouseCount = entry.getValue();
                    var movementMetrics = movementMetricsAndWarehouseCount.movementMetrics();
                    var warehouseCount = movementMetricsAndWarehouseCount.warehouseCount();
                    var inboundMetrics = movementMetrics.get(MovementType.INBOUND);
                    var outboundMetrics = movementMetrics.get(MovementType.OUTBOUND);
                    var totalMovements = inboundMetrics.movementCount() + outboundMetrics.movementCount();
                    var netChange = inboundMetrics.totalUnits() - outboundMetrics.totalUnits();
                    return new InventorySummary(
                            entry.getKey(),
                            totalMovements,
                            inboundMetrics.totalUnits(),
                            outboundMetrics.totalUnits(),
                            netChange,
                            inboundMetrics.distinctSuppliers(),
                            warehouseCount);
                })
                .sorted(Comparator.<InventorySummary>comparingLong(InventorySummary::netChange)
                        .thenComparing(InventorySummary::sku))
                .toList();
    }
}
