package com.rpg.application.hero;

import com.rpg.domain.item.Equipment;
import com.rpg.domain.item.EquipmentId;
import com.rpg.domain.item.Item;

import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.function.Predicate;

final class CatalogueEquipmentResolver {
    private static final String UNCATALOGUED_ID_PREFIX = "unknown-";

    private final List<Equipment> catalogue;

    CatalogueEquipmentResolver(List<Equipment> catalogue) {
        this.catalogue = List.copyOf(catalogue);
    }

    Equipment resolve(Item item) {
        return findEntry(catalogued -> catalogued.equals(item))
                .or(() -> findEntry(item::isSameKindAs))
                .orElseGet(() -> uncatalogued(item));
    }

    private Optional<Equipment> findEntry(Predicate<Item> matches) {
        return catalogue.stream()
                .filter(entry -> matches.test(entry.item()))
                .findFirst();
    }

    private static Equipment uncatalogued(Item item) {
        String slug = item.getName().toLowerCase(Locale.ROOT).replace(' ', '-');
        return new Equipment(new EquipmentId(UNCATALOGUED_ID_PREFIX + slug), item);
    }
}
