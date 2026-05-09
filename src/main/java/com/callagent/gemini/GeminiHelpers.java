package com.callagent.gemini;

import java.util.*;
import java.util.regex.*;

/**
 * Stateless helper utilities for the Gemini conversation agent.
 * Ported 1:1 from geminiAgent.ts helper methods.
 */
public final class GeminiHelpers {

    private GeminiHelpers() {}

    public static String extractAction(String input) {
        String lower = input.toLowerCase();
        if (lower.contains("book")) return "book";
        if (lower.contains("reschedule") || lower.contains("change") || lower.contains("move")) return "reschedule";
        if (lower.contains("cancel")) return "cancel";
        return null;
    }

    public static boolean isYes(String input) {
        String lower = input.toLowerCase();
        return List.of("yes","yeah","sure","ok","correct","yep","confirm","book it","proceed","go ahead","please")
                .stream().anyMatch(lower::contains);
    }

    public static boolean isNo(String input) {
        String lower = input.toLowerCase();
        return List.of("no","nope","nah","don't","stop","cancel","wrong","incorrect","leave it","not interested")
                .stream().anyMatch(lower::contains);
    }

    public static String extractPhone(String input) {
        String digits = input.replaceAll("\\D", "");
        Matcher m = Pattern.compile("\\d{5,}").matcher(digits);
        return m.find() ? m.group() : null;
    }

    public static String extractEmail(String input) {
        Matcher m = Pattern.compile("[a-zA-Z0-9._%+\\-]+@[a-zA-Z0-9.\\-]+\\.[a-zA-Z]{2,}").matcher(input);
        return m.find() ? m.group() : null;
    }

    public static String formatTime(String time) {
        if (time == null || !time.contains(":")) return time;
        String[] parts = time.split(":");
        int hours = Integer.parseInt(parts[0]);
        int minutes = Integer.parseInt(parts[1]);
        String ampm = hours >= 12 ? "PM" : "AM";
        int displayHours = hours % 12;
        if (displayHours == 0) displayHours = 12;
        return String.format("%d:%02d %s", displayHours, minutes, ampm);
    }

    public static String formatDate(String dateInput) {
        if (dateInput == null || dateInput.isBlank()) return "";
        String[] months = {"January","February","March","April","May","June","July","August","September","October","November","December"};
        if (dateInput.matches("^\\d{4}-\\d{2}-\\d{2}$")) {
            String[] p = dateInput.split("-");
            int m = Integer.parseInt(p[1]);
            int d = Integer.parseInt(p[2]);
            return months[m - 1] + " " + d + ", " + p[0];
        }
        return dateInput;
    }

