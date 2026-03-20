package com.cloudmonitor.repository;

import com.cloudmonitor.entity.DiskMetricsEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface DiskMetricsRepository extends JpaRepository<DiskMetricsEntity, Long> {

    /**
     * 根据时间范围查询磁盘指标
     */
    List<DiskMetricsEntity> findByTimestampBetween(LocalDateTime startTime, LocalDateTime endTime);

    /**
     * 查询最新的磁盘指标
     */
    DiskMetricsEntity findFirstByOrderByTimestampDesc();

    /**
     * 根据挂载点查询最新的磁盘指标
     */
    DiskMetricsEntity findFirstByMountPointOrderByTimestampDesc(String mountPoint);

    /**
     * 查询指定挂载点的磁盘使用历史
     */
    @Query("SELECT d FROM DiskMetricsEntity d WHERE d.mountPoint = :mountPoint AND d.timestamp BETWEEN :startTime AND :endTime ORDER BY d.timestamp ASC")
    List<DiskMetricsEntity> findByMountPointAndTimeRange(@Param("mountPoint") String mountPoint,
                                                         @Param("startTime") LocalDateTime startTime,
                                                         @Param("endTime") LocalDateTime endTime);

    /**
     * 查询所有不同的挂载点
     */
    @Query("SELECT DISTINCT d.mountPoint FROM DiskMetricsEntity d")
    List<String> findDistinctMountPoints();

    /**
     * 查询指定时间范围内磁盘使用率最高的记录
     */
    @Query("SELECT d FROM DiskMetricsEntity d WHERE d.timestamp BETWEEN :startTime AND :endTime AND d.usage = (SELECT MAX(d2.usage) FROM DiskMetricsEntity d2 WHERE d2.mountPoint = d.mountPoint AND d2.timestamp BETWEEN :startTime AND :endTime)")
    List<DiskMetricsEntity> findMaxUsageByTimeRange(@Param("startTime") LocalDateTime startTime,
                                                   @Param("endTime") LocalDateTime endTime);

    /**
     * 删除指定时间之前的数据
     */
    void deleteByTimestampBefore(LocalDateTime timestamp);
}