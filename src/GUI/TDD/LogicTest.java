package GUI.TDD;

import GUI.CardVariants.Card;
import GUI.CardVariants.Morphers;
import GUI.CardVariants.NumberChange;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class LogicTest {

    Card fire2red = new Card(0, 2, "red");
    Card fire3red = new Card(0, 3, "red");
    Card snow2red = new Card(1, 2, "red");
    Card snow7red = new Card(1, 7, "red");
    Card water2red = new Card(2, 2, "red");
    Card water7red = new Card(2, 7, "red");

    Morphers morpher = new Morphers();
    NumberChange numberChange = new NumberChange();

    @Test
    void byType() {
        assertAll(
                () -> assertEquals(1, Logic.byType(fire2red, snow2red)),
                () -> assertEquals(1, Logic.byType(snow2red, water2red)),
                () -> assertEquals(1, Logic.byType(water2red, fire2red)),

                () -> assertEquals(-1, Logic.byType(snow2red, fire2red)),
                () -> assertEquals(-1, Logic.byType(water2red, snow2red)),
                () -> assertEquals(-1, Logic.byType(fire2red, water2red)),

                () -> assertEquals(0, Logic.byType(fire2red, fire3red)),
                () -> assertEquals(0, Logic.byType(snow2red, snow7red)),
                () -> assertEquals(0, Logic.byType(water2red, water7red))
        );
    }

    @Test
    void byValue() {
        assertAll(
                () -> assertEquals(-1, Logic.byValue(fire2red.getNumber(), fire3red.getNumber())),
                () -> assertEquals(1, Logic.byValue(fire3red.getNumber(), fire2red.getNumber())),
                () -> assertEquals(0, Logic.byValue(fire2red.getNumber(), fire2red.getNumber()))
        );
    }

    @Test
    void byCard(){
        assertAll(
                () -> assertEquals(-1, Logic.byCard(fire2red, fire3red)),
                () -> assertEquals(1, Logic.byCard(fire3red, fire2red)),
                () -> assertEquals(0, Logic.byCard(fire2red, fire2red)),

                () -> assertEquals(-1, Logic.byCard(fire2red, water7red)),
                () -> assertEquals(1, Logic.byCard(fire2red, snow7red))
        );
    }

    @Test
    void testMorph(){
        morpher.setType(1);
        morpher.GetTarget("snow");
        Card victim = fire2red.clone();
        assertEquals(-1, Logic.byType(victim, water2red));
        Logic.testMorph(morpher, victim);
        assertEquals(1, Logic.byType(victim, water2red));


        morpher.setType(2);
        morpher.GetTarget("water");
        victim = snow2red.clone();
        assertEquals(-1, Logic.byType(victim, fire2red));
        Logic.testMorph(morpher, victim);
        assertEquals(1, Logic.byType(victim, fire2red));

        morpher.setType(0);
        morpher.GetTarget("fire");
        victim = water2red.clone();
        assertEquals(-1, Logic.byType(victim, snow2red));
        Logic.testMorph(morpher, victim);
        assertEquals(1, Logic.byType(victim, snow2red));

    }

    @Test
    void testNumberChange(){
        numberChange.changeShift(2);
        Card victim = fire2red.clone();
        assertEquals(-1, Logic.byCard(victim, fire3red));
        Logic.testNumberChange(numberChange, victim);
        assertEquals(1, Logic.byCard(victim, fire3red));


        numberChange.changeShift(-2);
        victim = fire3red.clone();
        assertEquals(1, Logic.byCard(victim, fire2red));
        Logic.testNumberChange(numberChange, victim);
        assertEquals(-1, Logic.byCard(victim, fire2red));


        numberChange.changeShift(0);
        Card victimA = fire3red.clone();
        Card victimB = fire2red.clone();
        assertEquals(1, Logic.byCard(victimA, victimB));
        Logic.testNumberChange(numberChange, victimA);
        Logic.testNumberChange(numberChange, victimB);
        assertEquals(-1, Logic.byCard(victimA, victimB));
    }
}
