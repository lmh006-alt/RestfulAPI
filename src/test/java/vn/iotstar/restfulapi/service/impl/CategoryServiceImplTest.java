package vn.iotstar.restfulapi.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import vn.iotstar.restfulapi.entity.Category;
import vn.iotstar.restfulapi.repository.CategoryRepository;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class CategoryServiceImplTest {

    private CategoryRepository categoryRepository;
    private CategoryServiceImpl service;

    @BeforeEach
    void setUp() {
        categoryRepository = mock(CategoryRepository.class);
        service = new CategoryServiceImpl(categoryRepository);
    }

    @Test
    void savePreservesExistingIconWhenUpdateHasNoNewIcon() {
        Category existing = new Category();
        existing.setCategoryId(12L);
        existing.setIcon("old-image.png");

        Category update = new Category();
        update.setCategoryId(12L);
        update.setCategoryName("New name");

        when(categoryRepository.findById(12L)).thenReturn(Optional.of(existing));
        when(categoryRepository.save(update)).thenReturn(update);

        Category saved = service.save(update);

        assertEquals("old-image.png", saved.getIcon());
        verify(categoryRepository).save(update);
    }

    @Test
    void findByCategoryNameDelegatesToRepository() {
        Category category = new Category();
        category.setCategoryName("Food");
        when(categoryRepository.findByCategoryName("Food")).thenReturn(Optional.of(category));

        assertEquals(Optional.of(category), service.findByCategoryName("Food"));
    }
}
