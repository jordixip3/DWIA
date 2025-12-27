package com.dwia.analysis;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Engine to identify credential leaks and sensitive patterns in Dark Web
 * content.
 */
public class LeakDetectionEngine {

    // Regex for Email:Password pattern (common in combo lists)
    private static final String COMBO_REGEX = "([a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,6})[:|;,\\s]([^\\s]{4,64})";

    // Regex for potential API Keys or Hashes
    private static final String HASH_REGEX = "\\b([a-fA-F0-9]{32,64})\\b";

    public List<LeakMatch> scanContent(String content, String targetDomain) {
        List<LeakMatch> matches = new ArrayList<>();

        // Email:Pass matching
        Pattern comboPattern = Pattern.compile(COMBO_REGEX);
        Matcher matcher = comboPattern.matcher(content);

        while (matcher.find()) {
            String email = matcher.group(1);
            String password = matcher.group(2);

            // If domain matches target (e.g. @company.com) or if targetDomain is null (all
            // leaks)
            if (targetDomain == null || email.toLowerCase().contains(targetDomain.toLowerCase())) {
                matches.add(new LeakMatch(email, password, "Credential Leak", determineSeverity(password)));
            }
        }

        return matches;
    }

    private String determineSeverity(String password) {
        // AI/ML Logic simulation: Higher severity for longer passwords or unique
        // patterns
        if (password.length() > 12)
            return "HIGH";
        if (password.length() > 8)
            return "MEDIUM";
        return "LOW";
    }

    public static class LeakMatch {
        public String identifier;
        public String data;
        public String type;
        public String severity;

        public LeakMatch(String identifier, String data, String type, String severity) {
            this.identifier = identifier;
            this.data = data;
            this.type = type;
            this.severity = severity;
        }

        @Override
        public String toString() {
            return String.format("[%s] Found %s for %s (Data: %s)", severity, type, identifier, data);
        }
    }
}
