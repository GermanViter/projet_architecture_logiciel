package com.rpg.domain.item;

import java.util.List;
import java.util.Optional;

public interface EquipmentRepository {
    Optional<Equipment> findById(EquipmentId id);

    List<Equipment> findAll();
}