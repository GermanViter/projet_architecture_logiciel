package com.rpg.infrastructure.equipment;

import com.rpg.domain.item.Equipment;
import com.rpg.domain.item.EquipmentId;
import com.rpg.domain.item.EquipmentRepository;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class EquipmentRegistry implements EquipmentRepository {
    private final Map<EquipmentId, Equipment> equipmentById;

    public EquipmentRegistry(List<Equipment> equipment) {
        Map<EquipmentId, Equipment> catalogue = new LinkedHashMap<>();
        for (Equipment entry : equipment) {
            if (catalogue.putIfAbsent(entry.id(), entry) != null) {
                throw new IllegalArgumentException("Equipment IDs must be unique.");
            }
        }
        equipmentById = Collections.unmodifiableMap(catalogue);
    }

    @Override
    public Optional<Equipment> findById(EquipmentId id) {
        return Optional.ofNullable(equipmentById.get(id));
    }

    @Override
    public List<Equipment> findAll() {
        return List.copyOf(equipmentById.values());
    }
}