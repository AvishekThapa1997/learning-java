# Modern Java Stream API Notes

A cumulative reference for Stream API concepts learned during the Java
learning journey. Add each newly completed API as a new section in this
file.

------------------------------------------------------------------------

# 1. `Collectors.teeing()`

## Overview

`Collectors.teeing()` is a downstream collector that combines the
results of **two other collectors** and passes both results to a merger
function.

It is useful when one stream collection needs to calculate two
independent results and combine them into one final result.

## Signature

``` java
public static <T, R1, R2, R>
Collector<T, ?, R> teeing(
    Collector<? super T, ?, R1> downstream1,
    Collector<? super T, ?, R2> downstream2,
    BiFunction<? super R1, ? super R2, R> merger
)
```

## Basic example

Calculate the number of employees and their average salary:

``` java
record SalarySummary(long employeeCount, double averageSalary) {}

SalarySummary summary = employees.stream()
    .collect(Collectors.teeing(
        Collectors.counting(),
        Collectors.averagingDouble(Employee::salary),
        SalarySummary::new
    ));
```

-   The first downstream collector produces the employee count.
-   The second downstream collector produces the average salary.
-   The merger receives those results in that order and creates the
    `SalarySummary`.

## Using `teeing()` with `groupingBy()`

Calculate employee count and total salary for each department:

``` java
Map<String, DepartmentSummary> result = employees.stream()
    .collect(Collectors.groupingBy(
        Employee::department,
        Collectors.teeing(
            Collectors.counting(),
            Collectors.summingDouble(Employee::salary),
            DepartmentSummary::new
        )
    ));
```

`groupingBy()` creates each department group. Its downstream `teeing()`
calculates both metrics for that group's employees.

## Important behavior

-   `teeing()` accepts exactly **two** downstream collectors.
-   Both downstream collectors receive the elements being collected.
-   The merger runs after both downstream collectors have produced their
    results.
-   The merger's first argument corresponds to the first collector; its
    second argument corresponds to the second collector.
-   `teeing()` can be nested to combine more than two calculations, but
    deeply nested collectors can become difficult to read.

## When to use it

Use `teeing()` when you need two independent aggregate results from the
same group and want to combine them into one result object.

Avoid deeply nested `teeing()` when named intermediate records or a
helper collector would make the logic clearer.

## Key takeaway

**`teeing()` = collect through two downstream collectors, then merge
their results.**

It does not mean that the stream pipeline is necessarily traversed
twice.

**Introduced:** Java 12.

------------------------------------------------------------------------

# 2. `Collectors.collectingAndThen()`

## Overview

`Collectors.collectingAndThen()` decorates another collector with a
finishing function.

It first lets the downstream collector complete its collection. It then
applies a function to that completed result and returns the transformed
value.

## Signature

``` java
public static <T, A, R, RR> Collector<T, A, RR> collectingAndThen(
    Collector<T, A, R> downstream,
    Function<R, RR> finisher
)
```

## Basic example

Collect employee names into a list, then expose the result as an
unmodifiable list:

``` java
List<String> names = employees.stream()
    .map(Employee::name)
    .collect(Collectors.collectingAndThen(
        Collectors.toList(),
        List::copyOf
    ));
```

The `toList()` collector first creates the collected list. After
collection is complete, `List.copyOf()` creates an unmodifiable copy.

## Example with `groupingBy()`

Count distinct customer IDs in each city:

``` java
Map<String, Integer> customerCounts = customers.stream()
    .collect(Collectors.groupingBy(
        Customer::city,
        Collectors.collectingAndThen(
            Collectors.mapping(
                Customer::id,
                Collectors.toSet()
            ),
            Set::size
        )
    ));
```

For each city:

1.  `mapping()` extracts customer IDs.
2.  `toSet()` collects distinct IDs.
3.  `collectingAndThen()` applies `Set::size` to the completed set.
4.  The final map stores the distinct customer count for that city.

## Important behavior

-   The downstream collector performs the actual collection.
-   The finisher runs once for each completed downstream result.
-   When used downstream of `groupingBy()`, the finisher runs separately
    for each group.
