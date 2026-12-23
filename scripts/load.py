"""Bounded local HTTP load generator. Compare identical request counts and concurrency."""
import argparse, concurrent.futures, math, time, urllib.request, urllib.error
parser = argparse.ArgumentParser()
parser.add_argument("--path", default="/reports?mode=fast")
parser.add_argument("--requests", type=int, default=100)
parser.add_argument("--workers", type=int, default=8)
args = parser.parse_args()
if not (1 <= args.requests <= 1000 and 1 <= args.workers <= 32 and args.path.startswith("/") and not args.path.startswith("//")):
    parser.error("Use local path, 1..1000 requests, 1..32 workers")
url = "http://127.0.0.1:8080" + args.path
def fetch(_):
    start = time.perf_counter()
    try:
        with urllib.request.urlopen(url, timeout=5) as response:
            response.read()
            code = response.status
    except urllib.error.HTTPError as ex:
        code = ex.code
    except OSError:
        code = 0
    return (1000 * (time.perf_counter() - start), code)
start = time.perf_counter()
with concurrent.futures.ThreadPoolExecutor(max_workers=args.workers) as pool:
    results = list(pool.map(fetch, range(args.requests)))
latencies = sorted(ms for ms, code in results if code == 200)
elapsed = time.perf_counter() - start
print("requests:", len(results), "successful:", len(latencies), "elapsed_s:", round(elapsed,2))
print("status counts:", {code: sum(c == code for _,c in results) for code in set(c for _,c in results)})
if latencies:
    for q in (.50,.95,.99):
        print(f"p{int(q*100)} (successful ms): {latencies[max(0,math.ceil(q*len(latencies))-1)]:.2f}")
    print("successful requests/s:", round(len(latencies)/elapsed,2))
