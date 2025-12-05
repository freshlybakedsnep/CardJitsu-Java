package GUI;

import java.util.ArrayList;

public class hasTarget extends Card{
    protected String target;
    public void setTarget(String target){
        this.target = target;
    }

    public String getTarget(){
        return target;
    }

    public ArrayList<Integer> getApplicableTargets(Player player){
        ArrayList<Integer> targets = new ArrayList<>();
        for(int x=0; x<player.hand.length; x++){
            Card c = player.hand[x].card;
            if(c == null) continue;
            if(Card.types[c.getType()].equals(target) || c.getColor().equals(target))
                targets.add(x);
        }
        return targets;
    }

}


