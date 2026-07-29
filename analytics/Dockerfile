FROM python:3.13-slim
WORKDIR /app
COPY analytics/requirements.txt /app/analytics/requirements.txt
RUN pip install --no-cache-dir -r /app/analytics/requirements.txt
COPY analytics /app/analytics
ENTRYPOINT ["python", "-m", "analytics.main"]
