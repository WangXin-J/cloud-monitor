package com.cloudmonitor.repository;

import com.cloudmonitor.entity.AlertConfigEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AlertConfigRepository extends JpaRepository<AlertConfigEntity, Long> {

    /**
     * 根据指标类型查询启用的告警配置
     */
    List<AlertConfigEntity> findByMetricTypeAndEnabledTrue(String metricType);

    /**
     * 查询所有启用的告警配置
     */
    List<AlertConfigEntity> findByEnabledTrue();

    /**
     * 根据指标类型查询告警配置
     */
    List<AlertConfigEntity> findByMetricType(String metricType);

    /**
     * 根据告警级别查询启用的告警配置
     */
    @Query("SELECT a FROM AlertConfigEntity a WHERE a.alertLevel = :alertLevel AND a.enabled = true")
    List<AlertConfigEntity> findByAlertLevelAndEnabled(String alertLevel);

    /**
     * 检查指定指标类型是否已存在告警配置
     */
    boolean existsByMetricType(String metricType);

    /**
     * 根据ID查询启用的告警配置
     */
    Optional<AlertConfigEntity> findByIdAndEnabledTrue(Long id);

    /**
     * 统计启用的告警配置数量
     */
    long countByEnabledTrue();

    /**
     * 统计指定指标类型的告警配置数量
     */
    long countByMetricType(String metricType);
}