package com.gocart.service;

import com.gocart.dto.*;

import com.gocart.exception.*;
import com.gocart.model.Product;
import com.gocart.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    

    public List<ProductResponse> getAllProducts() {
        return productRepository.findByActiveTrue().stream()
                .map(this::toResponse).toList();
    }

    public ProductResponse getById(Long id) {
        return toResponse(findById(id));
    }

    public ProductResponse getByBarcode(String barcode) {
        Product p = productRepository.findByBarcode(barcode)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with barcode: " + barcode));
        return toResponse(p);
    }

    @Transactional
    public ProductResponse createProduct(ProductRequest request) {
        if (productRepository.existsByBarcode(request.getBarcode())) {
            throw new BadRequestException("Barcode already exists: " + request.getBarcode());
        }
        Product product = Product.builder()
                .name(request.getName()).barcode(request.getBarcode())
                .price(request.getPrice()).weight(request.getWeight())
                .stock(request.getStock()).imageUrl(request.getImageUrl())
                .category(request.getCategory()).description(request.getDescription())
                .lowStockThreshold(request.getLowStockThreshold() != null ? request.getLowStockThreshold() : 10)
                .build();
        return toResponse(productRepository.save(product));
    }

    @Transactional
    public ProductResponse updateProduct(Long id, ProductRequest request) {
        Product product = findById(id);
        if (!product.getBarcode().equals(request.getBarcode()) &&
                productRepository.existsByBarcode(request.getBarcode())) {
            throw new BadRequestException("Barcode already used by another product.");
        }
        product.setName(request.getName());
        product.setBarcode(request.getBarcode());
        product.setPrice(request.getPrice());
        product.setWeight(request.getWeight());
        product.setStock(request.getStock());
        product.setImageUrl(request.getImageUrl());
        product.setCategory(request.getCategory());
        product.setDescription(request.getDescription());
        if (request.getLowStockThreshold() != null) product.setLowStockThreshold(request.getLowStockThreshold());
        return toResponse(productRepository.save(product));
    }

    @Transactional
    public void deleteProduct(Long id) {
        Product product = findById(id);
        product.setActive(false);
        productRepository.save(product);
    }

    public List<ProductResponse> getLowStockProducts() {
        return productRepository.findLowStockProducts().stream().map(this::toResponse).toList();
    }

    private Product findById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));
    }

    public ProductResponse toResponse(Product p) {
        return ProductResponse.builder()
                .id(p.getId()).name(p.getName()).barcode(p.getBarcode())
                .price(p.getPrice()).weight(p.getWeight()).stock(p.getStock())
                .imageUrl(p.getImageUrl()).category(p.getCategory())
                .description(p.getDescription()).active(p.isActive())
                .lowStock(p.getStock() <= p.getLowStockThreshold())
                .createdAt(p.getCreatedAt()).updatedAt(p.getUpdatedAt())
                .build();
    }
}
