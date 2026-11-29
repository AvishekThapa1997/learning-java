# Java Stream API --- Learning & Revision Tracker

> **Purpose:** Build strong practical and interview-level command of the
> Java Stream API through deliberate practice.
>
> **Learning approach:** Learn one concept at a time. Use
> problem-solving to discover when an API is useful rather than
> memorizing method lists.

------------------------------------------------------------------------

## 1. How we will learn

ChatGPT is the primary teacher and reviewer. The learning process
follows these rules:

1.  Receive an interview-style problem appropriate for an experienced
    Java developer.
2.  The problem statement will not name or hint at APIs already covered.
3.  Attempt the problem using the APIs already learned.
4.  Review correctness, readability, edge cases, API selection, and
    performance.
5.  If a better solution requires an API not yet covered, learn that API
    through the problem after making an attempt.
6.  Do not move to the next concept until the current concept and
    questions are clear.
7.  Keep track of new APIs, mistakes, and exercises that need another
    attempt.

**Important:** The goal is not to memorize every Stream method. The goal
is to recognize a problem, choose a suitable operation, and explain why
that choice is correct.

------------------------------------------------------------------------

## 2. Dataset used for practice

We use a `List<User>` dataset with fields such as:

-   `id`
-   `name`
-   `age`
-   `active`
-   `skills` (`List<String>`)

The dataset intentionally includes:

-   Users younger than 18
-   Consecutive and non-consecutive minor records
-   Active and inactive users
-   Duplicate user IDs with updated records
-   Multiple users with the same age
-   Users with multiple skills

This lets us practise filtering, sorting, grouping, partitioning,
duplicate handling, nested collections, flattening, and aggregation.

------------------------------------------------------------------------

## 3. Covered concepts

These concepts have been introduced and practised. Keep revisiting them
through interview-style exercises.

### Stream operations and sorting

-   [x] `filter()`
-   [x] `map()`
-   [x] `sorted()`
-   [x] `limit()`
-   [x] `distinct()`
-   [x] `Comparator.comparing()` / `comparingInt()`
-   [x] `thenComparing()`
-   [x] `reversed()`
-   [x] Ordering of `sorted()` and `limit()` and why it affects
    correctness

### Collecting and grouping

-   [x] `collect()`
-   [x] `Collectors.groupingBy()`
-   [x] `Collectors.partitioningBy()`
-   [x] Nested grouping / partitioning
-   [x] Downstream collectors and their purpose
-   [x] Classifier function (`Function<T, K>`)
-   [x] `Collectors.counting()`
-   [x] `Collectors.mapping()`
-   [x] `Collectors.filtering()`
-   [x] `Collectors.summingInt()`
-   [x] `Collectors.averagingInt()` / `averagingDouble()`
-   [x] `Collectors.maxBy()` / `minBy()`
-   [x] `Collectors.toMap()` with key and value mappers
-   [x] `toMap()` duplicate-key merge function
-   [x] `Function.identity()`
-   [x] `Collectors.joining()`
-   [x] `Collectors.summarizingInt()`

### Supporting concepts discussed

-   [x] `Optional` and why max/min operations may return it
-   [x] `IntSummaryStatistics`
-   [x] `IntSummaryStatistics.accept()`
-   [x] `IntSummaryStatistics.combine()`
-   [x] Summary getters: count, sum, min, max, average
-   [x] `Function.compose()` and `Function.andThen()` (reviewed
    separately)
-   [x] `Consumer.accept()` / `andThen()` distinction

------------------------------------------------------------------------

## 4. Remaining Collectors topics

We will learn these when a revision problem calls for them, or in a
focused lesson.

-   [ ] `Collectors.reducing()`
-   [ ] `Collectors.collectingAndThen()`
-   [ ] `Collectors.toCollection()`
-   [ ] `Collectors.toUnmodifiableList()`
-   [ ] `Collectors.toUnmodifiableSet()`
-   [ ] `Collectors.toUnmodifiableMap()`
-   [ ] `Collectors.teeing()`
-   [ ] `Collectors.groupingByConcurrent()`
-   [ ] `Collectors.summarizingLong()`
-   [ ] `Collectors.summarizingDouble()`
-   [ ] `Collectors.summingLong()`
-   [ ] `Collectors.summingDouble()`
-   [ ] `Collectors.averagingLong()`
-   [ ] Three-argument `groupingBy()` with a map factory
-   [ ] Collector characteristics and their implications

------------------------------------------------------------------------

## 5. Primitive streams and numeric mapping

Not yet covered in our focused learning sequence.

-   [ ] `IntStream`
-   [ ] `LongStream`
-   [ ] `DoubleStream`
-   [ ] `mapToInt()`
-   [ ] `mapToLong()`
-   [ ] `mapToDouble()`
-   [ ] `mapToObj()`
-   [ ] `boxed()`
-   [ ] `asLongStream()`
-   [ ] `asDoubleStream()`
-   [ ] Primitive stream `sum()`
-   [ ] Primitive stream `average()`
-   [ ] Primitive stream `min()` / `max()`
-   [ ] Primitive stream `summaryStatistics()`
-   [ ] `Stream<Integer>` vs. `IntStream`
-   [ ] Boxing/unboxing costs and when primitive streams are useful

