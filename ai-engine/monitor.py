
import psutil
import time
from datetime import datetime

print("AI Cloud Self-Healing System")
print("=" * 40)

while True:
    cpu_usage = psutil.cpu_percent(interval=1)
    memory_usage = psutil.virtual_memory().percent

    print(f"Time: {datetime.now().strftime('%H:%M:%S')}")
    print(f"CPU Usage: {cpu_usage}%")
    print(f"Memory Usage: {memory_usage}%")

    if cpu_usage > 80:
        print("WARNING: High CPU usage detected!")

    if memory_usage > 80:
        print("WARNING: High Memory usage detected!")

    print("-" * 40)
    time.sleep(2)
