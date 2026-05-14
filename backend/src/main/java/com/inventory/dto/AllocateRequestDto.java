package com.inventory.dto;

public class AllocateRequestDto {
    private Long requestId;
    private Integer quantity;

    public Long getRequestId() { return requestId; }
    public void setRequestId(Long requestId) { this.requestId = requestId; }
    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }
}
