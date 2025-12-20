package GUI.CardVariants;

public class Card implements Cloneable{
    public static final String[] colors = {"red", "blue", "yellow", "green", "orange", "purple"};
    // 1-fire, 2-snow, 3-water
    public static final String[] types = {"fire", "snow", "water"};

    private int type;
    private int number;
    private String color;

    // to allow method overloading
    public Card(){}

    // overloaded basically just for our TDD
    public Card(int type, int number, String color){
        this.number = number;
        this.type = type;
        this.color = color;
    }

    public void setNumber(int number){
        this.number = number;
    }
    public void setType(int type) {
        this.type = type;
    }
    public void setColor(String color) {
        this.color = color;
    }

    public int getNumber() {
        return number;
    }
    public int getType() {
        return type;
    }
    public String getColor() {
        return color;
    }

    // creates a clone of any card object
    @Override public Card clone(){
        try {
            return (Card) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError();
        }
    }
}

