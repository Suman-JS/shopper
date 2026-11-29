package com.sumanjs.shopper;

import java.lang.management.ManagementFactory;
import java.sql.Connection;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

import javax.sql.DataSource;

import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import com.zaxxer.hikari.HikariDataSource;
import com.zaxxer.hikari.HikariPoolMXBean;

import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@Tag(name = "Health")
public class HomeController {

  private final DataSource dataSource;
  private final StringRedisTemplate redisTemplate;
  private final Instant startedAt = Instant.now();

  public HomeController(DataSource dataSource, StringRedisTemplate redisTemplate) {
    this.dataSource = dataSource;
    this.redisTemplate = redisTemplate;
  }

  @GetMapping("/health-check")
  public ResponseEntity<Map<String, Object>> healthCheck() {
    boolean databaseUp = checkDatabase();
    boolean redisUp = checkRedis();

    Map<String, Object> dependencies = new LinkedHashMap<>();
    dependencies.put("postgresql", Map.of("status", databaseUp ? "UP" : "DOWN"));
    dependencies.put("dragonfly", Map.of("status", redisUp ? "UP" : "DOWN"));

    Map<String, Object> response = new LinkedHashMap<>();
    response.put("status", databaseUp && redisUp ? "UP" : "DOWN");
    response.put("timestamp", Instant.now());
    response.put("uptimeMs", ManagementFactory.getRuntimeMXBean().getUptime());
    response.put("startedAt", startedAt);
    response.put("dependencies", dependencies);
    response.put("jvm", jvmMetrics());
    response.put("databasePool", hikariMetrics());

    HttpStatus status = databaseUp && redisUp ? HttpStatus.OK : HttpStatus.SERVICE_UNAVAILABLE;
    return ResponseEntity.status(status).body(response);
  }

  private boolean checkDatabase() {
    try (Connection connection = dataSource.getConnection()) {
      return connection.isValid(2);
    } catch (Exception exception) {
      return false;
    }
  }

  private boolean checkRedis() {
    try {
      String pong = redisTemplate.execute((RedisCallback<String>) connection -> connection.ping());
      return "PONG".equalsIgnoreCase(pong);
    } catch (Exception exception) {
      return false;
    }
  }

  private Map<String, Object> hikariMetrics() {
    Map<String, Object> metrics = new LinkedHashMap<>();
    if (dataSource instanceof HikariDataSource hikariDataSource) {
      HikariPoolMXBean pool = hikariDataSource.getHikariPoolMXBean();
      if (pool != null) {
        metrics.put("activeConnections", pool.getActiveConnections());
        metrics.put("idleConnections", pool.getIdleConnections());
        metrics.put("totalConnections", pool.getTotalConnections());
        metrics.put("threadsAwaitingConnection", pool.getThreadsAwaitingConnection());
      }
      metrics.put("maximumPoolSize", hikariDataSource.getMaximumPoolSize());
      metrics.put("minimumIdle", hikariDataSource.getMinimumIdle());
    }
    return metrics;
  }

  private Map<String, Object> jvmMetrics() {
    Runtime runtime = Runtime.getRuntime();
    Map<String, Object> metrics = new LinkedHashMap<>();
    metrics.put("availableProcessors", runtime.availableProcessors());
    metrics.put("heapUsedBytes", ManagementFactory.getMemoryMXBean().getHeapMemoryUsage().getUsed());
    metrics.put("heapCommittedBytes", ManagementFactory.getMemoryMXBean().getHeapMemoryUsage().getCommitted());
    metrics.put("heapMaxBytes", ManagementFactory.getMemoryMXBean().getHeapMemoryUsage().getMax());
    metrics.put("nonHeapUsedBytes", ManagementFactory.getMemoryMXBean().getNonHeapMemoryUsage().getUsed());

    java.lang.management.OperatingSystemMXBean os = ManagementFactory.getOperatingSystemMXBean();
    if (os instanceof com.sun.management.OperatingSystemMXBean extendedOs) {
      double processCpuLoad = extendedOs.getProcessCpuLoad();
      double systemCpuLoad = extendedOs.getCpuLoad();
      metrics.put("processCpuLoad", processCpuLoad < 0 ? null : processCpuLoad);
      metrics.put("systemCpuLoad", systemCpuLoad < 0 ? null : systemCpuLoad);
    }
    return metrics;
  }
}
