package com.example.trailtales.services;

import com.example.trailtales.models.ChildMission;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

// Turns a waymarker's child description into small "missions" for the Child Mode game,
// so children read one short instruction at a time instead of a whole paragraph.
//
// The rule is simple:
//   - every instruction ("Look at the bark.") starts a new mission
//   - a question ("Does it remind you of a map?") joins the mission before it
// So "Look at the bark. Does it remind you of a map?" becomes ONE mission.
//
// AI-GENERATED (Claude Code, Claude Opus 5.5): the rules that turn sentences into missions and the regex that
// splits the sentences.
// Code review by Patrick:
// - I checked that fromDescription is called from WaymarkerController (to show the missions) and
//   ChildChallengeService (to work out the points), so both use the same number of missions.
// - I ran ChildMissionsTests (6 tests) and compared the missions on the page with the waymarker's description.
// - Error handling: a missing or blank description gives an empty list, and a question that comes first is kept.
//
// Static methods (no Spring bean needed), the same style as AccessCodeParser.
public final class ChildMissions {

    private ChildMissions() {
    }

    public static List<ChildMission> fromDescription(String description) {
        List<ChildMission> missions = new ArrayList<>();

        if (description == null || description.isBlank()) {
            return missions;
        }

        List<String> missionTexts = new ArrayList<>();

        for (String sentence : splitIntoSentences(description)) {
            boolean isQuestion = sentence.endsWith("?");

            // A question joins the mission before it. Anything else starts a new mission.
            if (isQuestion && !missionTexts.isEmpty()) {
                int last = missionTexts.size() - 1;
                missionTexts.set(last, missionTexts.get(last) + " " + sentence);
            } else {
                missionTexts.add(sentence);
            }
        }

        for (int i = 0; i < missionTexts.size(); i++) {
            String text = missionTexts.get(i);
            missions.add(new ChildMission(i + 1, pickIcon(text), text));
        }

        return missions;
    }

   
    // Regex lookaround reference: https://www.regular-expressions.info/lookaround.html
    static List<String> splitIntoSentences(String text) {
        List<String> sentences = new ArrayList<>();

        for (String sentence : text.strip().split("(?<=[.!?])\\s+")) {
            if (!sentence.isBlank()) {
                sentences.add(sentence.strip());
            }
        }

        return sentences;
    }

    // Picks an emoji that matches what the child is asked to do.
    // The checks go from most specific to least specific, so "count the sounds you can hear"
    // gets the ear (listening) rather than the eyes.
    static String pickIcon(String text) {
        String words = text.toLowerCase(Locale.UK);

        if (words.contains("listen") || words.contains("hear") || words.contains("sound")) {
            return "👂";
        }
        if (words.contains("count") || words.contains("how many")) {
            return "🔢";
        }
        if (words.contains("tell") || words.contains("share")) {
            return "💬";
        }
        if (words.contains("spot") || words.contains("find") || words.contains("look for")) {
            return "🔍";
        }
        if (words.contains("touch") || words.contains("feel")) {
            return "✋";
        }
        return "👀";
    }
}
