package GUI.CardVariants;

import GUI.Player;

import java.util.ArrayList;

public class Targeting extends Card {
    public String target;
    public void GetTarget(String target){
        this.target = target;
    }

    public String GetTarget(){
        return target;
    }

    public ArrayList<Integer> GetApplicableTargets(Player player){
        ArrayList<Integer> targets = new ArrayList<>();
        for(int x=0; x<player.hand.length; x++){
            Card c = player.hand[x].GetCard();
            if(c == null) continue;
            if(Card.types[c.getType()].equals(target) || c.getColor().equals(target))
                targets.add(x);
        }
        return targets;
    }

}


