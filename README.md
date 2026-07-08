# Asynchnornous-Programming
Asynchronous tasks using an executor service and submit them to get Future objects. CompletableFuture methods like supplyAsync to run tasks asynchronously, thenApply to transform results, thenCompose to chain dependent tasks, and thenCombine to combine results of independent tasks. 
## Chapter 1: Asynchronous Programming using `ExecutorService`, `Callable`, and `Future`

This example demonstrates how Java executes multiple tasks concurrently using a thread pool and retrieves their results asynchronously.

---

# 1. Concepts Covered

* `ExecutorService`
* Thread Pool (`FixedThreadPool`)
* `Callable`
* `Future`
* Asynchronous Task Execution
* Polling using `isDone()`
* Retrieving result using `get()`

---

# 2. What does this program do?

Two independent tasks are submitted to an `ExecutorService`.

* **TimeConsumingTask**

    * Simulates fetching data over the network.
    * Takes **4 seconds**.

* **OtherTask**

    * Simulates processing data.
    * Takes **1 second**.

Instead of waiting immediately, the main thread continues executing and periodically checks whether both tasks have completed.

---

# 3. Components Used

## 1. Callable

```java
public class TimeConsumingTask implements Callable<String>
```

### Purpose

Represents a task that

* executes asynchronously
* returns a value
* may throw exceptions

Unlike `Runnable`, `Callable` can return a result.

Method:

```java
String call() throws Exception
```

---

## 2. ExecutorService

```java
ExecutorService executorService =
        Executors.newFixedThreadPool(2);
```

Creates a thread pool containing **2 worker threads**.

Instead of creating threads manually,

```java
new Thread(...)
```

the Executor manages thread creation, scheduling, and reuse.

Advantages:

* Better performance
* Thread reuse
* Controlled concurrency
* Easier shutdown

---

## 3. submit()

```java
Future<String> future1 =
        executorService.submit(new TimeConsumingTask());
```

`submit()` executes the task asynchronously.

It immediately returns a `Future` object.

The task continues running in another thread.

Main thread does **not** wait here.

---

## 4. Future

A `Future` represents the **result of an asynchronous computation**.

It lets us

* check completion
* wait if needed
* retrieve the result
* cancel the task

---

# 4. Execution Flow

```
Main Thread
    |
    |---- create ExecutorService (2 threads)
    |
    |---- submit Task1
    |               |
    |               ---> Thread-1 executes TimeConsumingTask
    |
    |---- submit Task2
                    |
                    ---> Thread-2 executes OtherTask

Meanwhile Main Thread

while(...)
{
    prints message
    sleeps
}

Task2 completes after 1 second

Task1 completes after 4 seconds

future.get()

prints results

shutdown()
```

---

# 5. Understanding the While Loop

```java
while(!future1.isDone() && !future2.isDone())
```

Meaning:

Continue looping **only while BOTH tasks are unfinished**.

Example timeline:

```
0 sec

Task1 Running
Task2 Running

Loop executes

-------------

1 sec

Task2 Finished

future2.isDone() = true

Condition becomes

!false && !true

true && false

false

Loop exits
```

Notice:

The loop exits after Task2 completes, even though Task1 is still running.

Then

```java
future1.get()
```

blocks until Task1 finishes.

---

A better condition would be

```java
while(!(future1.isDone() && future2.isDone()))
```

or

```java
while(!future1.isDone() || !future2.isDone())
```

which means:

Continue until **both** tasks finish.

---

# 6. get()

```java
future1.get();
```

Returns the task result.

If the task isn't finished,

`get()` **blocks** until completion.

Example

```
Task running...

↓

future.get()

↓

wait

↓

task finishes

↓

return result
```

---

# 7. isDone()

```java
future.isDone()
```

Returns

```
false → task still running

true → task completed
```

Useful when you don't want to block immediately.

---

# 8. shutdown()

```java
executorService.shutdown();
```

Gracefully stops the thread pool.

Previously submitted tasks finish.

No new tasks are accepted.

Always call this after using an `ExecutorService`.

---

# 9. Timeline

```
Time

0 sec

Thread-1
Network Task
Running

Thread-2
Processing Task
Running

Main
Checking completion

----------------------------

1 sec

Processing Finished

Main exits loop

Calls future1.get()

Blocks

----------------------------

4 sec

Network Finished

future1.get()

Returns result

Program ends
```

Total time ≈ **4 seconds**, not 5, because both tasks run concurrently.

---

# 10. Key APIs

| Method                     | Purpose                              |
| -------------------------- | ------------------------------------ |
| `Callable.call()`          | Defines a task that returns a result |
| `submit()`                 | Executes task asynchronously         |
| `Future.get()`             | Waits for and retrieves result       |
| `Future.isDone()`          | Checks if task completed             |
| `shutdown()`               | Stops accepting new tasks            |
| `TimeUnit.SECONDS.sleep()` | Delays execution for simulation      |

---

# 11. Runnable vs Callable

| Runnable                        | Callable                     |
| ------------------------------- | ---------------------------- |
| No return value                 | Returns a value              |
| `run()`                         | `call()`                     |
| Cannot throw checked exceptions | Can throw checked exceptions |
| `execute()`                     | `submit()`                   |
| No `Future`                     | Returns `Future`             |

---

# 12. ExecutorService vs Thread

| Thread                 | ExecutorService           |
| ---------------------- | ------------------------- |
| Create thread manually | Thread pool management    |
| Costly for many tasks  | Efficient thread reuse    |
| Hard to manage         | Easy lifecycle management |
| Less scalable          | Highly scalable           |

---

# 13. Interview Notes (Quick Revision)

* `Callable` is used when a task needs to return a result or throw checked exceptions.
* `submit()` executes a task asynchronously and returns a `Future`.
* `Future` acts as a placeholder for a result that will be available later.
* `get()` blocks until the task completes; `isDone()` checks completion without blocking.
* `ExecutorService` manages a pool of reusable threads, improving performance over creating threads manually.
* `shutdown()` should always be called to release thread pool resources.
* Multiple independent tasks can execute concurrently, reducing total execution time.

---

# 14. Common Interview Questions

### Q1. Why use `Callable` instead of `Runnable`?

**Answer:** `Callable` can return a value and throw checked exceptions, whereas `Runnable` cannot.

### Q2. What does `Future` represent?

**Answer:** It represents the pending result of an asynchronous computation and provides methods like `get()`, `isDone()`, and `cancel()`.

### Q3. Does `submit()` block the calling thread?

**Answer:** No. It returns immediately with a `Future`, while the task runs in a worker thread.

### Q4. What happens if `get()` is called before the task finishes?

**Answer:** The calling thread blocks until the task completes.

### Q5. What is wrong with the loop condition in this code?

**Answer:** `while (!future1.isDone() && !future2.isDone())` exits as soon as either task completes. To wait until **both** tasks finish, use:

```java
while (!future1.isDone() || !future2.isDone())
```

or equivalently:

```java
while (!(future1.isDone() && future2.isDone()))
```

