# Đo hiệu năng cục bộ (Local Performance)

- **Trạng thái**: **CHƯA XÁC NHẬN** (trong lần kiểm tra `docker compose up -d --build`, `postgres` và `redis` đã `healthy`, nhưng `backend` chưa kịp mở port `18080` trong thời gian chờ nên chưa chạy được 200 lần gọi `/api/v1/trips`).
- **Cách lặp lại khi backend đang chạy**:
```powershell
$times = 1..200 | ForEach-Object {
  (Measure-Command { Invoke-WebRequest -Uri "http://localhost:18080/api/v1/trips?page=0&size=10" -UseBasicParsing }).TotalMilliseconds
} | Sort-Object
$avg = ($times | Measure-Object -Average).Average
$p95 = $times[[int]($times.Count * 0.95)]
Write-Output "Avg: $([math]::Round($avg,2)) ms, p95: $([math]::Round($p95,2)) ms"
```

