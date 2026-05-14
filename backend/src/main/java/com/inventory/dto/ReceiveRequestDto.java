package com.inventory.dto;

public class ReceiveRequestDto {
    private Long inTransitId;
    private Integer quantity;

    public Long getInTransitId() { return inTransitId; }
    public void setInTransitId(Long inTransitId) { this.inTransitId = inTransitId; }
    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }
}
