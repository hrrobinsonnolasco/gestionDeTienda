package com.Api.demo.dto;

import java.math.BigDecimal;

public class CarritoLineaResponseDTO {

    private Long id;
    private Long productoId;
    private String productoNombre;
    private String imagenUrl;
    private BigDecimal precioUnitario;
    private Integer cantidad;
    private BigDecimal subtotal;
    private Integer stockDisponible;

    public CarritoLineaResponseDTO() {}

    public CarritoLineaResponseDTO(Long id, Long productoId, String productoNombre, String imagenUrl,
                                   BigDecimal precioUnitario, Integer cantidad, BigDecimal subtotal,
                                   Integer stockDisponible) {
        this.id = id;
        this.productoId = productoId;
        this.productoNombre = productoNombre;
        this.imagenUrl = imagenUrl;
        this.precioUnitario = precioUnitario;
        this.cantidad = cantidad;
        this.subtotal = subtotal;
        this.stockDisponible = stockDisponible;
    }

    // getters y setters de todos los campos
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getProductoId() { return productoId; }
    public void setProductoId(Long productoId) { this.productoId = productoId; }
    public String getProductoNombre() { return productoNombre; }
    public void setProductoNombre(String productoNombre) { this.productoNombre = productoNombre; }
    public String getImagenUrl() { return imagenUrl; }
    public void setImagenUrl(String imagenUrl) { this.imagenUrl = imagenUrl; }
    public BigDecimal getPrecioUnitario() { return precioUnitario; }
    public void setPrecioUnitario(BigDecimal precioUnitario) { this.precioUnitario = precioUnitario; }
    public Integer getCantidad() { return cantidad; }
    public void setCantidad(Integer cantidad) { this.cantidad = cantidad; }
    public BigDecimal getSubtotal() { return subtotal; }
    public void setSubtotal(BigDecimal subtotal) { this.subtotal = subtotal; }
    public Integer getStockDisponible() { return stockDisponible; }
    public void setStockDisponible(Integer stockDisponible) { this.stockDisponible = stockDisponible; }
}