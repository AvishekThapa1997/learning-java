package com.learning.streams.revision;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Collectors;
import java.util.stream.Stream;

enum DocumentStatus {
    PUBLISHED,
    DRAFT,
    ARCHIVED
}

record Document(long id, String category, DocumentStatus status, String content) {
    static List<Document> documents() {
        return List.of(
                new Document(
                        1,
                        "Engineering",
                        DocumentStatus.PUBLISHED,
                        "Java streams make data processing clear. Streams process data efficiently."),
                new Document(
                        2,
                        "Engineering",
                        DocumentStatus.PUBLISHED,
                        "Java developers use streams for data processing. Java makes pipelines readable."),
                new Document(
                        3,
                        "Engineering",
                        DocumentStatus.DRAFT,
                        "Java streams support parallel processing and concurrent tasks."),
                new Document(
                        4,
                        "Product",
                        DocumentStatus.PUBLISHED,
                        "Product teams analyze customer feedback to improve product quality. Feedback guides product decisions."),
                new Document(
                        5,
                        "Product",
                        DocumentStatus.PUBLISHED,
                        "Customer feedback reveals product issues. Teams review feedback before product launch."),
                new Document(
                        6,
                        "Product",
                        DocumentStatus.ARCHIVED,
                        "Product feedback improves customer experience and product quality."),
                new Document(
                        7,
                        "Operations",
                        DocumentStatus.PUBLISHED,
                        "Automation reduces manual work. Reliable automation improves delivery speed."),
                new Document(
                        8,
                        "Operations",
                        DocumentStatus.PUBLISHED,
                        "Reliable systems support automation and faster delivery."));
    }
}

record WordOccurrence(String category, String word, long documentId) {}

record WordFrequency(String word, long occurrenceCount, long documentCount) {}

record WordMetrics(long occurrenceCount, int documentCount) {}

public class DocumentWordFrequency {
    private static final Set<String> STOP_WORDS = Set.of("the", "and", "for", "with", "from", "this");

    public static void main(String[] args) {
        getWordFrequency();
    }

    private static Stream<String> extractWords(String content) {

        return Arrays.stream(content.toLowerCase(Locale.ROOT).split("[^\\p{L}\\p{N}]+"))
                .filter(word -> word.length() >= 4 && !STOP_WORDS.contains(word));
    }

    static Map<String, List<WordFrequency>> getWordFrequency() {
        List<Document> documents = Document.documents();
        var result = documents.stream()
                .filter(document -> document.status() == DocumentStatus.PUBLISHED)
                .flatMap(document -> extractWords(document.content())
                        .map(word -> new WordOccurrence(document.category(), word, document.id())))
                .collect(Collectors.groupingBy(
                        wordOccurence -> wordOccurence.category(),
                        () -> new TreeMap<String, List<WordFrequency>>(),
                        Collectors.collectingAndThen(
                                Collectors.groupingBy(
                                        wordOccurence -> wordOccurence.word().toLowerCase(),
                                        Collectors.teeing(
                                                Collectors.counting(),
                                                Collectors.collectingAndThen(
                                                        Collectors.mapping(
                                                                wordOccurence -> wordOccurence.documentId(),
                                                                Collectors.toSet()),
                                                        Set::size),
                                                (occurrenceCount, documentCount) -> {
                                                    return new WordMetrics(occurrenceCount, documentCount);
                                                })),
                                wordFrequency -> {
                                    return wordFrequency.entrySet().stream()
                                            .map(entry -> new WordFrequency(
                                                    entry.getKey(),
                                                    entry.getValue().occurrenceCount(),
                                                    entry.getValue().documentCount()))
                                            .sorted(Comparator.<WordFrequency>comparingLong(
                                                            WordFrequency::occurrenceCount)
                                                    .reversed()
                                                    .thenComparing(WordFrequency::word))
                                            .limit(3)
                                            .toList();
                                })));

        return result;
    }
}
