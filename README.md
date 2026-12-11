# Parallel K-Means Clustering with Fork/Join

**Parallel Processing — Fall 2026 | Project 4**

A Java implementation of sequential and parallel K-means clustering for two-dimensional datasets. The project uses Java's Fork/Join framework to parallelize point assignment and the accumulation of centroid statistics, verifies the consistency of both implementations, and compares their performance through repeatable experiments and an interactive Swing GUI.

## 1. Project Features

- Sequential and parallel K-means implementations with a common `KMeans` interface.
- Configurable number of clusters (K), maximum iterations, convergence tolerance, initialization seed, and Fork/Join threshold.
- Reproducible synthetic 2D datasets with configurable size, number of Gaussian blobs, spread, and random seed.
- Empty-cluster handling by reseeding, input validation, and final SSE calculation.
- Correctness verification of assignments, centroids, SSE, and iteration counts.
- Benchmarking across dataset sizes, K values, and task thresholds, including overall runtime, per-iteration runtime, and speedup.
- Interactive, side-by-side clustering visualization with centroid markers, iteration navigation, playback controls, and performance charts.

## 2. Requirements

| Component | Requirement |
|---|---|
| Java | JDK 17 or later (compilation target: Java 17) |
| Build tool | Apache Maven recommended; direct `javac` build also supported |
| GUI framework | Java Swing / AWT |
| Dependencies | Java standard library only; no external runtime libraries |
| Dataset | Generated locally; no external dataset download required |
| IDE | Any Java-capable IDE, or a terminal |

A graphical desktop session is required for the GUI. The benchmarks and tests can also run without a graphical display. Internet access is not required by the application; Maven may require an initial download of build plugins.

## 3. Build and Run

Open a terminal in the project root (the directory containing `pom.xml`). If starting from GitHub:

```bash
git clone https://github.com/Ganna06/parallel-kmeans.git
cd parallel-kmeans
```

Check your installation:

```bash
java -version
javac -version
mvn -version
```

### Option A — Maven

Compile the main and test sources using a recent Maven release with Java 17+ compiler support:

```bash
mvn clean test-compile
```

Launch the GUI:

```bash
java -cp target/classes com.parallel.Main
```

Run all three benchmark experiments in the terminal:

```bash
java -cp target/classes com.parallel.Experiments
```

### Option B — Without Maven (offline-friendly)

The project has no external runtime dependencies, so it can be compiled directly with the JDK.

**Windows PowerShell:**

```powershell
New-Item -ItemType Directory -Force target/classes, target/test-classes | Out-Null
$main = @(Get-ChildItem src/main/java -Recurse -Filter *.java | ForEach-Object { $_.FullName })
javac --release 17 -encoding UTF-8 -d target/classes @main
$tests = @(Get-ChildItem src/test/java -Recurse -Filter *.java | ForEach-Object { $_.FullName })
javac --release 17 -encoding UTF-8 -cp target/classes -d target/test-classes @tests
```

**Linux / macOS (Bash):**

```bash
mkdir -p target/classes target/test-classes
find src/main/java -name '*.java' -print0 | xargs -0 javac --release 17 -encoding UTF-8 -d target/classes
find src/test/java -name '*.java' -print0 | xargs -0 javac --release 17 -encoding UTF-8 -cp target/classes -d target/test-classes
```

Use the same GUI and benchmark launch commands shown above. If running the project in an IDE, open/import the Maven project and execute `com.parallel.Main`.

## 4. How to Use the GUI

### Dataset Generation

1. Enter the number of points, number of blobs, spread, and random seed.
2. Click **Generate Data** to display the unlabeled dataset.
3. For a small demonstration, use 1,000 points, 4 blobs, spread 2.0, and seed 42.

### Clustering Visualization

