package com.bonziold.companion;
public class BrainTest {
    static void expect(String s, Brain.Action a, int p) {
        Brain.Command c = Brain.parse(s);
        if (c.action != a || c.percent != p) throw new AssertionError(s + " -> " + c.action + " " + c.percent);
    }
    public static void main(String[] args) {
        expect("Set volume to 50 percent", Brain.Action.VOLUME_SET, 50);
        expect("please decrease the media volume", Brain.Action.VOLUME_DOWN, 0);
        expect("set screen brightness to 75%", Brain.Action.BRIGHTNESS_SET, 75);
        expect("restart my phone", Brain.Action.POWER_MENU, 0);
        expect("don't restart my phone", Brain.Action.CHAT, 0);
        expect("why would I restart my phone", Brain.Action.CHAT, 0);
        expect("set volume to 999", Brain.Action.CHAT, 0);
        expect("flap your wings", Brain.Action.WAVE, 0);
        Brain b = new Brain(); b.reply("My name is Sam");
        if (!b.reply("what is my name").contains("Sam")) throw new AssertionError("name memory");
        System.out.println("9 command and memory tests passed");
    }
}
