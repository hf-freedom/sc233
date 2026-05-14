package com.inventory.entity;

import java.time.LocalDateTime;

public class ReplenishmentRequest {
    private Long id;
    private String requestNo;
    private Long storeId;
    private String storeName;
    private Long productId;
    private String productName;
    private Integer requestQuantity;
    private Integer allocatedQuantity;
    private Integer receivedQuantity;
    private String status;
    private LocalDateTime requestTime;
    private LocalDateTime allocateTime;
    private LocalDateTime receiveTime;
    private String remark;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getRequestNo() { return requestNo; }
    public void setRequestNo(String requestNo) { this.requestNo = requestNo; }
    public Long getStoreId() { return storeId; }
    public void setStoreId(Long storeId) { this.storeId = storeId; }
    public String getStoreName() { return storeName; }
    public void setStoreName(String storeName) { this.storeName = storeName; }
    public Long getProductId() { return productId; }
    public void setProductId(Long productId) { this.productId = productId; }
    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }
    public Integer getRequestQuantity() { return requestQuantity; }
    public void setRequestQuantity(Integer requestQuantity) { this.requestQuantity = requestQuantity; }
    public Integer getAllocatedQuantity() { return allocatedQuantity; }
    public void setAllocatedQuantity(Integer allocatedQuantity) { this.allocatedQuantity = allocatedQuantity; }
    public Integer getReceivedQuantity() { return receivedQuantity; }
    public void setReceivedQuantity(Integer receivedQuantity) { this.receivedQuantity = receivedQuantity; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDateTime getRequestTime() { return requestTime; }
    public void setRequestTime(LocalDateTime requestTime) { this.requestTime = requestTime; }
    public LocalDateTime getAllocateTime() { return allocateTime; }
    public void setAllocateTime(LocalDateTime allocateTime) { this.allocateTime = allocateTime; }
    public LocalDateTime getReceiveTime() { return receiveTime; }
    public void setReceiveTime(LocalDateTime receiveTime) { this.receiveTime = receiveTime; }
    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }
}