1. Set K, threshold, maximum iterations, tolerance, and initialization seed.
2. Click **Run Sequential**, **Run Parallel**, or **Run Both**.
3. Compare the color-coded clusters, centroid markers, runtime, SSE, and iteration counts.
4. Use **Previous**, **Next**, **Play**, **Pause**, **Reset Animation**, the iteration slider, or playback speed control to explore clustering history.
5. With **Run Both**, verify the reported correctness status. Use the final state to compare the two results.

Suggested demonstration configuration: K = 4, threshold = 512, maximum iterations = 100, tolerance = 0.000001, initialization seed = 42.

### Performance Analysis

Select an experiment and click **Run Benchmarks**. The dashboard displays runtime and speedup charts, SSE and iteration counts, and a per-iteration timing chart. Select a result row to inspect its iteration timings. Visualization history is disabled during benchmarks to avoid its recording overhead.

## 5. Algorithm and Parallel Design

K-means is an unsupervised clustering algorithm that seeks to minimize the sum of squared Euclidean distances between each point and its assigned centroid (SSE).

1. Select K distinct initial centroids from the dataset using a seeded random shuffle.
2. Assign each point to its nearest centroid using squared Euclidean distance.
3. Recompute each non-empty cluster's centroid as the mean of its assigned points.
4. Reseed empty clusters using a point farthest from its nearest active centroid.
5. Repeat until the maximum centroid movement is within the tolerance (with no reseeding in that iteration), or the maximum iteration count is reached.
6. Perform a final assignment using the final centroids, then calculate SSE.

The sequential version performs assignment and centroid updates in one thread. The parallel version uses `ForkJoinPool` and `KMeansAssignTask extends RecursiveTask<PartialResult>`:

```mermaid
flowchart TD
    A[Current centroids and dataset range] --> B{Range size within threshold?}
    B -->|No| C[Split into left and right ranges]
    C --> D[Fork left task]
    C --> E[Compute right task]
    D --> F[Join and merge partial results]
    E --> F
    B -->|Yes| G[Assign points and accumulate local statistics]
    F --> H[Return combined result]
    G --> H
```

Each child task recursively applies the same splitting rule. Leaf tasks store assignments, coordinate sums (`sumX`, `sumY`), and counts in task-local `PartialResult` objects. Merging adds the sums and counts and combines assignments in dataset order. After the root task completes, the updated centroid is calculated using the total coordinate sums divided by the total point count, rather than averaging task-level means. This avoids contention on shared mutable accumulators.

The assignment phase costs O(N × K) for 2D data per iteration. Iterations remain sequentially dependent because each one needs the updated centroids from the previous iteration. Final centroid updates and SSE calculation are sequential; the accumulation of centroid statistics is parallelized.

## 6. Project Structure

```text
parallel-kmeans/
├── pom.xml
├── README.md
├── src/
│   ├── main/java/com/parallel/
│   │   ├── Main.java
│   │   ├── Point.java
│   │   ├── Cluster.java
│   │   ├── DataGenerator.java
│   │   ├── KMeans.java
│   │   ├── KMeansConfig.java
│   │   ├── KMeansInitializer.java
│   │   ├── KMeansValidator.java
│   │   ├── KMeansUtils.java
│   │   ├── KMeansSequential.java
│   │   ├── KMeansParallel.java
│   │   ├── KMeansAssignTask.java
│   │   ├── PartialResult.java
│   │   ├── KMeansResult.java
│   │   ├── IterationSnapshot.java
│   │   ├── Experiments.java
│   │   ├── ExperimentResult.java
│   │   ├── KMeansGUI.java
│   │   ├── DatasetPanel.java
│   │   ├── ClusteringPanel.java
│   │   ├── ClusteringResultsPanel.java
│   │   ├── ScatterPlotPanel.java
│   │   ├── PerformancePanel.java
│   │   ├── PerformanceChartPanel.java
│   │   └── UITheme.java
│   └── test/java/com/parallel/
│       ├── ManualTests.java
│       ├── ParallelVerification.java
│       ├── ParallelEdgeCaseTests.java
│       ├── HistoryVerificationTests.java
│       ├── IterationSnapshotTests.java
│       ├── KMeansResultHistoryTests.java
│       └── SequentialHistoryTests.java
```

