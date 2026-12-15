package com.rpg.domain.item;
import com.rpg.domain.item.exceptions.*;



public interface Item {
    String getName();

    boolean isSameKindAs(Item other);
}
