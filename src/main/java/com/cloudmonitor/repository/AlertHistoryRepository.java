package com.cloudmonitor.repository;

import com.cloudmonitor.entity.AlertHistoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface AlertHistoryRepository extends JpaRepository<AlertHistoryEntity, Long> {

    /**
     * 根据状态查询告警历史
     */
    List<AlertHistoryEntity> findByStatus(String status);

    /**
     * 根据状态查询告警历史（按创建时间降序）
     */
    List<AlertHistoryEntity> findByStatusOrderByCreatedTimeDesc(String status);

    /**
     * 根据告警配置ID和状态查询
     */
    boolean existsByAlertConfigIdAndStatus(Long alertConfigId, String status);

    /**
     * 根据告警配置ID查询告警历史
     */
    List<AlertHistoryEntity> findByAlertConfigId(Long alertConfigId);

    /**
     * 根据告警级别查询告警历史
     */
    List<AlertHistoryEntity> findByAlertLevel(String alertLevel);

    /**
     * 根据告警级别和状态查询告警历史
     */
    List<AlertHistoryEntity> findByAlertLevelAndStatus(String alertLevel, String status);

    /**
     * 根据指标类型查询告警历史
     */
    List<AlertHistoryEntity> findByMetricType(String metricType);

    /**
     * 根据指标类型和状态查询告警历史
     */
    List<AlertHistoryEntity> findByMetricTypeAndStatus(String metricType, String status);

    /**
     * 根据时间范围查询告警历史
     */
    @Query("SELECT ah FROM AlertHistoryEntity ah WHERE ah.createdTime BETWEEN :startTime AND :endTime ORDER BY ah.createdTime DESC")
    List<AlertHistoryEntity> findByTimeRange(@Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);

    /**
     * 根据时间范围和状态查询告警历史
     */
    @Query("SELECT ah FROM AlertHistoryEntity ah WHERE ah.createdTime BETWEEN :startTime AND :endTime AND ah.status = :status ORDER BY ah.createdTime DESC")
    List<AlertHistoryEntity> findByTimeRangeAndStatus(@Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime, @Param("status") String status);

    /**
     * 统计指定状态的告警数量
     */
    long countByStatus(String status);

    /**
     * 统计指定告警级别的告警数量
     */
    long countByAlertLevel(String alertLevel);

    /**
     * 统计指定指标类型的告警数量
     */
    long countByMetricType(String metricType);

    /**
     * 根据状态查询最新的告警
     */
    @Query("SELECT ah FROM AlertHistoryEntity ah WHERE ah.status = :status ORDER BY ah.createdTime DESC")
    List<AlertHistoryEntity> findLatestByStatus(@Param("status") String status);

    /**
     * 查询指定时间范围内的告警统计
     */
    @Query("SELECT COUNT(ah) FROM AlertHistoryEntity ah WHERE ah.createdTime BETWEEN :startTime AND :endTime")
    long countByTimeRange(@Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);

    /**
     * 删除指定时间之前的数据
     */
    void deleteByCreatedTimeBefore(LocalDateTime timestamp);

    /**
     * 查询活跃告警数量
     */
    @Query("SELECT COUNT(ah) FROM AlertHistoryEntity ah WHERE ah.status = 'ACTIVE'")
    long countActiveAlerts();

    /**
     * 查询今日告警数量
     */
    @Query("SELECT COUNT(ah) FROM AlertHistoryEntity ah WHERE DATE(ah.createdTime) = CURRENT_DATE")
    long countTodayAlerts();

    /**
     * 查询本周告警数量
     */
    @Query("SELECT COUNT(ah) FROM AlertHistoryEntity ah WHERE YEARWEEK(ah.createdTime) = YEARWEEK(CURRENT_DATE)")
    long countThisWeekAlerts();

    /**
     * 查询本月告警数量
     */
    @Query("SELECT COUNT(ah) FROM AlertHistoryEntity ah WHERE YEAR(ah.createdTime) = YEAR(CURRENT_DATE) AND MONTH(ah.createdTime) = MONTH(CURRENT_DATE)")
    long countThisMonthAlerts();
}