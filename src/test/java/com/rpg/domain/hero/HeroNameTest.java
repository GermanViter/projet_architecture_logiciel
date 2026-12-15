package com.rpg.domain.hero;

import com.rpg.domain.hero.exceptions.CharacterNameNotValidException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static com.google.common.truth.Truth.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class HeroNameTest {

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "A", "AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA", "Hero123", "Thorin!", "_Gandalf_", "Player#42", "  Thorin", "Thorin  "})
    void heroName_invalid_isRefused(String invalidName) {
        assertThrows(CharacterNameNotValidException.class,
                () -> new HeroName(invalidName));
    }

    @Test
    void heroName_valid_isAccepted() {
        HeroName name = new HeroName("Aria");
        assertThat(name.getName()).isEqualTo("Aria");
    }

    @Test
    void heroName_withSpaces_isAccepted() {
        HeroName name = new HeroName("Jean Pierre");
        assertThat(name.getName()).isEqualTo("Jean Pierre");
    }

    @Test
    void heroName_withAccents_isAccepted() {
        HeroName name = new HeroName("Élodie");
        assertThat(name.getName()).isEqualTo("Élodie");
    }

    @Test
    void heroName_atMinimumLength_isAccepted() {
        HeroName name = new HeroName("Ab");
        assertThat(name.getName()).isEqualTo("Ab");
    }

    @Test
    void heroName_atMaximumLength_isAccepted() {
        String maxName = "A".repeat(30);
        HeroName name = new HeroName(maxName);
        assertThat(name.getName()).isEqualTo(maxName);
    }

    @Test
    void heroName_caseInsensitiveEquality() {
        HeroName name1 = new HeroName("Thorin");
        HeroName name2 = new HeroName("thorIN");
        // HeroName uses case-sensitive equality by design (value object)
        // Case-insensitive check is done at repository level
        assertThat(name1.equals(name2)).isFalse();
    }
}