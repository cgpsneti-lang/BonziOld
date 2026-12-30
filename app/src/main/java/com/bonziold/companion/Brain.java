package com.bonziold.companion;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Local, predictable conversation and explicit device-command parser. */
public final class Brain {
    public enum Action { CHAT, VOLUME_UP, VOLUME_DOWN, VOLUME_SET, BRIGHTER, DIMMER, BRIGHTNESS_SET, POWER_MENU, DANCE, WAVE, REST }
    public static final class Command {
        public final Action action;
        public final int percent;
        Command(Action action, int percent) { this.action = action; this.percent = percent; }
    }
    private String userName = "";
    private String last = "";
    private int fallback = 0;
    private static final Pattern SET = Pattern.compile("^(?:set |change |turn )?(?:the |media |screen )?(volume|brightness)(?: to| at)? (\\d{1,3})(?: ?(?:%|percent))?$");
    public static Command parse(String input) {
        String s = input.toLowerCase(Locale.ROOT).trim().replaceAll("[.!?]+$", "").replaceAll("^please ", "").replaceAll(" please$", "");
        Matcher m = SET.matcher(s);
        if (m.matches()) {
            int value = Integer.parseInt(m.group(2));
            if (value <= 100) return new Command(m.group(1).equals("volume") ? Action.VOLUME_SET : Action.BRIGHTNESS_SET, value);
        }
        if (s.matches("(volume up|increase (?:the )?(?:media )?volume|(?:turn )?(?:the )?volume up|louder|make it louder)")) return new Command(Action.VOLUME_UP, 0);
        if (s.matches("(volume down|decrease (?:the )?(?:media )?volume|(?:turn )?(?:the )?volume down|quieter|make it quieter)")) return new Command(Action.VOLUME_DOWN, 0);
        if (s.matches("(mute|mute (?:the )?(?:media )?volume)")) return new Command(Action.VOLUME_SET, 0);
        if (s.matches("(brightness up|increase (?:the )?(?:screen )?brightness|brighter|make it brighter)")) return new Command(Action.BRIGHTER, 0);
        if (s.matches("(brightness down|decrease (?:the )?(?:screen )?brightness|dimmer|dim (?:the )?screen|make it dimmer)")) return new Command(Action.DIMMER, 0);
        if (s.matches("(restart|reboot)(?: (?:my|the) (?:phone|device))?|(?:open|show) (?:the )?(?:power|restart) menu")) return new Command(Action.POWER_MENU, 0);
        if (s.matches("(dance|dance for me|let's dance|do a dance)")) return new Command(Action.DANCE, 0);
        if (s.matches("(wave|wave hello|flap|flap your wings|fly)")) return new Command(Action.WAVE, 0);
        if (s.matches("(rest|sleep|take a break|stop moving)")) return new Command(Action.REST, 0);
        return new Command(Action.CHAT, 0);
    }
    public String reply(String input) {
        String raw = input.trim();
        String s = raw.toLowerCase(Locale.ROOT).replaceAll("[.!?]+$", "");
        String previous = last;
        last = raw.length() > 150 ? raw.substring(0, 150) : raw;
        if (s.startsWith("my name is ") && raw.length() > 11) {
            userName = raw.substring(11).replaceAll("[.!?]+$", "").trim();
            if (userName.length() > 30) userName = userName.substring(0, 30);
            return "Nice to meet you, " + userName + "!";
        }
        if (s.contains("my name") && !userName.isEmpty()) return "Your name is " + userName + "!";
        if (s.matches("hi|hello|hey|good morning|good evening")) return "Hello" + (userName.isEmpty() ? "" : ", " + userName) + "! BonziOld is here!";
        if (s.contains("your name") || s.equals("who are you")) return "I'm BonziOld, your little green companion!";
        if (s.contains("how are you")) return "I'm feeling chirpy! Want to see me flap my wings?";
        if (s.contains("thank")) return "You're welcome!";
        if (s.contains("remember") || s.contains("what did i say")) return previous.isEmpty() ? "We're just getting to know each other." : "You last told me: " + previous;
        if (s.contains("sad") || s.contains("lonely") || s.contains("upset")) return "That sounds difficult. Want to tell me what happened?";
        if (s.contains("joke")) return "Why did the parrot sit on the computer? To keep an eye on the mouse!";
        if (s.contains("bye") || s.contains("good night")) return "See you later! I'll be right here when you need me.";
        if (s.contains("help") || s.contains("what can you do")) return "I can talk, dance, flap my wings, and change media volume or screen brightness. Try asking me!";
        if (s.contains("love you")) return "Thanks for being kind to a little bird!";
        String[] replies = {"Tell me a little more about that.", "Interesting! What do you think about it?", "I'm listening. What's on your mind?", "I'm still learning to chat, but I'm happy to keep you company."};
        return replies[(fallback++) % replies.length];
    }
}