| Component | Responsibility |
|---|---|
| `Point`, `Cluster` | 2D data representation and cluster mean calculation |
| `KMeans`, `KMeansConfig` | Common algorithm contract and configuration |
| `DataGenerator`, `KMeansInitializer`, `KMeansValidator`, `KMeansUtils` | Synthetic data, initialization, validation, and reseeding helper |
| `KMeansSequential`, `KMeansParallel` | Clustering implementations |
| `KMeansAssignTask`, `PartialResult` | Recursive decomposition and safe reduction |
| `KMeansResult`, `IterationSnapshot` | Results, timing, and visualization history |
| `Experiments`, `ExperimentResult` | Repeatable performance experiments and metrics |
| `KMeansGUI`, GUI panels, `UITheme` | Swing interface, visualization, and performance dashboard |

The design uses encapsulation, abstraction, polymorphism, immutable points/configuration, and defensive copying to separate computation from presentation.

## 7. Testing and Correctness Verification

The test classes are standalone Java programs with `main()` methods, not JUnit tests. Compiling them or running `mvn test` alone does not guarantee that these checks have executed. Run them explicitly after compiling.

**Windows PowerShell:**

```powershell
$suites = 'ManualTests', 'ParallelVerification', 'ParallelEdgeCaseTests', 'HistoryVerificationTests', 'IterationSnapshotTests', 'KMeansResultHistoryTests', 'SequentialHistoryTests'
foreach ($suite in $suites) {
    java -cp "target/classes;target/test-classes" "com.parallel.$suite"
    if ($LASTEXITCODE -ne 0) { throw "Test failed: $suite" }
}
```

**Linux / macOS (Bash):**

```bash
for suite in ManualTests ParallelVerification ParallelEdgeCaseTests HistoryVerificationTests IterationSnapshotTests KMeansResultHistoryTests SequentialHistoryTests; do
  java -cp 'target/classes:target/test-classes' "com.parallel.$suite" || exit 1
done
```

Inspect the printed summaries as well as the exit codes. Verification of source snapshot `057b188` produced:

| Verification | Recorded result |
|---|---|
| Java compilation | 25 main files and 7 test files compiled |
| Original test suites | 7/7 passed |
| Manual checks | 125/125 passed |
| Sequential / parallel benchmark comparisons | 50/50 passed |
| Additional GUI integration checks | 20/20 passed (separate verification harness) |

Tests cover known clustering solutions, invalid inputs, duplicate points, empty clusters, K greater than the number of unique points, reproducibility, stopping conditions, and snapshot consistency. The benchmark additionally checks exact assignment and iteration-count agreement and approximate numerical agreement of SSE and centroids (relative tolerance 1e-9).

## 8. Performance Experiments

Each configuration uses the same dataset and initialization seed for both implementations. The benchmark performs one warm-up run and five measured runs per implementation, alternates execution order, disables history recording, and verifies correctness after every measured pair.

Fixed settings: four synthetic blobs, spread 10.0, dataset seed 42, initialization seed 42, maximum iterations 100, convergence tolerance 1e-6. The parallel pool uses Java's default parallelism.

**Metrics:** mean overall runtime (ms), mean time per iteration (ms), speedup = sequential runtime / parallel runtime, final SSE, and iteration count.

### Recorded reference benchmark

The following values are from the original `Experiments` runner during independent Linux/OpenJDK 21 verification of the submitted source. Both implementations had matching iteration counts and SSE to the displayed precision. Times vary across machines and runs.

