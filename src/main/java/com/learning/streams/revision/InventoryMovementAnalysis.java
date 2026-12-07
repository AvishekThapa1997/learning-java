package com.learning.streams.revision;

import java.util.Comparator;
import java.util.List;
import java.util.Set;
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

record InventorySummaryWithoutSku(
        long totalMovements,
        long inboundUnits,
        long outboundUnits,
        long netChange,
        long distinctSuppliers,
        long warehouseCount) {}

record InboundUnitSummary(long totalUnits, long totalSuppliers) {}

record InboundAndOutboundSummary(long outboundUnits, InboundUnitSummary inboundUnitSummary) {}

record InboundAndOutboundSummaryWithNetChange(
        long warehouses, InboundAndOutboundSummary inboundAndOutboundSummary, long netChange) {}

public class InventoryMovementAnalysis {

    public static void main(String[] args) {
        var result = generateInventorySummary();
        System.out.println(result);
    }

    static List<InventorySummary> generateInventorySummary() {
        List<InventoryMovement> movements = InventoryMovement.movements;
        return movements.stream()
                .collect(Collectors.groupingBy(
                        inventoryManagement -> inventoryManagement.sku(),
                        Collectors.teeing(
                                Collectors.counting(),
                                Collectors.teeing(
                                        Collectors.teeing(
                                                Collectors.filtering(
                                                        inventoryManagement ->
                                                                inventoryManagement.type() == MovementType.INBOUND,
                                                        Collectors.teeing(
                                                                Collectors.summingLong(inventoryManagement ->
                                                                        inventoryManagement.quantity()),
                                                                Collectors.collectingAndThen(
                                                                        Collectors.mapping(
                                                                                inventory -> inventory.supplier(),
                                                                                Collectors.toSet()),
                                                                        Set::size),
                                                                (inboundUnits, totalSuppliers) ->
                                                                        new InboundUnitSummary(
                                                                                inboundUnits, totalSuppliers))),
                                                Collectors.filtering(
                                                        inventoryManagement ->
                                                                inventoryManagement.type() == MovementType.OUTBOUND,
                                                        Collectors.summingLong(inventory -> inventory.quantity())),
                                                (innboundUnitSummary, outboundUnits) -> new InboundAndOutboundSummary(
                                                        outboundUnits, innboundUnitSummary)),
                                        Collectors.collectingAndThen(
                                                Collectors.mapping(
                                                        inventoryManagement -> inventoryManagement.warehouse(),
                                                        Collectors.toSet()),
                                                Set::size),
                                        (inboundAndOutboundSummary, distinctWarehouses) -> {
                                            var netChange = inboundAndOutboundSummary
                                                            .inboundUnitSummary()
                                                            .totalUnits()
                                                    - inboundAndOutboundSummary.outboundUnits();
                                            return new InboundAndOutboundSummaryWithNetChange(
                                                    distinctWarehouses, inboundAndOutboundSummary, netChange);
                                        }),
                                (totalMovements, inboundAndOutboundSummaryWithNetChange) -> {
                                    var inboundAndOutboundSummary =
                                            inboundAndOutboundSummaryWithNetChange.inboundAndOutboundSummary();
                                    var inboundUnitSummary = inboundAndOutboundSummary.inboundUnitSummary();
                                    return new InventorySummaryWithoutSku(
                                            totalMovements,
                                            inboundUnitSummary.totalUnits(),
                                            inboundAndOutboundSummary.outboundUnits(),
                                            inboundAndOutboundSummaryWithNetChange.netChange(),
                                            inboundUnitSummary.totalSuppliers(),
                                            inboundAndOutboundSummaryWithNetChange.warehouses());
                                })))
                .entrySet()
                .stream()
                .map(entry -> {
                    var summary = entry.getValue();
                    return new InventorySummary(
                            entry.getKey(),
                            summary.totalMovements(),
                            summary.inboundUnits(),
                            summary.outboundUnits(),
                            summary.netChange(),
                            summary.distinctSuppliers(),
                            summary.warehouseCount());
                })
                .sorted(Comparator.<InventorySummary>comparingLong(InventorySummary::netChange)
                        .thenComparing(InventorySummary::sku))
                .toList();
    }
}
