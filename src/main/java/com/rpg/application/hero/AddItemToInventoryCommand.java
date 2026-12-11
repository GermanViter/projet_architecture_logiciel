package com.rpg.application.hero;

public record AddItemToInventoryCommand(String token, String heroId, String equipmentId) {}