package com.github.ik.notes.export;

import com.github.ik.utils.StringUtils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Utility class for formatting and validating file name templates with dynamic date placeholders.
 * <p>
 * Supports placeholders in the {@code {date:pattern}} format (e.g., {@code output-{date:ddMMyyyyHHmmss}.xlsx})
 * using {@link DateTimeFormatter} patterns. Also works with static file names without placeholders.
 * </p>
 */
public final class FileNameFormatter {

    /**
     * Matches placeholders like {@code {date:pattern}}.
     */
    private static final Pattern DATE_TOKEN = Pattern.compile("\\{date:([^}]*)}");

    /**
     * Characters prohibited in file names across common file systems (Windows, Linux, macOS).
     */
    private static final Pattern INVALID_FILENAME_CHARS = Pattern.compile("[\\\\/:*?\"<>|]");

    private FileNameFormatter() {
        // Prevent instantiation of utility class
    }

    /**
     * Validates a file name template before saving or using it.
     * <p>
     * Checks that the template is not blank, all curly braces are properly balanced,
     * all date patterns are valid, and the evaluated file name does not contain
     * illegal file system characters.
     * </p>
     *
     * @param template the file name template to validate
     * @throws IllegalArgumentException if the template is null, blank, has unbalanced braces,
     *                                  contains an invalid date pattern, or produces illegal file name characters
     */
    public static void validate(String template) {
        if (StringUtils.isBlank(template)) {
            throw new IllegalArgumentException("File name template must not be null or blank.");
        }

        // 1. Ensure curly braces are balanced and not nested
        validateBraces(template);

        // 2. Evaluate a sample file name to verify {date:...} syntax and detect unknown placeholders
        String testFileName = format(template);

        // 3. Ensure the resulting file name does not contain illegal file system characters
        Matcher invalidCharMatcher = INVALID_FILENAME_CHARS.matcher(testFileName);
        if (invalidCharMatcher.find()) {
            throw new IllegalArgumentException(
                    String.format("Evaluated file name '%s' contains an illegal character '%s'. " +
                                    "Avoid using \\ / : * ? \" < > | in static text and date patterns.",
                            testFileName, invalidCharMatcher.group())
            );
        }
    }

    /**
     * Evaluates the given file name template by replacing {@code {date:pattern}} placeholders
     * with the current date and time.
     *
     * @param template the file name template (e.g., {@code "output-{date:ddMMyyyyHHmmss}.xlsx"})
     * @return the formatted file name, or {@code null} if the input template is {@code null}
     * @throws IllegalArgumentException if braces are unbalanced, an unknown placeholder is used,
     *                                  or the date pattern is invalid
     */
    public static String format(String template) {
        if (template == null) {
            return null;
        }

        // Validate braces if any curly brace is present; otherwise, return static string immediately
        if (template.indexOf('{') != -1 || template.indexOf('}') != -1) {
            validateBraces(template);
        } else {
            return template;
        }

        Matcher matcher = DATE_TOKEN.matcher(template);
        StringBuffer result = new StringBuffer();
        LocalDateTime now = LocalDateTime.now();

        while (matcher.find()) {
            String datePattern = matcher.group(1);
            DateTimeFormatter formatter = parseFormatter(datePattern);

            String formattedDate = now.format(formatter);
            matcher.appendReplacement(result, Matcher.quoteReplacement(formattedDate));
        }
        matcher.appendTail(result);

        String evaluated = result.toString();

        // If curly braces still remain after replacing {date:...}, an unsupported placeholder was used
        if (evaluated.indexOf('{') != -1 || evaluated.indexOf('}') != -1) {
            throw new IllegalArgumentException(
                    String.format("Invalid placeholder syntax in template '%s'. " +
                                    "Use {date:pattern} to insert a date, e.g., {date:ddMMyyyyHHmmss}.",
                            template)
            );
        }

        return evaluated;
    }

    /**
     * Verifies that all opening curly braces '{' have matching closing braces '}',
     * there are no stray closing braces, and braces are not nested.
     *
     * @param template the template string to check
     * @throws IllegalArgumentException if braces are unbalanced or nested
     */
    private static void validateBraces(String template) {
        boolean insideBrace = false;
        int openIndex = -1;

        for (int i = 0; i < template.length(); i++) {
            char c = template.charAt(i);
            if (c == '{') {
                if (insideBrace) {
                    throw new IllegalArgumentException(
                            String.format("Nested curly braces are not allowed (position %d in template '%s').",
                                    i + 1, template)
                    );
                }
                insideBrace = true;
                openIndex = i;
            } else if (c == '}') {
                if (!insideBrace) {
                    throw new IllegalArgumentException(
                            String.format("Unmatched closing brace '}' without an opening brace (position %d in template '%s').",
                                    i + 1, template)
                    );
                }
                insideBrace = false;
            }
        }

        if (insideBrace) {
            throw new IllegalArgumentException(
                    String.format("Unclosed curly brace '{' (position %d in template '%s').",
                            openIndex + 1, template)
            );
        }
    }

    /**
     * Parses and validates a {@link DateTimeFormatter} pattern.
     *
     * @param datePattern the date/time pattern string
     * @return a compiled {@link DateTimeFormatter}
     * @throws IllegalArgumentException if the pattern is blank or invalid
     */
    private static DateTimeFormatter parseFormatter(String datePattern) {
        if (StringUtils.isBlank(datePattern)) {
            throw new IllegalArgumentException(
                    "Date pattern inside {date:} must not be empty. Example: {date:ddMMyyyyHHmmss}."
            );
        }
        try {
            return DateTimeFormatter.ofPattern(datePattern);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(
                    String.format("Invalid date pattern '%s': %s. Use standard pattern letters such as yyyy, MM, dd, HH, mm, ss.",
                            datePattern, e.getMessage()), e
            );
        }
    }
}
