package io.github.pedroodesu.copilot.agent;

/** Removes Markdown marks, which a terminal shows as they are. */
final class PlainText {

    private PlainText() {
    }

    static String of(String text) {
        if (text == null) {
            return "";
        }
        return text
                // Code fences, horizontal rules and table separator lines
                .replaceAll("(?m)^[ \\t]*```.*(\\R|$)", "")
                .replaceAll("(?m)^[ \\t]*(-{3,}|\\*{3,}|\\|?[ \\t:]*-{3,}[-| \\t:]*)[ \\t]*(\\R|$)", "")
                // Headings and list bullets
                .replaceAll("(?m)^[ \\t]*#{1,6}[ \\t]+", "")
                .replaceAll("(?m)^([ \\t]*)[*+][ \\t]+", "$1- ")
                // Table rows
                .replaceAll("(?m)^[ \\t]*\\|[ \\t]*(.*?)[ \\t]*\\|[ \\t]*$", "$1")
                // Links, bold, italic and inline code. Underscores stay: ON_HOLD
                .replaceAll("\\[([^\\]\\n]+)\\]\\(([^)\\n]+)\\)", "$1 ($2)")
                .replaceAll("\\*\\*([^\\n]+?)\\*\\*", "$1")
                .replaceAll("(?<![\\w*])\\*(?=\\S)([^*\\n]+?)(?<=\\S)\\*(?![\\w*])", "$1")
                .replace("`", "")
                .strip();
    }
}
