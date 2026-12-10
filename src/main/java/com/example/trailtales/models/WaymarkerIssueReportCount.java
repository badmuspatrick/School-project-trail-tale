package com.example.trailtales.models;

public record WaymarkerIssueReportCount(
        Long waymarkerId,
        String accessCode,
        String waymarkerName,
        Integer totalReportCount
) {

}
