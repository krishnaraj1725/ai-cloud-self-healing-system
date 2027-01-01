
from fastapi import FastAPI
from fastapi.responses import Response
from sklearn.ensemble import IsolationForest
from prometheus_client import Gauge, generate_latest, CONTENT_TYPE_LATEST
import psutil
import numpy as np
from datetime import datetime

app = FastAPI(
    title="AI Cloud Self-Healing System",
    description="AI-powered cloud infrastructure monitoring API",
    version="1.0"
)

# Prometheus metrics
cpu_gauge = Gauge(
    "ai_cpu_usage_percent",
    "Current system CPU usage percentage"
)

memory_gauge = Gauge(
    "ai_memory_usage_percent",
    "Current system memory usage percentage"
)

anomaly_gauge = Gauge(
    "ai_anomaly_detected",
    "AI anomaly detection: 1 = anomaly, 0 = normal"
)

status_gauge = Gauge(
    "ai_monitoring_status",
    "AI monitoring status: 1 = running"
)

# Collect baseline system metrics
training_data = []

for i in range(30):
    cpu = psutil.cpu_percent(interval=1)
    memory = psutil.virtual_memory().percent
    training_data.append([cpu, memory])

# Train anomaly detection model
model = IsolationForest(
    contamination=0.10,
    random_state=42
)

model.fit(np.array(training_data))


def collect_metrics():
    cpu = psutil.cpu_percent(interval=1)
    memory = psutil.virtual_memory().percent

    prediction = model.predict([[cpu, memory]])
    anomaly = prediction[0] == -1

    # Update Prometheus metrics
    cpu_gauge.set(cpu)
    memory_gauge.set(memory)
    anomaly_gauge.set(1 if anomaly else 0)
    status_gauge.set(1)

    return {
        "timestamp": datetime.now().isoformat(),
        "cpu_usage": cpu,
        "memory_usage": memory,
        "anomaly_detected": bool(anomaly),
        "status": "ANOMALY" if anomaly else "NORMAL"
    }


@app.get("/")
def home():
    return {
        "application": "AI Cloud Self-Healing System",
        "status": "Running",
        "message": "AI monitoring API is ready"
    }


@app.get("/api/metrics")
def get_metrics():
    return collect_metrics()


@app.get("/metrics")
def prometheus_metrics():
    collect_metrics()

    return Response(
        content=generate_latest(),
        media_type=CONTENT_TYPE_LATEST
    )
