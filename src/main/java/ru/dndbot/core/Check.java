package ru.dndbot.core;

public class Check{
    public static int roll(){
        return (int) (Math.random() * 20) + 1;
    }
    public static boolean checkStat(int statValue, int difficulty){
        int dice = roll();
        int modifier = ru.dndbot.game.CheckResult.modifierOf(statValue);
        return dice + modifier >= difficulty;
    }
}