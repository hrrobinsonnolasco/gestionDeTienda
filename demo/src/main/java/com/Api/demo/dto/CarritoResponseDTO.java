package com.Api.demo.dto;

import java.math.BigDecimal;
import java.util.List;

public class CarritoResponseDTO {

    private List<CarritoLineaResponseDTO> items;
    private Integer totalItems;
    private BigDecimal total;

    public CarritoResponseDTO() {}

    public CarritoResponseDTO(List<CarritoLineaResponseDTO> items, Integer totalItems, BigDecimal total) {
        this.items = items;
        this.totalItems = totalItems;
        this.total = total;
    }

    public List<CarritoLineaResponseDTO> getItems() { return items; }
    public void setItems(List<CarritoLineaResponseDTO> items) { this.items = items; }
    public Integer getTotalItems() { return totalItems; }
    public void setTotalItems(Integer totalItems) { this.totalItems = totalItems; }
    public BigDecimal getTotal() { return total; }
    public void setTotal(BigDecimal total) { this.total = total; }
}