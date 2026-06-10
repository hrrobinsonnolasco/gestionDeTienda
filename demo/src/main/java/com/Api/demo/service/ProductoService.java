package com.Api.demo.service;

import com.Api.demo.dto.ProductoRequestDTO;
import com.Api.demo.dto.ProductoResponseDTO;
import com.Api.demo.exception.ResourceNotFoundException;
import com.Api.demo.model.Categoria;
import com.Api.demo.model.Producto;
import com.Api.demo.repository.CategoriaRepository;
import com.Api.demo.repository.ProductoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class ProductoService {

    private final ProductoRepository productoRepository;
    private final CategoriaRepository categoriaRepository;

    public ProductoService(ProductoRepository productoRepository,
                           CategoriaRepository categoriaRepository) {
        this.productoRepository = productoRepository;
        this.categoriaRepository = categoriaRepository;
    }

    @Transactional(readOnly = true)
    public List<ProductoResponseDTO> findAll() {
        return productoRepository.findAll().stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public ProductoResponseDTO findById(Long id) {
        Producto p = productoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Producto", "id", id));
        return toResponseDTO(p);
    }

    @Transactional(readOnly = true)
    public List<ProductoResponseDTO> findByCategoriaId(Long categoriaId) {
        return productoRepository.findByCategoria_Id(categoriaId).stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }

    public ProductoResponseDTO create(ProductoRequestDTO request) {
        Categoria categoria = obtenerCategoria(request.getCategoriaId());
        validarSkuUnicoParaCrear(request.getSku());

        Producto producto = toEntity(request, categoria);
        if (producto.getActivo() == null) {
            producto.setActivo(true);
        }

        return toResponseDTO(productoRepository.save(producto));
    }

    public ProductoResponseDTO update(Long id, ProductoRequestDTO request) {
        Producto existente = productoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Producto", "id", id));

        Categoria categoria = obtenerCategoria(request.getCategoriaId());
        validarSkuUnicoParaActualizar(request.getSku(), id);

        existente.setCategoria(categoria);
        existente.setNombre(request.getNombre());
        existente.setDescripcion(request.getDescripcion());
        existente.setPrecio(request.getPrecio());
        existente.setStock(request.getStock());
        existente.setSku(request.getSku());
        existente.setImagenUrl(request.getImagenUrl());
        if (request.getActivo() != null) {
            existente.setActivo(request.getActivo());
        }

        return toResponseDTO(productoRepository.save(existente));
    }

    public void deactivate(Long id) {
        Producto producto = productoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Producto", "id", id));
        producto.setActivo(false);
        productoRepository.save(producto);
    }

    public void activate(Long id) {
        Producto producto = productoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Producto", "id", id));
        producto.setActivo(true);
        productoRepository.save(producto);
    }

    public void delete(Long id) {
        if (!productoRepository.existsById(id)) {
            throw new ResourceNotFoundException("Producto", "id", id);
        }
        productoRepository.deleteById(id);
    }

    private Categoria obtenerCategoria(Long categoriaId) {
        return categoriaRepository.findById(categoriaId)
                .orElseThrow(() -> new ResourceNotFoundException("Categoria", "id", categoriaId));
    }

    private void validarSkuUnicoParaCrear(String sku) {
        if (sku != null && !sku.isBlank() && productoRepository.existsBySku(sku)) {
            throw new RuntimeException("Ya existe un producto con el SKU: " + sku);
        }
    }

    private void validarSkuUnicoParaActualizar(String sku, Long id) {
        if (sku != null && !sku.isBlank() && productoRepository.existsBySkuAndIdNot(sku, id)) {
            throw new RuntimeException("Ya existe otro producto con el SKU: " + sku);
        }
    }

    private Producto toEntity(ProductoRequestDTO request, Categoria categoria) {
        Producto producto = new Producto();
        producto.setCategoria(categoria);
        producto.setNombre(request.getNombre());
        producto.setDescripcion(request.getDescripcion());
        producto.setPrecio(request.getPrecio());
        producto.setStock(request.getStock());
        producto.setSku(request.getSku());
        producto.setImagenUrl(request.getImagenUrl());
        producto.setActivo(request.getActivo());
        return producto;
    }

    private ProductoResponseDTO toResponseDTO(Producto p) {
        ProductoResponseDTO dto = new ProductoResponseDTO();
        dto.setId(p.getId());
        dto.setCategoriaId(p.getCategoria().getId());
        dto.setCategoriaNombre(p.getCategoria().getNombre());
        dto.setNombre(p.getNombre());
        dto.setDescripcion(p.getDescripcion());
        dto.setPrecio(p.getPrecio());
        dto.setStock(p.getStock());
        dto.setSku(p.getSku());
        dto.setImagenUrl(p.getImagenUrl());
        dto.setActivo(p.getActivo());
        dto.setFechaCreacion(p.getFechaCreacion());
        return dto;
    }
}