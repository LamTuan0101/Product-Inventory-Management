package com.productinventory;

import com.productinventory.dto.request.ProductFilter;
import com.productinventory.dto.response.PageResponse;
import com.productinventory.dto.response.ProductResponse;
import com.productinventory.dto.response.ProductSearchResponse;
import com.productinventory.entity.Category;
import com.productinventory.entity.Product;
import com.productinventory.exception.InvalidInputException;
import com.productinventory.mapper.ProductMapper;
import com.productinventory.repository.ProductSearchRepository;
import com.productinventory.service.impl.ProductSearchServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ProductSearchServiceTest {

    private ProductSearchRepository repository;
    private ProductSearchServiceImpl service;

    @BeforeEach
    void setUp() {
        repository = mock(ProductSearchRepository.class);
        service = new ProductSearchServiceImpl(repository, new ProductMapper());

        Category electronics = TestData.category(1, "Electronics");
        Category wearables = TestData.category(2, "Wearables");

        List<Product> products = List.of(
                TestData.product(1, "Wireless Earbuds Pro", "Plastic", "199.99", 100, electronics),
                TestData.product(2, "Smartphone X10", "Aluminum", "999.00", 0, electronics),
                TestData.product(3, "Smartwatch Z3", "Metal", "149.99", 75, wearables),
                TestData.product(8, "Fitness Band Plus", "Rubber", "89.99", 90, wearables));

        when(repository.searchProducts(anyString(), anyString())).thenReturn(products);
    }

    // ---------- Nhom theo category ----------

    @Test
    void searchGroupsProductsByCategory() {
        List<ProductSearchResponse> groups = service.searchProducts(new ProductFilter());

        assertEquals(2, groups.size());
        assertEquals("Electronics", groups.get(0).getCategoryName());
        assertEquals(2, groups.get(0).getProducts().size());
        assertEquals("Wearables", groups.get(1).getCategoryName());
        assertEquals(2, groups.get(1).getProducts().size());
    }

    @Test
    void searchPassesNameAndCategoryToRepositoryTrimmed() {
        service.searchProducts(new ProductFilter("  watch ", " Wear ", null, null, null, null));

        verify(repository).searchProducts("watch", "Wear");
    }

    @Test
    void searchWithNullFilterUsesEmptyStrings() {
        service.searchProducts(null);

        verify(repository).searchProducts("", "");
    }

    @Test
    void productsWithoutCategoryAreGroupedAsUncategorized() {
        when(repository.searchProducts(anyString(), anyString())).thenReturn(List.of(
                TestData.product(20, "Orphan Item", "Wood", "5", 1, null)));

        List<ProductSearchResponse> groups = service.searchProducts(new ProductFilter());

        assertEquals(1, groups.size());
        assertEquals("Uncategorized", groups.get(0).getCategoryName());
    }

    // ---------- Loc nang cao ----------

    @Test
    void priceRangeFilterKeepsOnlyMatchingProducts() {
        ProductFilter filter = new ProductFilter(null, null, null,
                new BigDecimal("100"), new BigDecimal("200"), null);

        List<ProductResponse> result = service.listProducts(filter);

        assertEquals(2, result.size());
        assertTrue(result.stream().allMatch(p ->
                p.getPrice().compareTo(new BigDecimal("100")) >= 0
                        && p.getPrice().compareTo(new BigDecimal("200")) <= 0));
    }

    @Test
    void materialFilterIsCaseInsensitiveContains() {
        List<ProductResponse> result = service.listProducts(
                new ProductFilter(null, null, "METAL", null, null, null));

        assertEquals(1, result.size());
        assertEquals("Smartwatch Z3", result.get(0).getProductName());
    }

    @Test
    void inStockTrueExcludesZeroQuantity() {
        List<ProductResponse> result = service.listProducts(
                new ProductFilter(null, null, null, null, null, true));

        assertEquals(3, result.size());
        assertTrue(result.stream().noneMatch(p -> p.getQuantity() == 0));
    }

    @Test
    void inStockFalseKeepsOnlyOutOfStock() {
        List<ProductResponse> result = service.listProducts(
                new ProductFilter(null, null, null, null, null, false));

        assertEquals(1, result.size());
        assertEquals("Smartphone X10", result.get(0).getProductName());
    }

    @Test
    void minPriceGreaterThanMaxPriceIsBadRequest() {
        ProductFilter filter = new ProductFilter(null, null, null,
                new BigDecimal("500"), new BigDecimal("100"), null);

        assertThrows(InvalidInputException.class, () -> service.listProducts(filter));
    }

    @Test
    void negativePriceFilterIsBadRequest() {
        ProductFilter filter = new ProductFilter(null, null, null,
                new BigDecimal("-1"), null, null);

        assertThrows(InvalidInputException.class, () -> service.listProducts(filter));
    }

    // ---------- Phan trang + sap xep ----------

    @Test
    void pageReturnsRequestedSliceAndTotals() {
        PageResponse<ProductResponse> page =
                service.pageProducts(new ProductFilter(), 0, 3, "productId", "asc");

        assertEquals(3, page.getContent().size());
        assertEquals(4, page.getTotalElements());
        assertEquals(2, page.getTotalPages());
        assertTrue(page.isFirst());
        assertEquals(false, page.isLast());
    }

    @Test
    void lastPageHoldsRemainingItems() {
        PageResponse<ProductResponse> page =
                service.pageProducts(new ProductFilter(), 1, 3, "productId", "asc");

        assertEquals(1, page.getContent().size());
        assertEquals(8, page.getContent().get(0).getProductId());
        assertTrue(page.isLast());
    }

    @Test
    void pageBeyondRangeIsEmptyNotError() {
        PageResponse<ProductResponse> page =
                service.pageProducts(new ProductFilter(), 5, 3, "productId", "asc");

        assertTrue(page.getContent().isEmpty());
        assertEquals(4, page.getTotalElements());
    }

    @Test
    void sortByPriceDescendingPutsMostExpensiveFirst() {
        PageResponse<ProductResponse> page =
                service.pageProducts(new ProductFilter(), 0, 10, "price", "desc");

        assertEquals(2, page.getContent().get(0).getProductId());
        assertEquals(8, page.getContent().get(3).getProductId());
    }

    @Test
    void sortByNameAscendingIsAlphabetical() {
        PageResponse<ProductResponse> page =
                service.pageProducts(new ProductFilter(), 0, 10, "productName", "asc");

        assertEquals("Fitness Band Plus", page.getContent().get(0).getProductName());
        assertEquals("Wireless Earbuds Pro", page.getContent().get(3).getProductName());
    }

    @Test
    void invalidSortFieldIsBadRequest() {
        assertThrows(InvalidInputException.class,
                () -> service.pageProducts(new ProductFilter(), 0, 5, "password", "asc"));
    }

    @Test
    void invalidDirectionIsBadRequest() {
        assertThrows(InvalidInputException.class,
                () -> service.pageProducts(new ProductFilter(), 0, 5, "price", "sideways"));
    }

    @Test
    void invalidPageOrSizeIsBadRequest() {
        assertThrows(InvalidInputException.class,
                () -> service.pageProducts(new ProductFilter(), -1, 5, "price", "asc"));
        assertThrows(InvalidInputException.class,
                () -> service.pageProducts(new ProductFilter(), 0, 0, "price", "asc"));
        assertThrows(InvalidInputException.class,
                () -> service.pageProducts(new ProductFilter(), 0, 101, "price", "asc"));
    }
}
