import sys
from pathlib import Path
from types import SimpleNamespace
from unittest.mock import patch

import pytest
from fastapi.testclient import TestClient

# Add the AI Engine directory to Python's import path
AI_ENGINE_PATH = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(AI_ENGINE_PATH))

# Mock system metrics during import to avoid 30 seconds of real sampling
with patch("psutil.cpu_percent", return_value=10.0), \
     patch("psutil.virtual_memory", return_value=SimpleNamespace(percent=40.0)):
    import ai_api


@pytest.fixture
def client():
    return TestClient(ai_api.app)


def test_home_endpoint(client):
    response = client.get("/")

    assert response.status_code == 200
    assert response.json()["status"] == "Running"
    assert response.json()["application"] == "AI Cloud Self-Healing System"


def test_metrics_endpoint(client, monkeypatch):
    expected_metrics = {
        "timestamp": "2027-01-02T10:00:00",
        "cpu_usage": 25.0,
        "memory_usage": 60.0,
        "anomaly_detected": False,
        "status": "NORMAL"
    }

    monkeypatch.setattr(
        ai_api,
        "collect_metrics",
        lambda: expected_metrics
    )

    response = client.get("/api/metrics")

    assert response.status_code == 200
    assert response.json() == expected_metrics


def test_prometheus_endpoint(client, monkeypatch):
    monkeypatch.setattr(ai_api, "collect_metrics", lambda: {})

    ai_api.cpu_gauge.set(25.0)
    ai_api.memory_gauge.set(60.0)
    ai_api.anomaly_gauge.set(0)
    ai_api.status_gauge.set(1)

    response = client.get("/metrics")

    assert response.status_code == 200
    assert "ai_cpu_usage_percent" in response.text
    assert "ai_memory_usage_percent" in response.text
    assert "ai_anomaly_detected" in response.text
    assert "ai_monitoring_status" in response.text
