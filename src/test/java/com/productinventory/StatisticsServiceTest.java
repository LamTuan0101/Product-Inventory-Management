package com.productinventory;

import com.productinventory.dto.response.CategoryStatisticsResponse;
import com.productinventory.dto.response.StatisticsResponse;
import com.productinventory.entity.Category;
import com.productinventory.exception.InvalidInputException;
import com.productinventory.mapper.ProductMapper;
import com.productinventory.repository.ProductRepository;
import com.productinventory.service.impl.StatisticsServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class StatisticsServiceTest {

    private StatisticsServiceImpl service;

    @BeforeEach
    void setUp() {
        ProductRepository repository = mock(ProductRepository.class);
        Category electronics = TestData.category(1, "Electronics");
        Category books = TestData.category(4, "Books");

        when(repository.findAll()).thenReturn(List.of(
                TestData.product(1, "Earbuds", "Plastic", "100.00", 10, electronics),
                TestData.product(2, "Phone", "Glass", "500.00", 2, electronics),
                TestData.product(3, "Novel", "Paper", "20.00", 100, books)));

        service = new StatisticsServiceImpl(repository, new ProductMapper());
    }

    @Test
    void totalsAreComputedFromAllProducts() {
        StatisticsResponse stats = service.getStatistics(50, 5);

        assertEquals(3, stats.getTotalProducts());
        assertEquals(112, stats.getTotalQuantity());
        // 100*10 + 500*2 + 20*100 = 4000
        assertEquals(0, new BigDecimal("4000").compareTo(stats.getTotalInventoryValue()));
    }

    @Test
    void statisticsAreGroupedByCategorySortedByName() {
        StatisticsResponse stats = service.getStatistics(50, 5);

        List<CategoryStatisticsResponse> groups = stats.getByCategory();
        assertEquals(2, groups.size());
        assertEquals("Books", groups.get(0).getCategoryName());
        assertEquals(1, groups.get(0).getProductCount());
        assertEquals("Electronics", groups.get(1).getCategoryName());
        assertEquals(2, groups.get(1).getProductCount());
        assertEquals(12, groups.get(1).getTotalQuantity());
        assertEquals(0, new BigDecimal("2000").compareTo(groups.get(1).getTotalValue()));
    }

    @Test
    void lowStockListsProductsBelowThresholdAscending() {
        StatisticsResponse stats = service.getStatistics(50, 5);

        assertEquals(2, stats.getLowStock().size());
        assertEquals("Phone", stats.getLowStock().get(0).getProductName());
        assertEquals("Earbuds", stats.getLowStock().get(1).getProductName());
    }

    @Test
    void topExpensiveIsSortedAndLimited() {
        StatisticsResponse stats = service.getStatistics(50, 2);

        assertEquals(2, stats.getTopExpensive().size());
        assertEquals("Phone", stats.getTopExpensive().get(0).getProductName());
        assertEquals("Earbuds", stats.getTopExpensive().get(1).getProductName());
    }

    @Test
    void invalidParametersAreBadRequest() {
        assertThrows(InvalidInputException.class, () -> service.getStatistics(-1, 5));
        assertThrows(InvalidInputException.class, () -> service.getStatistics(50, 0));
        assertThrows(InvalidInputException.class, () -> service.getStatistics(50, 51));
    }
}
