
import psutil
import numpy as np
import time
from datetime import datetime
from sklearn.ensemble import IsolationForest

print("AI Cloud Self-Healing System")
print("=" * 45)

# Step 1: Collect real system metrics
training_data = []

print("Collecting real system metrics...")
print("Please wait 30 seconds.")

for i in range(30):
    cpu = psutil.cpu_percent(interval=1)
    memory = psutil.virtual_memory().percent

    training_data.append([cpu, memory])

    print(f"Sample {i + 1}/30 | CPU: {cpu}% | RAM: {memory}%")

# Step 2: Train the AI model
model = IsolationForest(
    contamination=0.10,
    random_state=42
)

model.fit(np.array(training_data))

print("\nAI model trained using real system data!")
print("=" * 45)

# Step 3: Monitor live system metrics
try:
    while True:
        cpu = psutil.cpu_percent(interval=1)
        memory = psutil.virtual_memory().percent

        prediction = model.predict([[cpu, memory]])

        print(f"\nTime: {datetime.now().strftime('%H:%M:%S')}")
        print(f"CPU Usage: {cpu}%")
        print(f"Memory Usage: {memory}%")

        if prediction[0] == -1:
            print("AI ALERT: Anomaly detected!")
        else:
            print("AI STATUS: Normal system behaviour.")

        time.sleep(2)

except KeyboardInterrupt:
    print("\nAI monitoring stopped safely.")
