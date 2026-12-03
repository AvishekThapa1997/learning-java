# Java Primitive Streams

## 1. What are Primitive Streams?

Java provides specialized Stream API implementations for processing primitive numeric values.

There are three primitive stream types:

| Primitive Stream | Primitive Type | Wrapper Type |
| ---------------- | -------------- | ------------ |
| `IntStream`      | `int`          | `Integer`    |
| `LongStream`     | `long`         | `Long`       |
| `DoubleStream`   | `double`       | `Double`     |

Unlike `Stream<T>`, primitive streams work directly with primitive values rather than wrapper objects.

### Why do we need Primitive Streams?

Java already provides `Stream<Integer>`, `Stream<Long>` and `Stream<Double>`.

However, primitive streams provide two important benefits:

1. Avoid unnecessary boxing and unboxing.
2. Provide specialized numeric operations such as `sum()`, `average()`, `min()`, `max()` and `summaryStatistics()`.

---

## 2. Boxing and Unboxing

### Boxing

Converting a primitive value into its corresponding wrapper object.

```java
int number = 10;

Integer boxedNumber = number;
```

Conceptually:

```java
Integer boxedNumber = Integer.valueOf(number);
```

### Unboxing

Converting a wrapper object into its corresponding primitive value.

```java
Integer boxedNumber = 10;

int number = boxedNumber;
```

Conceptually:

```java
int number = boxedNumber.intValue();
```

Java automatically performs boxing and unboxing when required.

### Why can boxing and unboxing matter?

Consider processing millions of numeric values.

With object streams:

- Elements are represented as wrapper-object references.
- Boxing may create wrapper objects.
- Arithmetic may require unboxing.
- Additional allocations can increase memory and garbage collection pressure.

With primitive streams:

- Values are processed as primitives.
- Wrapper objects are not required for downstream stream elements.
- Numeric operations work directly with primitive values.

**Important:** Boxing and unboxing are not necessarily expensive in every situation. Modern JVM optimizations can eliminate some allocations. Performance depends on the workload and should be benchmarked.

---

## 3. Object Streams vs Primitive Streams

Consider calculating total employee salary.

### Using Stream<Double>

```java
double totalSalary = employees.stream()
    .map(Employee::getSalary)
    .reduce(0.0, Double::sum);
```

Here:

1. `employees.stream()` produces `Stream<Employee>`.
2. `map()` expects an object-returning function.
3. The primitive salary returned by `getSalary()` is boxed into `Double`.
4. `reduce()` performs the numeric aggregation.

### Using DoubleStream

```java
double totalSalary = employees.stream()
    .mapToDouble(Employee::getSalary)
    .sum();
```

Here:

1. `employees.stream()` produces `Stream<Employee>`.
2. `mapToDouble()` extracts primitive salary values.
3. It produces a `DoubleStream`.
4. `sum()` operates directly on primitive values.

### Key takeaway

Use object streams for processing domain objects.

Use primitive streams when your pipeline transitions into numeric processing.

Primitive streams are useful for reducing unnecessary wrapper-object handling and providing specialized numeric operations.

---

## 4. Mapping Operations

One of the most important differences between object streams and primitive streams is how their mapping operations behave.

### Stream<T>.map()

An object stream can transform one object type into another.

```java
Stream<Integer> numbers = Stream.of(10, 20, 30);

Stream<String> result = numbers
    .map(number -> "Number-" + number);
```

Conceptual signature:

```java
<R> Stream<R> map(
    Function<? super T, ? extends R> mapper
);
```

The resulting type depends on the mapper's return type.

### IntStream mapping operations

| Method          | Input | Output         |
| --------------- | ----- | -------------- |
| `map()`         | `int` | `IntStream`    |
| `mapToObj()`    | `int` | `Stream<R>`    |
| `mapToLong()`   | `int` | `LongStream`   |
| `mapToDouble()` | `int` | `DoubleStream` |

Examples:

**int → int**

```java
IntStream.of(10, 20, 30)
    .map(number -> number * 2);
```

Result: `IntStream`

