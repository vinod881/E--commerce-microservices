@echo off
set "PATH=C:\Program Files\Docker\Docker\resources\bin;C:\Program Files\Docker\Docker;%PATH%"

echo ========================================================
echo Starting Ecommerce Microservices via Docker Compose...
echo ========================================================

docker compose up --build -d

echo.
echo ========================================================
echo Microservices & Database Containers:
echo ========================================================
docker ps
echo.
pause
