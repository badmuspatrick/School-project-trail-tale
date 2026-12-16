package com.example.trailtales.models;

// One mission card in the Child Mode game on the waymarker page.
// number: 1, 2, 3... (shown as "Mission 1 of 4")
// icon:   a fun emoji picked from the mission's words, e.g. an ear for "listen"
// text:   one or two short sentences from the waymarker's child description
// Records: https://docs.oracle.com/en/java/javase/21/language/records.html
public record ChildMission(int number, String icon, String text) {
}
