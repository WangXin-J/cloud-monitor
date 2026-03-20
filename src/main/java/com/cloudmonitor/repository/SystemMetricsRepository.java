package com.cloudmonitor.repository;

import com.cloudmonitor.entity.SystemMetricsEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface SystemMetricsRepository extends JpaRepository<SystemMetricsEntity, Long> {

    /**
     * 根据时间范围查询系统指标
     */
    List<SystemMetricsEntity> findByTimestampBetween(LocalDateTime startTime, LocalDateTime endTime);

    /**
     * 查询最新的系统指标
     */
    SystemMetricsEntity findFirstByOrderByTimestampDesc();

    /**
     * 查询最近N条记录
     */
    List<SystemMetricsEntity> findTop100ByOrderByTimestampDesc();

    /**
     * 根据时间范围查询，按时间升序排列
     */
    @Query("SELECT s FROM SystemMetricsEntity s WHERE s.timestamp BETWEEN :startTime AND :endTime ORDER BY s.timestamp ASC")
    List<SystemMetricsEntity> findByTimeRangeOrderByTimestampAsc(@Param("startTime") LocalDateTime startTime, 
                                                                 @Param("endTime") LocalDateTime endTime);

    /**
     * 查询指定时间范围内的平均CPU使用率
     */
    @Query("SELECT AVG(s.cpuUsage) FROM SystemMetricsEntity s WHERE s.timestamp BETWEEN :startTime AND :endTime")
    Double findAverageCpuUsage(@Param("startTime") LocalDateTime startTime, 
                              @Param("endTime") LocalDateTime endTime);

    /**
     * 查询指定时间范围内的平均内存使用率
     */
    @Query("SELECT AVG(s.memoryUsage) FROM SystemMetricsEntity s WHERE s.timestamp BETWEEN :startTime AND :endTime")
    Double findAverageMemoryUsage(@Param("startTime") LocalDateTime startTime, 
                                 @Param("endTime") LocalDateTime endTime);

    /**
     * 删除指定时间之前的数据
     */
    void deleteByTimestampBefore(LocalDateTime timestamp);

    /**
     * 统计指定时间范围内的记录数量
     */
    long countByTimestampBetween(LocalDateTime startTime, LocalDateTime endTime);
}