------------------------------------------------------------------------

## 6. Flattening and flat-map variants

-   [ ] `flatMap()`
-   [ ] `flatMapToInt()`
-   [ ] `flatMapToLong()`
-   [ ] `flatMapToDouble()`
-   [ ] Flattening nested collections
-   [ ] Flattening user skills or other nested object data
-   [ ] Flattening object data into primitive streams
-   [ ] Choosing between `map()` and `flatMap()`

------------------------------------------------------------------------

## 7. Finding, matching, and short-circuiting

-   [ ] `findFirst()`
-   [ ] `findAny()`
-   [ ] `anyMatch()`
-   [ ] `allMatch()`
-   [ ] `noneMatch()`
-   [ ] Short-circuiting behavior
-   [ ] Encounter order and how it affects results

------------------------------------------------------------------------

## 8. Stream creation and lifecycle

-   [ ] `Stream.of()`
-   [ ] `Arrays.stream()`
-   [ ] `Stream.empty()`
-   [ ] `Stream.generate()`
-   [ ] `Stream.iterate()`
-   [ ] `Stream.concat()`
-   [ ] Stream builders
-   [ ] Lazy evaluation
-   [ ] Intermediate vs. terminal operations
-   [ ] Stream reuse and why streams cannot be reused after a terminal
    operation
-   [ ] Closing streams and `AutoCloseable` where relevant

------------------------------------------------------------------------

## 9. Parallel streams and performance

-   [ ] Sequential vs. parallel streams
-   [ ] `parallel()`
-   [ ] `sequential()`
-   [ ] `forEachOrdered()`
-   [ ] Parallel reduction
-   [ ] Parallel collector behavior
-   [ ] ForkJoin common pool fundamentals
-   [ ] Ordering implications
-   [ ] Side effects and shared mutable state
-   [ ] Thread-safety considerations
-   [ ] When parallel streams help and when they hurt
-   [ ] Benchmarking rather than guessing about performance

------------------------------------------------------------------------

## 10. Interview-practice expectations

Exercises should be appropriate for an experienced Java developer, not
introductory syntax drills.

Good exercise areas include:

-   Multiple filters and sorting criteria
-   Top-N and bottom-N records
-   Duplicate IDs and conflict resolution
-   Grouping and multi-level aggregation
-   Nested collections and skill analysis
-   Transforming objects into maps
-   Finding the most/least common values
-   Combining grouping, mapping, filtering, and aggregation
-   Handling empty groups and missing values
-   Correctness under ties and duplicate records
-   Time/space complexity and performance trade-offs

### Exercise review checklist

For every submitted solution, review:

-   [ ] Does it return the correct result?
-   [ ] Does it handle duplicates and ties correctly?
-   [ ] Does it handle empty input or missing values?
-   [ ] Is the chosen Stream API appropriate?
-   [ ] Is the pipeline readable?
-   [ ] Is the operation order correct?
-   [ ] Are unnecessary intermediate operations avoided?
-   [ ] What are the time and space complexity implications?
-   [ ] Is there a simpler or more maintainable alternative?

------------------------------------------------------------------------

## 11. Daily exercise log

Record each problem and the lesson learned. Do not mark an exercise
complete merely because a solution was shown; it should be attempted and
reviewed.

  --------------------------------------------------------------------------
  Date           Problem /      Status         APIs learned   Notes
                 requirement                   or revised     
  -------------- -------------- -------------- -------------- --------------
                                Not started                   

                                Not started                   

                                Not started                   

                                Not started                   

                                Not started                   

                                Not started                   

                                Not started                   

                                Not started                   
  --------------------------------------------------------------------------

Suggested status values: `Not started`, `Attempted`, `Correct`,
`Needs revision`, `New API learned`.

------------------------------------------------------------------------

## 12. Revision log

Use this section to capture recurring mistakes and important lessons.

  Date   Concept   Mistake / question   Correct understanding
  ------ --------- -------------------- -----------------------
                                        
                                        
                                        

------------------------------------------------------------------------

## 13. Completion criteria

The Stream API learning track is in good shape when you can:

-   Choose appropriate intermediate and terminal operations without
    relying on hints.
-   Explain the difference between object streams and primitive streams.
-   Work confidently with nested collections and flattening.
-   Build grouping and partitioning pipelines with downstream
    collectors.
-   Handle duplicate keys, ties, empty results, and optional values.
-   Reason about laziness, short-circuiting, encounter order, and
    parallel execution.
-   Explain performance trade-offs without making assumptions based only
    on method order.
-   Solve realistic interview problems and clearly justify your
    implementation.

> **Guiding principle:** Learn an API when it solves a problem you
> understand. Practise until API selection becomes a consequence of
> reasoning, not memorization.
