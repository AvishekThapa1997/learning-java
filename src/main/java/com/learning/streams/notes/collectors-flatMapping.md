# `Collectors.flatMapping()` --- Java 9

## 1. What problem does it solve?

`Collectors.flatMapping()` is useful when a collector receives an
element that contains a nested collection or stream, and you want to
pass the nested elements individually to a downstream collector.

Example: group customer orders by customer and collect all distinct
product categories across that customer's order items.

``` java
record OrderItem(String productName, String category, int quantity) {}
record CustomerOrder(String orderId, String customerName, List<OrderItem> items) {}
```

## 2. Signature

``` java
public static <T, U, A, R> Collector<T, ?, R> flatMapping(
    Function<? super T, ? extends Stream<? extends U>> mapper,
    Collector<? super U, A, R> downstream
)
```

  Type   Meaning
  ------ ----------------------------------------------------
  `T`    Element received by this collector
  `U`    Element emitted by the stream returned by `mapper`
  `A`    Accumulation type of the downstream collector
  `R`    Final result type of the downstream collector

For the customer-order example, `T` is `CustomerOrder`, `U` is
`OrderItem`, and the final downstream result `R` is `Set<String>` when
collecting categories.

The wildcard in `Collector<T, ?, R>` hides the collector's own
accumulation type from the caller.

## 3. The key idea: flatten inside the downstream collector

``` java
orders.stream()
    .collect(Collectors.groupingBy(
        CustomerOrder::customerName,
        Collectors.flatMapping(
            order -> order.items().stream(),
            Collectors.mapping(
                OrderItem::category,
                Collectors.toSet()
            )
        )
    ));
```

Read this from the outside inward:

1.  `groupingBy(CustomerOrder::customerName)` creates a group for each
    customer.
2.  For each order assigned to that customer's group, `flatMapping()`
    invokes its mapper.
3.  `order.items().stream()` produces a stream of that order's
    `OrderItem` values.
4.  `flatMapping()` consumes that nested stream and forwards its
    individual `OrderItem` elements to the downstream collector.
5.  `mapping(OrderItem::category, toSet())` extracts each category and
    accumulates it in the customer's set.

Conceptual result:

``` text
{
    Alice   = [Electronics, Accessories, Furniture],
    Bob     = [Fashion, Furniture],
    Charlie = [Accessories, Electronics]
}
```

## 4. One customer, one downstream accumulation

Suppose Alice has two orders:

``` text
ORD-101: [Electronics, Accessories]
ORD-103: [Electronics, Furniture]
```

The downstream `toSet()` collector maintains the accumulation for
Alice's group.

-   While processing `ORD-101`, its categories are added to Alice's set.
-   The item stream for `ORD-101` is consumed.
-   While processing `ORD-103`, its categories are added to that same
    set.
-   The duplicate `Electronics` value is ignored by the set.

Final result:

``` text
Alice = [Electronics, Accessories, Furniture]
```

Important distinctions:

-   Each order's item stream is consumed as part of processing that
    order.
-   The downstream accumulation belongs to the customer's group, not to
    an individual order.
-   The downstream set is not recreated for every order in that group.

This describes the conceptual sequential processing model. Parallel
collection may use multiple partial accumulation containers that are
later combined.

## 5. `mapping()` versus `flatMapping()`

### `mapping()`

``` java
Collectors.mapping(
    order -> order.items(),
    Collectors.toList()
)
```

The mapper produces one value for each input order: a `List<OrderItem>`.
The downstream collector therefore receives lists. The resulting shape
is conceptually:

``` java
List<List<OrderItem>>
```

If the mapper instead returns a stream:

``` java
Collectors.mapping(
    order -> order.items().stream(),
    Collectors.toList()
)
```

the downstream collector receives each stream as one value. The result
is conceptually:

``` java
List<Stream<OrderItem>>
```

It does not consume and flatten those streams for you.

### `flatMapping()`

``` java
Collectors.flatMapping(
    order -> order.items().stream(),
    Collectors.toList()
)
```

The mapper returns a `Stream<OrderItem>`. `flatMapping()` consumes that
stream and sends its individual `OrderItem` elements to the downstream
collector.

  -----------------------------------------------------------------------
  `mapping()`                         `flatMapping()`
  ----------------------------------- -----------------------------------
  Maps each input to one output value Maps each input to a stream of zero
                                      or more output values

  Does not flatten a nested           Consumes and flattens the mapped
  collection or stream                stream

  Downstream receives the mapped      Downstream receives each emitted
  value                               element
  -----------------------------------------------------------------------

Mental model:

-   `mapping`: one input element becomes one downstream element.
-   `flatMapping`: one input element becomes zero or more downstream
    elements.

## 6. `Stream.flatMap()` versus `Collectors.flatMapping()`

These operations solve related problems, but operate at different
points.

### `Stream.flatMap()`

``` java
orders.stream()
    .flatMap(order -> order.items().stream())
```

This is an intermediate Stream operation. It flattens the stream before
the terminal collection operation.

