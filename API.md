# API
- GET /reports?mode=slow or fast: 50 customer totals, query count. Both return the same business data.
- GET /bounded-wait?millis=100: simulated bounded DB wait (0–500ms); 429 at the admission limit.
- GET /actuator/health, /actuator/metrics, /actuator/prometheus.

    curl 'http://localhost:8080/reports?mode=fast'
    curl http://localhost:8080/actuator/metrics/lab.report.duration
    python3 scripts/load.py --path '/bounded-wait?millis=300' --workers 16

