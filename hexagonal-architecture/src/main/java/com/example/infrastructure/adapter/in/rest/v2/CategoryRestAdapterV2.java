package com.example.infrastructure.adapter.in.rest.v2;

import com.example.domain.model.Category;
import com.example.domain.port.in.ManageCategoryUseCase;
import com.example.domain.port.in.ManageCategoryUseCase.CreateCategoryCommand;
import com.example.domain.port.in.ManageCategoryUseCase.UpdateCategoryCommand;
import com.example.infrastructure.adapter.in.rest.v2.dto.CategoryRequestV2;
import com.example.infrastructure.adapter.in.rest.v2.dto.CategoryResponseV2;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

/**
 * ADAPTADOR DE ENTRADA de la API **v2**: nuevo contrato CON el campo 'priority'.
 *
 * Aquí se ve la gran ventaja de la Hexagonal: añadir v2 fue crear UN ADAPTADOR
 * nuevo (con sus DTOs) que se enchufa al MISMO puerto de entrada.
 * El hexágono (servicio, dominio, puertos) no se modificó en absoluto.
 */
@RestController
@RequestMapping("/api/v2/categories")
public class CategoryRestAdapterV2 {

    private final ManageCategoryUseCase manageCategoryUseCase;

    public CategoryRestAdapterV2(ManageCategoryUseCase manageCategoryUseCase) {
        this.manageCategoryUseCase = manageCategoryUseCase;
    }

    /** POST /api/v2/categories — crea una categoría con prioridad (201 Created + Location). */
    @PostMapping
    public ResponseEntity<CategoryResponseV2> create(@Valid @RequestBody CategoryRequestV2 request) {
        Category created = manageCategoryUseCase.createCategory(
                new CreateCategoryCommand(request.name(), request.description(), request.priority()));
        return ResponseEntity
                .created(URI.create("/api/v2/categories/" + created.getId()))
                .body(CategoryResponseV2.from(created));
    }

    /** GET /api/v2/categories/{id} — consulta una categoría incluyendo su prioridad. */
    @GetMapping("/{id}")
    public ResponseEntity<CategoryResponseV2> getById(@PathVariable Long id) {
        return ResponseEntity.ok(CategoryResponseV2.from(manageCategoryUseCase.getCategoryById(id)));
    }

    /** GET /api/v2/categories — lista todas las categorías con su prioridad. */
    @GetMapping
    public ResponseEntity<List<CategoryResponseV2>> list() {
        List<CategoryResponseV2> categories = manageCategoryUseCase.getAllCategories().stream()
                .map(CategoryResponseV2::from)
                .toList();
        return ResponseEntity.ok(categories);
    }

    /** PUT /api/v2/categories/{id} — actualiza también la prioridad (200 OK / 404). */
    @PutMapping("/{id}")
    public ResponseEntity<CategoryResponseV2> update(@PathVariable Long id,
                                                     @Valid @RequestBody CategoryRequestV2 request) {
        Category updated = manageCategoryUseCase.updateCategory(id,
                new UpdateCategoryCommand(request.name(), request.description(),
                        request.active(), request.priority()));
        return ResponseEntity.ok(CategoryResponseV2.from(updated));
    }

    /** DELETE /api/v2/categories/{id} — elimina una categoría (204 No Content / 404). */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        manageCategoryUseCase.deleteCategory(id);
        return ResponseEntity.noContent().build();
    }
}
