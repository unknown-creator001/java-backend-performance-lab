# Java backend performance lab

Measure a deliberately inefficient read path against an optimized one, observe JVM and connection-pool metrics, and investigate bounded contention with repeatable load and JFR.

## Starter branch

Implement the TODOs before consulting the reference. Tests intentionally fail until complete.

## Learning workflow

Use **starter** to implement the commented TODOs independently. **main** is the full reference. Read LEARNING.md and practice each milestone before looking at the solution. The supplied tests compile in starter but intentionally fail until implementation.

Requirements: Java 17+, Maven 3.9 recommended, Git, terminal/IDE. Docker with Compose v2 is also required.

    git clone https://github.com/unknown-creator001/java-backend-performance-lab.git
    cd java-backend-performance-lab
    git switch starter
    git switch -c my-learning

    docker compose up -d --wait postgres
    mvn verify
    mvn spring-boot:run
    python3 scripts/load.py --path /reports?mode=slow
    python3 scripts/load.py --path /reports?mode=fast

Optional dashboards: docker compose up -d prometheus grafana. See LEARNING.md for profiling experiments.

Use mvn verify to run the automated tests and create a build. GitHub Actions verifies main and compiles starter. Commit each completed milestone on your learning branch.

## Boundaries

Do not extrapolate local measurements into production capacity claims. All data is synthetic; deliberate latency and concurrency are bounded. JFR and metrics are local educational tooling.

Educational use only, synthetic data only. Never deploy tutorial credentials or unauthenticated services to public networks.
