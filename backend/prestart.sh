#!/bin/bash

# Run migrations
echo "Running database migrations..."
alembic upgrade head

# Start Gunicorn with Uvicorn workers for production
# Railway provides the PORT environment variable
echo "Starting application on port $PORT..."
exec gunicorn main:app \
    --workers 4 \
    --worker-class uvicorn.workers.UvicornWorker \
    --bind 0.0.0.0:$PORT \
    --access-logformat '%(h)s %(l)s %(u)s %(t)s "%(r)s" %(s)s %(b)s "%(f)s" "%(a)s" %(L)s' \
    --access-logfile -
