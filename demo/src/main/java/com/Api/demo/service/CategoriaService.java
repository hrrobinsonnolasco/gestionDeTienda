package com.Api.demo.service;

import com.Api.demo.dto.CategoriaRequestDTO;
import com.Api.demo.dto.CategoriaResponseDTO;
import com.Api.demo.exception.ResourceNotFoundException;
import com.Api.demo.model.Categoria;
import com.Api.demo.repository.CategoriaRepository;
import com.Api.demo.repository.ProductoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;
    private final ProductoRepository productoRepository;

    public CategoriaService(CategoriaRepository categoriaRepository,
                            ProductoRepository productoRepository) {
        this.categoriaRepository = categoriaRepository;
        this.productoRepository = productoRepository;
    }

    @Transactional(readOnly = true)
    public List<CategoriaResponseDTO> findAll() {
        return categoriaRepository.findAll().stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public CategoriaResponseDTO findById(Long id) {
        Categoria c = categoriaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Categoria", "id", id));
        return toResponseDTO(c);
    }

    public CategoriaResponseDTO create(CategoriaRequestDTO request) {
        if (categoriaRepository.existsByNombre(request.getNombre())) {
            throw new RuntimeException("Ya existe una categoría con el nombre: " + request.getNombre());
        }

        Categoria categoria = toEntity(request);
        if (categoria.getActivo() == null) {
            categoria.setActivo(true);
        }

        return toResponseDTO(categoriaRepository.save(categoria));
    }

    public CategoriaResponseDTO update(Long id, CategoriaRequestDTO request) {
        Categoria existente = categoriaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Categoria", "id", id));

        if (categoriaRepository.existsByNombreAndIdNot(request.getNombre(), id)) {
            throw new RuntimeException("Ya existe otra categoría con el nombre: " + request.getNombre());
        }

        existente.setNombre(request.getNombre());
        existente.setDescripcion(request.getDescripcion());
        if (request.getActivo() != null) {
            existente.setActivo(request.getActivo());
        }

        return toResponseDTO(categoriaRepository.save(existente));
    }

    public void deactivate(Long id) {
        Categoria categoria = categoriaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Categoria", "id", id));
        categoria.setActivo(false);
        categoriaRepository.save(categoria);
    }

    public void activate(Long id) {
        Categoria categoria = categoriaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Categoria", "id", id));
        categoria.setActivo(true);
        categoriaRepository.save(categoria);
    }

    public void delete(Long id) {
        if (!categoriaRepository.existsById(id)) {
            throw new ResourceNotFoundException("Categoria", "id", id);
        }

        if (productoRepository.countByCategoria_Id(id) > 0) {
            throw new RuntimeException("No se puede eliminar: la categoría tiene productos asociados");
        }

        categoriaRepository.deleteById(id);
    }

    private Categoria toEntity(CategoriaRequestDTO request) {
        Categoria categoria = new Categoria();
        categoria.setNombre(request.getNombre());
        categoria.setDescripcion(request.getDescripcion());
        categoria.setActivo(request.getActivo());
        return categoria;
    }

    private CategoriaResponseDTO toResponseDTO(Categoria c) {
        return new CategoriaResponseDTO(c.getId(), c.getNombre(), c.getDescripcion(), c.getActivo());
    }
}