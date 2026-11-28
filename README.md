# Parallel K-Means Clustering

## Project Overview

This project implements Sequential and Parallel K-Means Clustering in Java. The parallel implementation will use the Fork/Join Framework to improve computational performance.

The project aims to compare both implementations in terms of correctness, execution time, speedup, and clustering quality.

## Technologies

- Java
- Maven
- Java Fork/Join Framework
- Git and GitHub

## Features

- Two-dimensional data points
- Configurable K-Means parameters
- Synthetic data generation using Gaussian Blobs
- Reproducible datasets using random seeds
- Input validation
- Sequential K-Means (planned)
- Parallel K-Means (planned)
- Performance evaluation (planned)
- Cluster visualization (planned)

## Project Structure

- `src/main/java/com/parallel`: Core implementation
- `src/test/java/com/parallel`: Testing code
- `pom.xml`: Maven project configuration

## Build

Run the following command from the project root:

`mvn clean test-compile`

## Current Progress

- [x] Core data models
- [x] K-Means configuration and interface
- [x] Input validation
- [x] Synthetic data generator
- [x] Initial manual testing
- [ ] Centroid initialization
- [ ] Sequential K-Means
- [ ] Parallel K-Means
- [ ] Comprehensive correctness testing
- [ ] Performance experiments
- [ ] Visualization and documentation

## Academic Project

Parallel Computing Course — Project 4: Parallel K-Means Clustering.