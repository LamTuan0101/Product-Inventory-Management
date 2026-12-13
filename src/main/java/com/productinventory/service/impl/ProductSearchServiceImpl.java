package com.productinventory.service.impl;

import com.productinventory.dto.request.ProductFilter;
import com.productinventory.dto.response.PageResponse;
import com.productinventory.dto.response.ProductResponse;
import com.productinventory.dto.response.ProductSearchResponse;
import com.productinventory.entity.Category;
import com.productinventory.entity.Product;
import com.productinventory.exception.InvalidInputException;
import com.productinventory.mapper.ProductMapper;
import com.productinventory.repository.ProductSearchRepository;
import com.productinventory.service.ProductSearchService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

@Service
@Transactional(readOnly = true)
public class ProductSearchServiceImpl implements ProductSearchService {

    private static final int MAX_PAGE_SIZE = 100;

    private static final Set<String> SORT_FIELDS =
            Set.of("productId", "productName", "price", "quantity", "releaseDate");

    private final ProductSearchRepository productSearchRepository;
    private final ProductMapper productMapper;

    public ProductSearchServiceImpl(
            ProductSearchRepository productSearchRepository,
            ProductMapper productMapper) {
        this.productSearchRepository = productSearchRepository;
        this.productMapper = productMapper;
    }

    // Search nhom theo category
    @Override
    public List<ProductSearchResponse> searchProducts(ProductFilter filter) {

        List<Product> products = filterProducts(filter);

        // Giu nguyen thu tu (da sap xep theo category, ten san pham)
        Map<Integer, ProductSearchResponse> groups = new LinkedHashMap<>();

        for (Product product : products) {
            Category cat = product.getCategory();
            Integer key = cat == null ? null : cat.getCategoryId();

            ProductSearchResponse group = groups.get(key);

            if (group == null) {
                group = new ProductSearchResponse();
                if (cat != null) {
                    group.setCategoryId(cat.getCategoryId());
                    group.setCategoryName(cat.getCategoryName());
                    group.setDescription(cat.getDescription());
                } else {
                    group.setCategoryName("Uncategorized");
                }
                groups.put(key, group);
            }

            group.getProducts().add(productMapper.toProductSummary(product));
        }

        return new ArrayList<>(groups.values());
    }

    // Danh sach phang (export)
    @Override
    public List<ProductResponse> listProducts(ProductFilter filter) {
        return filterProducts(filter)
                .stream()
                .map(productMapper::toProductResponse)
                .toList();
    }

    // Phan trang + sap xep
    @Override
    public PageResponse<ProductResponse> pageProducts(
            ProductFilter filter,
            int page,
            int size,
            String sort,
            String direction) {

        if (page < 0) {
            throw new InvalidInputException("Page index must not be negative");
        }

        if (size < 1 || size > MAX_PAGE_SIZE) {
            throw new InvalidInputException(
                    "Page size must be between 1 and " + MAX_PAGE_SIZE);
        }

        String sortField = (sort == null || sort.isBlank()) ? "productId" : sort.trim();

        if (!SORT_FIELDS.contains(sortField)) {
            throw new InvalidInputException(
                    "Sort field must be one of: productId, productName, price, quantity, releaseDate");
        }

        String dir = (direction == null || direction.isBlank())
                ? "asc"
                : direction.trim().toLowerCase(Locale.ROOT);

        if (!dir.equals("asc") && !dir.equals("desc")) {
            throw new InvalidInputException("Direction must be asc or desc");
        }

        List<Product> all = new ArrayList<>(filterProducts(filter));

        Comparator<Product> comparator = comparatorFor(sortField);
        all.sort(dir.equals("desc") ? comparator.reversed() : comparator);

        long total = all.size();
        long from = (long) page * size;

        List<ProductResponse> content;

        if (from >= total) {
            content = List.of();
        } else {
            int fromIndex = (int) from;
            int toIndex = (int) Math.min(total, from + size);

            content = all.subList(fromIndex, toIndex)
                    .stream()
                    .map(productMapper::toProductResponse)
                    .toList();
        }

        return new PageResponse<>(content, page, size, total);
    }

    // Loc: name + category o tang DB, phan con lai loc trong Java
    private List<Product> filterProducts(ProductFilter filter) {

        ProductFilter f = filter == null ? new ProductFilter() : filter;

        BigDecimal minPrice = f.getMinPrice();
        BigDecimal maxPrice = f.getMaxPrice();

        if ((minPrice != null && minPrice.signum() < 0)
                || (maxPrice != null && maxPrice.signum() < 0)) {
            throw new InvalidInputException("Price filter must be greater than or equal to 0");
        }

        if (minPrice != null && maxPrice != null && minPrice.compareTo(maxPrice) > 0) {
            throw new InvalidInputException("minPrice must not be greater than maxPrice");
        }

        String material = normalize(f.getMaterial()).toLowerCase(Locale.ROOT);
        Boolean inStock = f.getInStock();

        List<Product> products = productSearchRepository
                .searchProducts(normalize(f.getName()), normalize(f.getCategory()));

        return products.stream()
                .filter(p -> material.isEmpty()
                        || (p.getMaterial() != null
                        && p.getMaterial().toLowerCase(Locale.ROOT).contains(material)))
                .filter(p -> minPrice == null
                        || (p.getPrice() != null && p.getPrice().compareTo(minPrice) >= 0))
                .filter(p -> maxPrice == null
                        || (p.getPrice() != null && p.getPrice().compareTo(maxPrice) <= 0))
                .filter(p -> {
                    if (inStock == null) {
                        return true;
                    }
                    boolean has = p.getQuantity() != null && p.getQuantity() > 0;
                    return inStock ? has : !has;
                })
                .toList();
    }

    private Comparator<Product> comparatorFor(String field) {
        return switch (field) {
            case "productName" -> Comparator.comparing(
                    Product::getProductName,
                    Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER));
            case "price" -> Comparator.comparing(
                    Product::getPrice,
                    Comparator.nullsLast(Comparator.<BigDecimal>naturalOrder()));
            case "quantity" -> Comparator.comparing(
                    Product::getQuantity,
                    Comparator.nullsLast(Comparator.<Integer>naturalOrder()));
            case "releaseDate" -> Comparator.comparing(
                    Product::getReleaseDate,
                    Comparator.nullsLast(Comparator.<LocalDate>naturalOrder()));
            default -> Comparator.comparing(
                    Product::getProductId,
                    Comparator.nullsLast(Comparator.<Integer>naturalOrder()));
        };
    }

    private String normalize(String value) {
        if (value == null || value.isBlank()) {
            return "";
        }

        return value.trim();
    }
}
