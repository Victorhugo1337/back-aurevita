package com.aurevita.api.modules.product.controller;

import com.aurevita.api.common.dto.ApiResponse;
import com.aurevita.api.common.dto.PageResponse;
import com.aurevita.api.modules.product.dto.*;
import com.aurevita.api.modules.product.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/products")
@RequiredArgsConstructor
@Tag(name = "Produtos")
@SecurityRequirement(name = "bearerAuth")
public class ProductController {

    private final ProductService service;

    @GetMapping
    @Operation(summary = "Listar produtos com filtros opcionais")
    public ApiResponse<PageResponse<ProductResponse>> findAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Boolean active) {
        return ApiResponse.ok(PageResponse.from(
                service.findAll(PageRequest.of(page, size), category, search, active)));
    }

    @GetMapping("/categories")
    @Operation(summary = "Lista categorias disponíveis (slug → label)")
    public ApiResponse<Map<String, String>> categories() {
        return ApiResponse.ok(service.categoryCatalog());
    }

    @GetMapping("/categories/list")
    @Operation(summary = "Lista simples de nomes de categorias")
    public ApiResponse<List<String>> categoryNames() {
        return ApiResponse.ok(service.listCategories());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar produto por ID")
    public ApiResponse<ProductResponse> findById(@PathVariable Long id) {
        return ApiResponse.ok(service.findById(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Criar produto")
    public ApiResponse<ProductResponse> create(@Valid @RequestBody ProductRequest request) {
        return ApiResponse.ok(service.create(request), "Produto criado com sucesso");
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Atualizar produto")
    public ApiResponse<ProductResponse> update(@PathVariable Long id,
                                               @Valid @RequestBody ProductRequest request) {
        return ApiResponse.ok(service.update(id, request));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Remover produto (soft delete)")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }

    @PostMapping("/{id}/prices")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Adicionar preço ao produto")
    public ApiResponse<ProductPriceResponse> addPrice(@PathVariable Long id,
                                                       @Valid @RequestBody ProductPriceRequest request) {
        return ApiResponse.ok(service.addPrice(id, request));
    }

    @DeleteMapping("/prices/{priceId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Remover preço (soft delete)")
    public void deletePrice(@PathVariable Long priceId) {
        service.deletePrice(priceId);
    }

    @PostMapping(value = "/{id}/images", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Upload de imagem do produto")
    public ApiResponse<ProductImageResponse> uploadImage(@PathVariable Long id,
                                                          @RequestPart("file") MultipartFile file) {
        return ApiResponse.ok(service.uploadImage(id, file));
    }

    @DeleteMapping("/images/{imageId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Remover imagem do produto")
    public void deleteImage(@PathVariable Long imageId) {
        service.deleteImage(imageId);
    }
}
