package com.rpg.application.hero;

import com.rpg.application.session.BearerToken;

public record UseItemCommand(
    BearerToken token,
    String heroId,
    String equipmentId
) {}