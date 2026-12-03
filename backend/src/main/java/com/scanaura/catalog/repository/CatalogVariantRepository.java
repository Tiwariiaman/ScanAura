package com.scanaura.catalog.repository;
import com.scanaura.catalog.entity.Catalog; import com.scanaura.catalog.entity.CatalogVariant;
import org.springframework.data.jpa.repository.JpaRepository; import java.util.Optional; import java.util.UUID;
public interface CatalogVariantRepository extends JpaRepository<CatalogVariant, UUID> {
 Optional<CatalogVariant> findByIdAndCatalog(UUID id, Catalog catalog);
}
