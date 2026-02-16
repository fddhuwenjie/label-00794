package com.taxi.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

/**
 * 高德地图实时路况服务
 * 
 * 功能说明：
 * - 调用高德地图Web服务API获取实时路况信息
 * - 用于智能派单时考虑道路拥堵情况
 * 
 * 配置说明：
 * - amap.api-key: 高德Web服务API Key（在application.yml中配置）
 * - amap.traffic-enabled: 是否启用实时路况功能（默认false）
 * 
 * 申请API Key：
 * 1. 访问 https://lbs.amap.com/
 * 2. 注册/登录 → 控制台 → 应用管理 → 创建应用
 * 3. 添加Key，服务平台选择"Web服务"
 * 4. 将Key配置到 AMAP_API_KEY 环境变量或 application.yml
 * 
 * API文档：https://lbs.amap.com/api/webservice/guide/api/trafficstatus
 */
@Service
public class AMapTrafficService {
    
    private static final Logger log = LoggerFactory.getLogger(AMapTrafficService.class);
    
    // 高德路况API地址
    private static final String TRAFFIC_STATUS_URL = "https://restapi.amap.com/v3/traffic/status/rectangle";
    
    @Value("${amap.api-key:}")
    private String apiKey;
    
    @Value("${amap.traffic-enabled:false}")
    private boolean trafficEnabled;
    
    private final RestTemplate restTemplate = new RestTemplate();
    
    /**
     * 检查实时路况功能是否可用
     */
    public boolean isTrafficEnabled() {
        return trafficEnabled && apiKey != null && !apiKey.isEmpty();
    }
    
    /**
     * 获取指定区域的路况拥堵系数
     * 
     * @param lng 经度
     * @param lat 纬度
     * @param radiusKm 半径（公里）
     * @return 拥堵系数 (1.0=畅通, 1.5=缓行, 2.0=拥堵, 3.0=严重拥堵)
     *         如果功能未启用或调用失败，返回1.0（默认畅通）
     */
    public double getTrafficCongestionFactor(double lng, double lat, double radiusKm) {
        // 如果未启用实时路况功能，返回默认值
        if (!isTrafficEnabled()) {
            log.debug("实时路况功能未启用，使用默认拥堵系数1.0");
            return 1.0;
        }
        
        try {
            // 计算矩形区域边界
            double offset = radiusKm / 111.0; // 约111km对应1度
            double minLng = lng - offset;
            double minLat = lat - offset;
            double maxLng = lng + offset;
            double maxLat = lat + offset;
            
            // 构建请求URL
            String rectangle = String.format("%.6f,%.6f;%.6f,%.6f", minLng, minLat, maxLng, maxLat);
            String url = String.format("%s?key=%s&rectangle=%s&extensions=base", 
                    TRAFFIC_STATUS_URL, apiKey, rectangle);
            
            log.debug("调用高德路况API: {}", url.replace(apiKey, "***"));
            
            // 调用API
            @SuppressWarnings("unchecked")
            Map<String, Object> response = restTemplate.getForObject(url, Map.class);
            
            if (response != null && "1".equals(response.get("status"))) {
                @SuppressWarnings("unchecked")
                Map<String, Object> trafficInfo = (Map<String, Object>) response.get("trafficinfo");
                if (trafficInfo != null) {
                    // 获取拥堵评价 (0:未知, 1:畅通, 2:缓行, 3:拥堵, 4:严重拥堵)
                    Object evaluationObj = trafficInfo.get("evaluation");
                    if (evaluationObj != null) {
                        @SuppressWarnings("unchecked")
                        Map<String, Object> evaluation = (Map<String, Object>) evaluationObj;
                        String status = String.valueOf(evaluation.get("status"));
                        
                        // 转换为拥堵系数
                        double factor = convertStatusToFactor(status);
                        log.debug("路况状态: {}, 拥堵系数: {}", status, factor);
                        return factor;
                    }
                }
            }
            
            log.warn("高德路况API返回异常: {}", response);
            return 1.0;
            
        } catch (Exception e) {
            log.error("调用高德路况API失败: {}", e.getMessage());
            return 1.0; // 失败时返回默认值
        }
    }
    
    /**
     * 获取两点之间的路况拥堵系数
     * 
     * @param startLng 起点经度
     * @param startLat 起点纬度
     * @param endLng 终点经度
     * @param endLat 终点纬度
     * @return 平均拥堵系数
     */
    public double getRouteCongestionFactor(double startLng, double startLat, double endLng, double endLat) {
        if (!isTrafficEnabled()) {
            return 1.0;
        }
        
        // 简化实现：取起点和终点的平均拥堵系数
        double startFactor = getTrafficCongestionFactor(startLng, startLat, 1.0);
        double endFactor = getTrafficCongestionFactor(endLng, endLat, 1.0);
        
        return (startFactor + endFactor) / 2.0;
    }
    
    /**
     * 将高德路况状态转换为拥堵系数
     * 
     * @param status 高德路况状态 (1:畅通, 2:缓行, 3:拥堵, 4:严重拥堵)
     * @return 拥堵系数
     */
    private double convertStatusToFactor(String status) {
        switch (status) {
            case "1": return 1.0;   // 畅通
            case "2": return 1.5;   // 缓行
            case "3": return 2.0;   // 拥堵
            case "4": return 3.0;   // 严重拥堵
            default:  return 1.0;   // 未知状态默认畅通
        }
    }
}