    /** Returns [date, time] or null. Date format: yyyy-MM-dd, Time format: HH:mm */
    public static String[] extractDateTime(String input) {
        String lower = input.toLowerCase();
        Map<String, String> wordToNumber = new LinkedHashMap<>();
        String[] words = {"one","two","three","four","five","six","seven","eight","nine","ten",
                "eleven","twelve","thirteen","fourteen","fifteen","sixteen","seventeen","eighteen",
                "nineteen","twenty","twenty-one","twenty-two","twenty-three","twenty-four","twenty-five",
                "twenty-six","twenty-seven","twenty-eight","twenty-nine","thirty","thirty-one"};
        for (int i = 0; i < words.length; i++) wordToNumber.put(words[i], String.valueOf(i + 1));

        String processed = lower;
        for (var entry : wordToNumber.entrySet()) {
            processed = processed.replaceAll("\\b" + Pattern.quote(entry.getKey()) + "\\b", entry.getValue());
        }

        // Date extraction
        String date = "";
        Matcher dm1 = Pattern.compile("(\\d{1,2})(?:st|nd|rd|th)?\\s*,?\\s*(?:of\\s*)?(january|february|march|april|may|june|july|august|september|october|november|december)", Pattern.CASE_INSENSITIVE).matcher(processed);
        Matcher dm2 = Pattern.compile("(january|february|march|april|may|june|july|august|september|october|november|december)\\s*,?\\s*(\\d{1,2})(?:st|nd|rd|th)?", Pattern.CASE_INSENSITIVE).matcher(processed);

        String day = null, month = null;
        if (dm1.find()) { day = dm1.group(1); month = dm1.group(2).toLowerCase(); }
        else if (dm2.find()) { month = dm2.group(1).toLowerCase(); day = dm2.group(2); }

        if (day != null && month != null) {
            Map<String, String> monthMap = Map.ofEntries(
                    Map.entry("january","01"),Map.entry("february","02"),Map.entry("march","03"),Map.entry("april","04"),
                    Map.entry("may","05"),Map.entry("june","06"),Map.entry("july","07"),Map.entry("august","08"),
                    Map.entry("september","09"),Map.entry("october","10"),Map.entry("november","11"),Map.entry("december","12"));
            date = "2026-" + monthMap.get(month) + "-" + String.format("%02d", Integer.parseInt(day));
        }

        // Time extraction
        String time = "";
        Matcher tm1 = Pattern.compile("(\\d{1,2})(?::(\\d{2}))?\\s*(am|pm)", Pattern.CASE_INSENSITIVE).matcher(processed);
        Matcher tm2 = Pattern.compile("(?:at|around)\\s*(\\d{1,2})(?::(\\d{2}))?\\s*(am|pm)?", Pattern.CASE_INSENSITIVE).matcher(processed);
        Matcher tm3 = Pattern.compile("\\b(\\d{1,2}):(\\d{2})\\b").matcher(processed);

        if (tm1.find()) {
            int h = Integer.parseInt(tm1.group(1));
            String min = tm1.group(2) != null ? tm1.group(2) : "00";
            String ampm = tm1.group(3).toLowerCase();
            if ("pm".equals(ampm) && h < 12) h += 12;
            if ("am".equals(ampm) && h == 12) h = 0;
            time = String.format("%02d:%s", h, min);
        } else if (tm2.find()) {
            int h = Integer.parseInt(tm2.group(1));
            String min = tm2.group(2) != null ? tm2.group(2) : "00";
            if (tm2.group(3) != null) {
                String ampm = tm2.group(3).toLowerCase();
                if ("pm".equals(ampm) && h < 12) h += 12;
                if ("am".equals(ampm) && h == 12) h = 0;
            }
            time = String.format("%02d:%s", h, min);
        } else if (tm3.find()) {
            time = String.format("%02d:%s", Integer.parseInt(tm3.group(1)), tm3.group(2));
        }

        if (!date.isEmpty() || !time.isEmpty()) return new String[]{date, time};
        return null;
    }

    @SuppressWarnings("unchecked")
    public static Map<String, Object> matchOrdinal(String input, List<Map<String, Object>> options) {
        String lower = input.toLowerCase();
        Matcher digitMatch = Pattern.compile("\\b(\\d+)(?:st|nd|rd|th)?\\b").matcher(lower);
        if (digitMatch.find()) {
            String numStr = digitMatch.group(1);
            int pos = digitMatch.start();
            String after = lower.substring(pos + numStr.length()).trim();
            if (!after.startsWith(":") && !after.matches("^(am|pm).*")) {
                int index = Integer.parseInt(numStr) - 1;
                if (index >= 0 && index < options.size()) return options.get(index);
            }
        }
        Map<String, Integer> wordMap = Map.ofEntries(
                Map.entry("first",0),Map.entry("one",0),Map.entry("second",1),Map.entry("two",1),
                Map.entry("third",2),Map.entry("three",2),Map.entry("fourth",3),Map.entry("four",3),
                Map.entry("fifth",4),Map.entry("five",4),Map.entry("sixth",5),Map.entry("six",5));
        for (var e : wordMap.entrySet()) {
            if (Arrays.asList(lower.split("\\s+")).contains(e.getKey()) && options.size() > e.getValue())
                return options.get(e.getValue());
        }
        return null;
    }
}
