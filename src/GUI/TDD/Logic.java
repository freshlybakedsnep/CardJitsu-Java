package GUI.TDD;

import GUI.CardVariants.Card;
import GUI.CardVariants.Morphers;
import GUI.CardVariants.NumberChange;

public class Logic {
    static int byType(Card card1, Card card2){
        return switch(Math.floorMod(card1.getType() - card2.getType(), 3)){
            case 1 -> -1;
            case 2 -> 1;
            default -> 0;
        };
    }

    static int byValue(int a, int b){
        return Integer.signum(a - b);
    }

    static int byCard(Card card1, Card card2){
        return switch(Math.floorMod(card1.getType() - card2.getType(), 3)){
            case 1 -> -1;
            case 2 -> 1;
            default -> byValue(card1.getNumber(), card2.getNumber());
        };
    }

    static void testMorph(Morphers pCard, Card card){
        String type = Card.types[card.getType()];
        if (type.equals(pCard.target)) {
            card.setType(pCard.getType());
        }
    }

    static void testNumberChange(NumberChange pCard, Card card){
        int shift = pCard.shift;
        if(shift == 0){
            card.setNumber(-card.getNumber());
        }else{
            card.setNumber(card.getNumber() + shift);
        }
    }

}