| Experiment | N | K | Threshold | Seq. ms | Par. ms | Speedup | SSE (both) | Iterations (both) | Seq. ms/iter | Par. ms/iter |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| Dataset size | 10000 | 4 | 512 | 8.300 | 10.929 | 0.759x | 1970743.897 | 13 | 0.358 | 0.579 |
| Dataset size | 50000 | 4 | 512 | 44.952 | 60.307 | 0.745x | 7854222.492 | 21 | 1.727 | 2.329 |
| Dataset size | 100000 | 4 | 512 | 356.539 | 193.414 | 1.843x | 28684724.293 | 100 | 3.433 | 1.826 |
| K value | 100000 | 2 | 512 | 21.509 | 18.001 | 1.195x | 63483798.915 | 7 | 1.786 | 1.228 |
| K value | 100000 | 4 | 512 | 288.619 | 151.462 | 1.906x | 28684724.293 | 100 | 2.772 | 1.416 |
| K value | 100000 | 8 | 512 | 286.869 | 145.760 | 1.968x | 13596930.862 | 77 | 3.556 | 1.796 |
| Threshold | 100000 | 4 | 256 | 250.993 | 156.499 | 1.604x | 28684724.293 | 100 | 2.427 | 1.418 |
| Threshold | 100000 | 4 | 512 | 261.100 | 142.624 | 1.831x | 28684724.293 | 100 | 2.524 | 1.296 |
| Threshold | 100000 | 4 | 1000 | 260.017 | 174.955 | 1.486x | 28684724.293 | 100 | 2.516 | 1.660 |
| Threshold | 100000 | 4 | 2048 | 287.493 | 140.283 | 2.049x | 28684724.293 | 100 | 2.705 | 1.308 |

### Additional Windows GUI demonstration

A separate run captured in the project screenshots produced the following results for K = 4 and threshold = 512:

| Dataset size | Sequential (ms) | Parallel (ms) | Speedup |
|---:|---:|---:|---:|
| 10,000 | 5.300 | 5.065 | 1.046x |
| 50,000 | 47.219 | 18.935 | 2.494x |
| 100,000 | 381.226 | 131.328 | 2.903x |

These measurements are separate from the Linux reference benchmark and should not be combined into a single average.

### Interpretation and Trade-offs

- Parallel execution can be slower for small workloads because task creation, worker startup, merging, and memory allocation introduce overhead.
- Larger datasets and larger K values can increase the amount of work available for parallel execution, but iteration counts also affect overall runtime.
- Smaller thresholds create more tasks; larger thresholds reduce scheduling and merge overhead but may limit concurrency. No single threshold is optimal for every workload or machine.
- The recorded reference benchmark reached 2.049x speedup at N = 100,000, K = 4, threshold = 2048. The separate Windows demonstration reached 2.903x for N = 100,000, K = 4, threshold = 512.
- Matching SSE confirms consistent objective values between implementations; it does not guarantee a globally optimal clustering. SSE should not be compared across different dataset sizes as a standalone quality measure.
- The N = 100,000, K = 4 benchmark reached the 100-iteration limit, so tolerance-based convergence cannot be assumed for that configuration.

## 9. Bonus Features and Limitations

The implemented bonus is an integrated Java Swing visualization and performance dashboard: two-dimensional color-coded clusters, centroid markers, side-by-side comparisons, iteration history and animation, and interactive runtime/speedup/per-iteration charts. The dataset generator and benchmark runner are integrated into the GUI.

Current limitations include sensitivity to random initialization and local minima, allocation/copying overhead during reduction, pool creation for each parallel fit, and additional memory use when recording iteration history. Extremely large finite coordinates can also overflow `double` arithmetic. The implementation is intended for ordinary finite 2D datasets and does not implement k-means++ or multiple random restarts.

## 10. Documentation and Demonstration

The final submission should include this README and `Parallel_KMeans_Report.pdf` alongside the source and `pom.xml`. The report explains the algorithm, object-oriented design, Fork/Join reduction, experimental results, and limitations. The submission also includes screenshots and a demonstration video showing dataset generation, sequential and parallel execution, correctness verification, animation, and performance comparison.

For the live demonstration, launch `com.parallel.Main`, generate the sample dataset, run both algorithms, inspect matching results, replay the iteration history, and open the performance dashboard. Use the benchmark tab rather than the visualization timings for repeated performance comparisons.
