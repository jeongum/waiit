# Root Dockerfile (optional)
# This file is intentionally minimal. The project contains service-level Dockerfiles
# Use `docker-compose up --build` at the repository root to build and run all services.

FROM alpine:3.18
CMD ["/bin/sh", "-c", "echo 'Use docker-compose up --build from project root' && sleep infinity"]