In the customer example, flattening orders directly would lose the
customer association unless that association is carried forward, for
example by creating a customer-category pair.

### `Collectors.flatMapping()`

``` java
orders.stream()
    .collect(Collectors.groupingBy(
        CustomerOrder::customerName,
        Collectors.flatMapping(
            order -> order.items().stream(),
            Collectors.mapping(
                OrderItem::category,
                Collectors.toSet()
            )
        )
    ));
```

This performs flattening inside a downstream collector. The outer
`groupingBy()` retains responsibility for grouping orders by customer,
while the downstream collector processes the items belonging to each
group.

Use `Collectors.flatMapping()` when flattening belongs naturally inside
a downstream aggregation, especially with `groupingBy()`.

## 7. Empty nested streams

An order can contain no items:

``` java
new CustomerOrder("ORD-106", "Charlie", List.of())
```

The mapper returns an empty stream. An empty stream contributes no
elements to the downstream collector.

However, when this order is encountered by the outer `groupingBy()`,
Charlie's group is still created. Its downstream set is empty if Charlie
has no other items.

Conceptually:

``` text
Charlie = []
```

## 8. Complete runnable example

**File:**
`src/main/java/com/learning/streams/revision/CustomerCategoryAnalytics.java`

``` java
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

record OrderItem(String productName, String category, int quantity) {}

record CustomerOrder(String orderId, String customerName, List<OrderItem> items) {}

public class CustomerCategoryAnalytics {
    public static void main(String[] args) {
        List<CustomerOrder> orders = List.of(
            new CustomerOrder("ORD-101", "Alice", List.of(
                new OrderItem("MacBook", "Electronics", 1),
                new OrderItem("Mouse", "Accessories", 2),
                new OrderItem("Keyboard", "Accessories", 1)
            )),
            new CustomerOrder("ORD-102", "Bob", List.of(
                new OrderItem("T-Shirt", "Fashion", 2),
                new OrderItem("Shoes", "Fashion", 1)
            )),
            new CustomerOrder("ORD-103", "Alice", List.of(
                new OrderItem("Phone", "Electronics", 1),
                new OrderItem("Chair", "Furniture", 1)
            )),
            new CustomerOrder("ORD-104", "Charlie", List.of(
                new OrderItem("Watch", "Accessories", 1),
                new OrderItem("Laptop", "Electronics", 1)
            )),
            new CustomerOrder("ORD-105", "Bob", List.of(
                new OrderItem("Table", "Furniture", 1)
            )),
            new CustomerOrder("ORD-106", "Charlie", List.of())
        );

        Map<String, Set<String>> categoriesByCustomer = orders.stream()
            .collect(Collectors.groupingBy(
                CustomerOrder::customerName,
                Collectors.flatMapping(
                    order -> order.items().stream(),
                    Collectors.mapping(
                        OrderItem::category,
                        Collectors.toSet()
                    )
                )
            ));

        System.out.println(categoriesByCustomer);
    }
}
```

`Collectors.toSet()` does not guarantee iteration order. If
deterministic insertion order is required, use:

``` java
Collectors.toCollection(LinkedHashSet::new)
```

## 9. Common mistakes

### Mistake 1: Expecting `mapping()` to flatten

`mapping(order -> order.items().stream(), downstream)` passes each
mapped stream as a value. It does not consume that stream and pass its
elements downstream.

### Mistake 2: Expecting a separate final set for every order

The downstream collector is part of the customer's group. Its
accumulation is shared across the orders assigned to that group during
sequential collection.

### Mistake 3: Confusing the outer and inner element types

In the example:

-   Outer collector input: `CustomerOrder`.
-   Stream emitted by the mapper: `Stream<OrderItem>`.
-   Downstream mapping output: `String`.
-   Final downstream result: `Set<String>`.

Track the type at each boundary. A type such as
`Stream<Stream<Set<String>>>` is not produced by this collector
composition.

### Mistake 4: Using `flatMapping()` when ordinary `mapping()` is enough

If each input produces exactly one value and there is no nested stream
to flatten, `mapping()` is usually the appropriate choice.

## 10. When should you use `Collectors.flatMapping()`?

Use it when:

-   You are grouping parent objects and aggregating elements from a
    nested collection.
-   Each input can contribute zero, one, or many downstream elements.
-   You want to keep flattening inside a downstream collector rather
    than flattening the outer stream first.

Common examples:

-   Distinct skills per employee across multiple projects.
-   Product categories per customer across multiple orders.
-   Tags per article across associated metadata.
-   Permissions per user across assigned roles.
-   Transaction types per account across batches.

## 11. Version

`Collectors.flatMapping()` was introduced in **Java 9**.

## 12. Revision notes

1.  `flatMapping()` is a collector adapter, not a Stream intermediate
    operation.
2.  Its mapper returns a `Stream`.
3.  It consumes the mapped stream and forwards individual elements to
    the downstream collector.
4.  It is particularly useful inside `groupingBy()`.
5.  An empty mapped stream contributes no downstream elements.
6.  The downstream accumulation belongs to the outer group's collector,
    not to each individual parent element.
