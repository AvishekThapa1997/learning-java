package com.learning.streams.revision;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;
import java.util.stream.Stream;

enum TicketStatus {
    OPEN,
    IN_PROGRESS,
    RESOLVED
}

record SupportTicket(String ticketId, String engineer, TicketStatus status, List<String> issueCategories) {
    static List<SupportTicket> tickets = List.of(
            new SupportTicket("T-101", "Maya", TicketStatus.RESOLVED, List.of("Billing", "Refund", "Payment")),
            new SupportTicket("T-102", "Maya", TicketStatus.OPEN, List.of("Authentication", "Billing")),
            new SupportTicket("T-103", "Maya", TicketStatus.RESOLVED, List.of("Authentication", "Billing")),
            new SupportTicket("T-104", "Rahul", TicketStatus.RESOLVED, List.of("Delivery", "Tracking")),
            new SupportTicket("T-105", "Rahul", TicketStatus.RESOLVED, List.of("Tracking", "Cancellation")),
            new SupportTicket("T-106", "Priya", TicketStatus.IN_PROGRESS, List.of("Security", "Authentication")),
            new SupportTicket("T-107", "Priya", TicketStatus.RESOLVED, List.of("Security", "Account Recovery")),
            new SupportTicket("T-108", "Arjun", TicketStatus.RESOLVED, List.of()),
            new SupportTicket("T-109", "Arjun", TicketStatus.OPEN, List.of("Billing")));
}

record EngineerSupportTicket(String engineer, String issueCategory) {}

public class SupportTeamAnalytics {
    public static void main(String[] args) {
        System.out.println(generateSupportTeamAnalytics());
    }

    static Map<String, Set<String>> generateSupportTeamAnalytics() {
        List<SupportTicket> supportTickets = SupportTicket.tickets;

        Stream<SupportTicket> filteredTickets =
                supportTickets.stream().filter(supportTicket -> supportTicket.status() == TicketStatus.RESOLVED);
        // return  filteredTickets.collect(Collectors.groupingBy(supportTicket -> supportTicket.engineer(),() -> new
        // LinkedHashMap<>(),Collectors.flatMapping(supportTicket -> supportTicket.issueCategories().stream(),
        // Collectors.toCollection(TreeSet::new ))));

        return filteredTickets
                .flatMap(supportTicket -> supportTicket.issueCategories().isEmpty()
                        ? Stream.of(new EngineerSupportTicket(supportTicket.engineer(), null))
                        : supportTicket.issueCategories().stream()
                                .map(issueCategory ->
                                        new EngineerSupportTicket(supportTicket.engineer(), issueCategory)))
                .collect(Collectors.groupingBy(
                        et -> et.engineer(),
                        Collectors.filtering(
                                et -> Objects.nonNull(et.issueCategory()),
                                Collectors.mapping(
                                        EngineerSupportTicket::issueCategory, Collectors.toCollection(TreeSet::new)))));
    }
}
