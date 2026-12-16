package com.example.trailtales.services;

import org.junit.jupiter.api.Test;

import static com.example.trailtales.services.AccessCodeParser.extractAccessCode;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class AccessCodeParserTests {

    @Test
    void directAccessCodeReturnsUnchanged() {
        String accessCode = "ABC123";
        String returnedCode = extractAccessCode(accessCode);

        assertEquals(accessCode, returnedCode);
    }

    @Test
    void waymarkerURLReturnsAccessCode() {
        String waymarkerURL = "https://trailtales.example/waymarker/ABC123";
        String returnedCode = extractAccessCode(waymarkerURL);

        assertEquals("ABC123", returnedCode);
    }

    @Test
    void paddedAccessCodeReturnsCorrectCode() {
        String inputCode = "     ABC123   ";
        String returnedCode = extractAccessCode(inputCode);

        assertEquals("ABC123", returnedCode);
    }

    @Test
    void irrelevantLinkReturnsUnchanged() {
        String irrelevantLink = "www.amazon.co.uk/itemexample";
        String returnedLink = extractAccessCode(irrelevantLink);

        assertEquals(irrelevantLink, returnedLink);
    }

    @Test
    void nullReturnsAsEmptyString() {
        assertEquals("", extractAccessCode(null));
    }
}