**int → String**

```java
IntStream.of(10, 20, 30)
    .mapToObj(number -> "ID-" + number);
```

Result: `Stream<String>`

**int → long**

```java
IntStream.of(10, 20, 30)
    .mapToLong(number -> (long) number * 1000);
```

Result: `LongStream`

**int → double**

```java
IntStream.of(10, 20, 30)
    .mapToDouble(number -> number / 2.0);
```

Result: `DoubleStream`

### Mapping operations on all primitive streams

| Source         | Same primitive | Object stream | Other primitive streams        |
| -------------- | -------------- | ------------- | ------------------------------ |
| `IntStream`    | `map()`        | `mapToObj()`  | `mapToLong()`, `mapToDouble()` |
| `LongStream`   | `map()`        | `mapToObj()`  | `mapToInt()`, `mapToDouble()`  |
| `DoubleStream` | `map()`        | `mapToObj()`  | `mapToInt()`, `mapToLong()`    |

**Remember:**

- `map()` preserves the primitive stream type.
- `mapToObj()` produces an object stream.
- `mapToInt()`, `mapToLong()` and `mapToDouble()` produce the specified primitive stream.

---

## 5. boxed()

`boxed()` converts a primitive stream into an object stream containing the corresponding wrapper type.

Example:

```java
IntStream numbers = IntStream.rangeClosed(1, 5);

List<Integer> result = numbers
    .boxed()
    .toList();
```

Result:

```text
[1, 2, 3, 4, 5]
```

Conversion:

```text
IntStream → Stream<Integer> → List<Integer>
```

Other examples:

```java
LongStream.of(10L, 20L, 30L)
    .boxed(); // Stream<Long>

DoubleStream.of(10.5, 20.5, 30.5)
    .boxed(); // Stream<Double>
```

### When is boxed() useful?

- Collecting primitive values into `List<Integer>`, `List<Long>` or `List<Double>`.
- Using object-stream collectors.
- Working with APIs that expect wrapper objects.

Avoid unnecessary boxing when performing only numeric calculations.

---

## 6. mapToObj()

`mapToObj()` converts a primitive stream into an object stream.

Unlike `boxed()`, it allows conversion into any object type.

Example:

```java
List<String> employeeCodes = IntStream.of(101, 102, 103)
    .mapToObj(id -> "EMP-" + id)
    .toList();
```

Result:

```text
[EMP-101, EMP-102, EMP-103]
```

Comparison:

| API          | Purpose                                                            |
| ------------ | ------------------------------------------------------------------ |
| `boxed()`    | Converts primitive values into their corresponding wrapper objects |
| `mapToObj()` | Transforms primitive values into arbitrary object types            |

Examples:

```java
// Stream<Integer>
IntStream.of(1, 2, 3)
    .boxed();

// Stream<String>
IntStream.of(1, 2, 3)
    .mapToObj(n -> "ID-" + n);

// Stream<Double>
IntStream.of(1, 2, 3)
    .mapToObj(n -> (double) n);
```

**Important:** `mapToObj()` always produces an object stream (`Stream<R>`). Its generic type depends on the mapper's return type.

---

## 7. Primitive Stream Widening Conversions

Primitive streams provide methods to convert between compatible primitive numeric types.

### asLongStream()

Converts an `IntStream` into a `LongStream`.

```java
LongStream numbers = IntStream.of(10, 20, 30)
    .asLongStream();
```

### asDoubleStream()

Converts an `IntStream` or `LongStream` into a `DoubleStream`.

```java
DoubleStream numbers = IntStream.of(10, 20, 30)
    .asDoubleStream();
```

```java
DoubleStream numbers = LongStream.of(10L, 20L, 30L)
    .asDoubleStream();
```

These are widening primitive conversions. They do not perform arbitrary transformations.

### asLongStream() vs mapToLong()

`asLongStream()` converts each existing `int` value into a `long`.

```java
IntStream.of(10, 20, 30)
    .asLongStream();
```

`mapToLong()` allows us to transform each value into a new `long`.

