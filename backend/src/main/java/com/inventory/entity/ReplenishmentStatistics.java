package com.inventory.entity;

public class ReplenishmentStatistics {
    private Long storeId;
    private String storeName;
    private Long productId;
    private String productName;
    private Integer outOfStockCount;
    private Double avgReplenishmentCycle;
    private Double turnoverRate;
    private Integer totalSales;
    private Integer totalReplenishment;

    public Long getStoreId() { return storeId; }
    public void setStoreId(Long storeId) { this.storeId = storeId; }
    public String getStoreName() { return storeName; }
    public void setStoreName(String storeName) { this.storeName = storeName; }
    public Long getProductId() { return productId; }
    public void setProductId(Long productId) { this.productId = productId; }
    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }
    public Integer getOutOfStockCount() { return outOfStockCount; }
    public void setOutOfStockCount(Integer outOfStockCount) { this.outOfStockCount = outOfStockCount; }
    public Double getAvgReplenishmentCycle() { return avgReplenishmentCycle; }
    public void setAvgReplenishmentCycle(Double avgReplenishmentCycle) { this.avgReplenishmentCycle = avgReplenishmentCycle; }
    public Double getTurnoverRate() { return turnoverRate; }
    public void setTurnoverRate(Double turnoverRate) { this.turnoverRate = turnoverRate; }
    public Integer getTotalSales() { return totalSales; }
    public void setTotalSales(Integer totalSales) { this.totalSales = totalSales; }
    public Integer getTotalReplenishment() { return totalReplenishment; }
    public void setTotalReplenishment(Integer totalReplenishment) { this.totalReplenishment = totalReplenishment; }
}
