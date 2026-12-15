package com.rpg.domain.hero.characteristics;
import com.rpg.domain.hero.exceptions.*;



public enum Characteristics {
    STRENGTH {
        @Override
        public int getInitiativeBonus(int score) {
            return 0;
        }
    },
    DEXTERITY {
        @Override
        public int getInitiativeBonus(int score) {
            return modifier(score);
        }
    },
    CONSTITUTION {
        @Override
        public int getInitiativeBonus(int score) {
            return 0;
        }
    },
    INTELLIGENCE {
        @Override
        public int getInitiativeBonus(int score) {
            return 0;
        }
    },
    WISDOM {
        @Override
        public int getInitiativeBonus(int score) {
            return 0;
        }
    },
    CHARISMA {
        @Override
        public int getInitiativeBonus(int score) {
            return 0;
        }
    };

    public int modifier(int score) {
        return Math.floorDiv(score - 10, 2);
    }

    public abstract int getInitiativeBonus(int score);
}