```java
IntStream.of(10, 20, 30)
    .mapToLong(number -> (long) number * number);
```

---

## 8. Numeric Operations

Primitive streams provide specialized numeric operations.

| Operation             | Purpose                                 |
| --------------------- | --------------------------------------- |
| `sum()`               | Calculates the sum                      |
| `min()`               | Finds the minimum                       |
| `max()`               | Finds the maximum                       |
| `average()`           | Calculates the average                  |
| `summaryStatistics()` | Calculates multiple statistics together |

Example:

```java
IntSummaryStatistics statistics = IntStream.of(10, 20, 30, 40)
    .summaryStatistics();

System.out.println(statistics.getCount());
System.out.println(statistics.getSum());
System.out.println(statistics.getAverage());
System.out.println(statistics.getMin());
System.out.println(statistics.getMax());
```

Available summary classes:

- `IntSummaryStatistics`
- `LongSummaryStatistics`
- `DoubleSummaryStatistics`

These classes are useful when multiple numeric statistics are required in one traversal.

---

## 9. Choosing Between Stream<T> and Primitive Streams

| Requirement                        | Recommended API          |
| ---------------------------------- | ------------------------ |
| Transform employee objects         | `Stream<Employee>`       |
| Extract employee salaries          | `mapToDouble()`          |
| Calculate total salary             | `DoubleStream.sum()`     |
| Calculate average salary           | `DoubleStream.average()` |
| Collect integer values into a List | `boxed()`                |
| Convert IDs into formatted Strings | `mapToObj()`             |
| Perform integer calculations       | `IntStream`              |
| Perform long calculations          | `LongStream`             |
| Perform decimal calculations       | `DoubleStream`           |

### Engineering guideline

Don't convert every stream into a primitive stream unnecessarily.

Use primitive streams when your pipeline becomes numeric.

Use object streams when you're processing domain objects or transforming between object types.

---

## 10. Interview Revision

**Q1. Why did Java introduce primitive streams?**

To avoid unnecessary boxing and unboxing, reduce potential object allocation overhead, and provide specialized numeric operations.

**Q2. What is the difference between Stream<Integer> and IntStream?**

`Stream<Integer>` processes wrapper objects, while `IntStream` processes primitive `int` values.

**Q3. What is the difference between map() and mapToObj()?**

`IntStream.map()` returns `IntStream`, whereas `IntStream.mapToObj()` returns `Stream<R>`.

**Q4. What is the difference between boxed() and mapToObj()?**

`boxed()` converts primitive values into their corresponding wrapper objects. `mapToObj()` can transform them into any object type.

**Q5. Can Stream<Double> calculate sum and average?**

Yes. It can use reduction and collectors such as `averagingDouble()`. Primitive streams provide these numeric operations directly.

**Q6. Is DoubleStream always faster than Stream<Double>?**

No. Primitive streams can reduce boxing and allocation overhead, but actual performance depends on the workload and JVM optimizations.

---

## 11. Practical Learning Checklist

### Covered

- [x] IntStream, LongStream and DoubleStream
- [x] Boxing and unboxing
- [x] Stream<T> vs primitive streams
- [x] map() vs mapToObj()
- [x] mapToInt(), mapToLong(), mapToDouble()
- [x] boxed()
- [x] mapToObj()
- [x] asLongStream()
- [x] asDoubleStream()
- [x] sum(), min(), max(), average()
- [x] summaryStatistics()
- [x] IntStream.range() and rangeClosed()
- [x] Performance implications of boxing and unboxing

### Remaining

- [ ] Practical scenarios: when to choose primitive streams vs object streams
- [ ] Benchmarking primitive streams vs object streams
- [ ] Primitive stream practice exercises
- [ ] LongStream and DoubleStream hands-on exercises
- [ ] Primitive stream interview questions

---

## 12. Reference

Official Java documentation:

- [IntStream](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/util/stream/IntStream.html)
- [LongStream](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/util/stream/LongStream.html)
- [DoubleStream](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/util/stream/DoubleStream.html)
- [Stream](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/util/stream/Stream.html)
