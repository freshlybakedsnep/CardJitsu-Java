package GUI;
import java.util.*;

public class CardPool{
    Random r = new Random();

    int baseMin = 2;
    int baseMax = 8;
    int powCMin = 9;
    int powCMax = 12;

    static class Deck{

        public Deck(String name, String hint){
            this.name = name;
            this.hint = hint;
        }

        String name, hint;
        boolean isActive = true;
        int weight = 1;
        private final ArrayList<Card> cards = new ArrayList<>();

        public void add(Card card){
            cards.add(card);
        }
    }

    final ArrayList<Deck> cards = new ArrayList<>();
    private final Deck normal = new Deck("Default", "Basic");
    private final Deck increase = new Deck("Increase", "Increases number of next card you play by 2");
    private final Deck decrease = new Deck("Decrease", "Decreases number of next card the opponent plays by 2");
    private final Deck reversal = new Deck("Reverse", "Lower cards score higher for one turn");
    private final Deck block = new Deck("Block", "Blocks the opponent from playing a card of a certain element for one turn");
    private final Deck morph = new Deck("Change Element", "All cards of a certain element are changed to a different element for one turn");
    private final Deck discardElement = new Deck("Discard Random Element", "Removes a random card of a certain element from the opponent's hand");
    private final Deck discardColorRandom = new Deck("Discard Random Color (Single)", "Removes a random card of a certain color from the opponent's hand");
    private final Deck discardColorAll = new Deck("Discard Random Color (All)", "Removes all cards of a certain color from the opponent's hand");

    int totalPower;
    double normalCardRate = 0.9;
    boolean pcEnabled = true;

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

    private void setTarget(String[] targets, Deck... decks){
        for(Deck d : decks){
            ArrayList<Card> contents = new ArrayList<>();

            for(Card c : d.cards){
                for(String target : targets){
                    hasTarget x = ((hasTarget)c.clone());
                    x.setTarget(target);
                    contents.add(x);
                }
            }
            d.cards.clear();
            d.cards.addAll(contents);
        }
    }

    private void setTarget(Deck... decks){
        for(Deck d : decks){
            for(Card c : d.cards){
                ((hasTarget)c).setTarget(Card.types[c.getType()]);
            }
        }
    }

    private void setFocus(Discards.range f, Deck... decks){
        for(Deck d: decks){
            for(Card c : d.cards){
                ((Discards)c).setFocus(f);
            }
        }
    }

    private void setShift(int val, Deck... decks){
        for(Deck d : decks){
            for(Card c : d.cards){
                ((NumberChange)c).changeShift(val);
            }
            val *= -1;
        }
    }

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
        updateTotalPower();
    }

    private Deck getDeck(){
        double px = Math.random();
        if(px > normalCardRate && pcEnabled){
            double p = Math.random();
            double weight = 0;
            for (Deck card : cards) {
                if(!card.isActive) continue;
                if (p >= weight / totalPower && p < (weight + card.weight) / totalPower) {
                    return card;
                }
                weight += card.weight;
            }
        }
        return normal;
    }

    public void updateTotalPower(){
        totalPower = 0;
        for(Deck deck : cards){
            if(deck.isActive){
                totalPower += deck.weight;
            }
        }
        pcEnabled = (totalPower != 0);
    }

    public Card draw(){
        ArrayList<Card> deck = getDeck().cards;
        return deck.get(r.nextInt(0, deck.size())).clone();
    }
}
