package com.example.trailtales.services;

public class AccessCodeParser {

    private static final String WAYMARKER_PATH = "/waymarker/";

    public static String extractAccessCode(String scannedText) {
        if (scannedText == null) {
            return "";
        }

        String text = scannedText.trim();
        int position = text.indexOf(WAYMARKER_PATH);

        if (position == -1) {
            return text;
        }

        return text.substring(position + WAYMARKER_PATH.length());
    }
}
