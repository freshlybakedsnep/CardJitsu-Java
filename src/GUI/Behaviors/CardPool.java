package GUI.Behaviors;

import GUI.CardVariants.*;
import java.util.*;

public class CardPool{
    // range of card values, declared and initialized here to make it easier to modifications
    int baseMin = 2, baseMax = 8, powCMin = 9, powCMax = 12;

    // fields for card drawing mechanics
    private final Random r = new Random();
    private int totalPower;
    public double normalCardRate = 0.9;
    public boolean pcEnabled = true;

    // static class to store each deck's prototyped cards and characteristics
    public static class Deck{
        public Deck(String name, String hint){
            this.name = name;
            this.hint = hint;
        }
        public String name, hint;
        public boolean isActive = true;
        public int weight = 1;
        private final ArrayList<Card> cards = new ArrayList<>();

        public void add(Card card){
            cards.add(card);
        }
    }

    public final ArrayList<Deck> cards = new ArrayList<>();
    private final Deck normal = new Deck("Default", "Basic");
    private final Deck increase = new Deck("Increase", "Increases number of next card you play by 2");
    private final Deck decrease = new Deck("Decrease", "Decreases number of next card the opponent plays by 2");
    private final Deck reversal = new Deck("Reverse", "Lower cards score higher for one turn");
    private final Deck block = new Deck("Block", "Blocks the opponent from playing a card of a certain element for one turn");
    private final Deck morph = new Deck("Change Element", "All cards of a certain element are changed to a different element for one turn");
    private final Deck discardElement = new Deck("Discard Random Element", "Removes a random card of a certain element from the opponent's hand");
    private final Deck discardColorRandom = new Deck("Discard Random Color (Single)", "Removes a random card of a certain color from the opponent's hand");
    private final Deck discardColorAll = new Deck("Discard Random Color (All)", "Removes all cards of a certain color from the opponent's hand");

    // iterate through the decks and create a cards with the range of parameters, then add the cards to the decks
    private void initializeCards(Card base, int start, int end, Deck... decks){
        for(Deck d : decks){
            for(String color : Card.colors){
                for(int i = start; i <= end; i++){
                    for (int t=0; t<3; t++){
                        Card card = base.clone();
                        card.setType(t);
                        card.setColor(color);
                        card.setNumber(i);
                        d.add(card);
                    }
                }
            }
        }
    }

    // same principle, but giving them targets from the target list
    private void setTarget(String[] targets, Deck... decks){
        for(Deck d : decks){
            ArrayList<Card> contents = new ArrayList<>();
            for(Card c : d.cards){
                for(String target : targets){
                    Targeting x = ((Targeting)c.clone());
                    x.GetTarget(target);
                    contents.add(x);
                }
            }
            d.cards.clear();
            d.cards.addAll(contents);
        }
    }

    // (2)
    private void setTarget(Deck... decks){
        for(Deck d : decks){
            for(Card c : d.cards){
                ((Targeting)c).GetTarget(Card.types[c.getType()]);
            }
        }
    }

    // (3) but for discards
    private void setFocus(Discards.range f, Deck... decks){
        for(Deck d: decks){
            for(Card c : d.cards){
                ((Discards)c).SetFocus(f);
            }
        }
    }

    // (4) but for NumberChange (val controls the step of the shift)
    private void setShift(int val, Deck... decks){
        for(Deck d : decks){
            for(Card c : d.cards){
                ((NumberChange)c).changeShift(val);
            }
            val *= -1;
        }
    }

    // IIB for the card decks
    {
        initializeCards(new Card(), baseMin, baseMax, normal);
        initializeCards(new NumberChange(), powCMin, powCMax, reversal, decrease, increase);
        initializeCards(new Discards(), powCMin, powCMax, discardElement, discardColorRandom, discardColorAll);
        initializeCards(new Blockers(), powCMin, powCMax, block);
        initializeCards(new Morphers(), powCMin, powCMax, morph);

        setShift(2, increase, decrease);
        setTarget(block, morph, discardElement);
        setTarget(Card.colors, discardColorAll, discardColorRandom);

        setFocus(Discards.range.ST, discardElement, discardColorRandom);
        setFocus(Discards.range.AOE, discardColorAll);

        cards.add(increase);
        cards.add(decrease);
        cards.add(reversal);
        cards.add(block);
        cards.add(morph);
        cards.add(discardElement);
        cards.add(discardColorRandom);
        cards.add(discardColorAll);
        UpdateTotalPower();
    }

    // randomizer to select the deck using weighted random selection
    private Deck getDeck(){
        // draws a random value (0 - 1) and compares to determine if we draw a power card (if it is enabled)
        if(Math.random() > normalCardRate && pcEnabled){
            // CDF logic to calculate which deck to draw from
            double r = Math.random() * totalPower, acc = 0;
            for (Deck card : cards) {
                if (!card.isActive) continue;
                acc += card.weight;
                if (r < acc) return card;
            }
        }

        // otherwise, return the normal deck
        return normal;
    }

    // tallies the total power weight after modifying the rates
    public void UpdateTotalPower(){
        totalPower = 0;
        for(Deck deck : cards){
            totalPower += deck.isActive? deck.weight : 0;
        }
        pcEnabled = (totalPower != 0);
    }

    // creates a clone of random card a deck and returns it
    public Card Draw(){
        ArrayList<Card> deck = getDeck().cards;
        return deck.get(r.nextInt(0, deck.size())).clone();
    }
}