-   The finisher can change the result type. For example, a
    `Set<String>` can become an `Integer`.
-   It is not an intermediate Stream operation; it is a Collector
    decorator.

## When to use it

Use `collectingAndThen()` when you need to transform a completed
collection result, for example:

-   Convert a collected list or set into an unmodifiable result.
-   Convert a set into its size.
-   Sort or limit a completed group result.
-   Convert an intermediate aggregate into a domain-specific result.

## Key takeaway

**`collectingAndThen()` = collect first, apply a finishing
transformation afterward.**

**Introduced:** Java 8.

------------------------------------------------------------------------

# 3. `mapMulti()`

## Overview

`mapMulti()` is an intermediate Stream operation for one-to-many
transformations.

For each input element, its mapper receives a `Consumer` through which
it can emit zero, one, or multiple output elements.

Unlike `flatMap()`, the mapper does not need to return another Stream.

## Signature

``` java
<R> Stream<R> mapMulti(
    BiConsumer<? super T, ? super Consumer<R>> mapper
)
```

## Basic example

Given employees with lists of skills, extract skills beginning with
`"Java"`:

``` java
record Employee(String name, List<String> skills) {}

Stream<String> javaSkills = employees.stream()
    .<String>mapMulti((employee, downstream) -> {
        for (String skill : employee.skills()) {
            if (skill.startsWith("Java")) {
                downstream.accept(skill);
            }
        }
    });
```

The `downstream.accept(skill)` call emits that skill into the resulting
stream.

-   Call `accept()` zero times: emit no elements.
-   Call it once: emit one element.
-   Call it multiple times: emit multiple elements.

The explicit `<String>` type witness tells Java the output stream
element type.

## Comparison with `flatMap()`

The same transformation can be expressed using `flatMap()`:

``` java
Stream<String> javaSkills = employees.stream()
    .flatMap(employee -> employee.skills().stream()
        .filter(skill -> skill.startsWith("Java")));
```

Both approaches produce the same kind of result and preserve encounter
order for an ordered stream.

The difference is the programming model:

  -----------------------------------------------------------------------
  `flatMap()`                         `mapMulti()`
  ----------------------------------- -----------------------------------
  Mapper returns a Stream             Mapper receives an output Consumer

  Java flattens the returned streams  You explicitly emit output elements

  Natural when each input maps to     Natural when imperative conditional
  another stream                      emission is clearer
  -----------------------------------------------------------------------

`mapMulti()` is not a replacement for `flatMap()`. Most transformations
possible with `mapMulti()` can also be expressed using `flatMap()` and
other Stream operations.

## When to use it

Consider `mapMulti()` when:

-   Each input may produce zero or a small number of outputs.
-   Emission depends on conditional or imperative logic.
-   A loop makes the transformation easier to express than constructing
    a nested Stream.

Prefer `flatMap()` when the transformation naturally produces another
Stream and the resulting code is simpler.

## Performance considerations

Do not assume `mapMulti()` is automatically faster.

The API's default implementation may buffer elements emitted during each
mapper invocation before creating a stream from them. Implementations
may optimize this, but performance depends on the workload and JDK
implementation.

For a large or unbounded number of outputs per input, buffering can be a
concern. Benchmark representative workloads before making a
performance-based choice.

## Important behavior

-   `mapMulti()` is lazy as part of the Stream pipeline; its mapper runs
    when a terminal operation drives the pipeline.
-   The supplied `Consumer` should be used during the mapper invocation.
    Do not store it or use it asynchronously after the mapper returns.
-   `mapMultiToInt()`, `mapMultiToLong()`, and `mapMultiToDouble()` are
    also available for primitive output streams.

## Key takeaway

**`mapMulti()` = one input can imperatively emit zero, one, or multiple
output elements.**

Think of it as an alternative one-to-many transformation style, not as
an inherently more powerful or faster `flatMap()`.

**Introduced:** Java 16.

------------------------------------------------------------------------

# Adding future notes

When a new API is completed, add a new numbered section using this
structure:

1.  Overview
2.  Signature
3.  Basic example
4.  Important behavior
5.  When to use it
6.  Key takeaway
7.  Java version introduced
