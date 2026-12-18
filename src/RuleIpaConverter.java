import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Scanner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class RuleIpaConverter {

    private static final String ZED_TOKEN = "<zed>";
    private static final String ZED_CHAR = "\uE000";

    private static class Rule {
        final Pattern pattern;
        final String replacement;

        Rule(Pattern pattern, String replacement) {
            this.pattern = pattern;
            this.replacement = replacement;
        }
    }

    private static class Language {
        final Locale locale;
        final List<Rule> rules = new ArrayList<>();
        final Map<String, String> table = new HashMap<>();
        int maxKeyLength = 1;

        Language(Locale locale) {
            this.locale = locale;
        }
    }

    private static Language load(Path dir, String code, Locale locale) throws IOException {
        Language lang = new Language(locale);

        Path rulesFile = dir.resolve(code + ".txt");
        if (Files.exists(rulesFile)) {
            loadRules(rulesFile, lang);
        }

        Path csvFile = dir.resolve(code + ".csv");
        if (!Files.exists(csvFile)) {
            throw new IOException("File not found: " + csvFile.toAbsolutePath());
        }
        loadTable(csvFile, lang);
        return lang;
    }

    private static String clean(String line, boolean first) {
        if (first && line.startsWith("\uFEFF")) {
            line = line.substring(1);
        }
        return line.replace(ZED_TOKEN, ZED_CHAR);
    }

    private static void loadTable(Path file, Language lang) throws IOException {
        List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        for (int i = 0; i < lines.size(); i++) {
            String line = clean(lines.get(i), i == 0).trim();
            if (line.isEmpty() || line.equalsIgnoreCase("Orth,Phon")) {
                continue;
            }
            String[] parts = line.split(",", 2);
            if (parts.length < 2) {
                continue;
            }
            lang.table.put(parts[0], parts[1]);
            lang.maxKeyLength = Math.max(lang.maxKeyLength, parts[0].length());
        }
    }

    private static void loadRules(Path file, Language lang) throws IOException {
        Map<String, String> macros = new LinkedHashMap<>();
        List<String> ruleLines = new ArrayList<>();

        List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        for (int i = 0; i < lines.size(); i++) {
            String line = clean(lines.get(i), i == 0).trim();
            if (line.isEmpty() || line.startsWith("%")) {
                continue;
            }
            if (line.startsWith("::") && line.contains("=") && !line.contains("->")) {
                int eq = line.indexOf('=');
                String name = line.substring(0, eq).trim();
                String body = line.substring(eq + 1).trim();
                macros.put(name, "(?:" + body + ")");
            } else {
                ruleLines.add(line);
            }
        }

        for (String line : ruleLines) {
            int arrow = line.indexOf("->");
            if (arrow < 0) {
                continue;
            }

            String from = line.substring(0, arrow).trim();
            String rest = line.substring(arrow + 2);
            String to = rest;
            String context = "";
            int slash = rest.indexOf('/');
            if (slash >= 0) {
                to = rest.substring(0, slash);
                context = rest.substring(slash + 1);
            }
            to = to.trim();
            if (to.equals("0")) {
                to = "";
            }

            String left = "";
            String right = "";
            context = context.trim();
            if (!context.isEmpty()) {
                int underscore = context.indexOf('_');
                left = context.substring(0, underscore).trim();
                right = context.substring(underscore + 1).trim();
            }

            for (Map.Entry<String, String> macro : macros.entrySet()) {
                left = left.replace(macro.getKey(), macro.getValue());
                right = right.replace(macro.getKey(), macro.getValue());
            }
            left = left.replace("#", "^");
            right = right.replace("#", "$");

            StringBuilder regex = new StringBuilder();
            if (!left.isEmpty()) {
                regex.append("(?<=").append(left).append(")");
            }
            regex.append(Pattern.quote(from));
            if (!right.isEmpty()) {
                regex.append("(?=").append(right).append(")");
            }

            lang.rules.add(new Rule(
                    Pattern.compile(regex.toString()),
                    Matcher.quoteReplacement(to)));
        }
    }

    private static String convertWord(String word, Language lang) {
        String w = word.toLowerCase(lang.locale);

        for (Rule rule : lang.rules) {
            w = rule.pattern.matcher(w).replaceAll(rule.replacement);
        }

        StringBuilder sb = new StringBuilder();
        int i = 0;
        while (i < w.length()) {
            boolean found = false;
            for (int len = Math.min(lang.maxKeyLength, w.length() - i); len >= 1; len--) {
                String phoneme = lang.table.get(w.substring(i, i + len));
                if (phoneme != null) {
                    sb.append(phoneme);
                    i += len;
                    found = true;
                    break;
                }
            }
            if (!found) {
                sb.append(w.charAt(i));
                i++;
            }
        }
        return sb.toString();
    }

    public static String convert(String text, Language lang) {
        Matcher m = Pattern.compile("\\p{L}+").matcher(text);
        StringBuffer sb = new StringBuffer();
        while (m.find()) {
            m.appendReplacement(sb, Matcher.quoteReplacement(convertWord(m.group(), lang)));
        }
        m.appendTail(sb);
        return sb.toString();
    }
    private static final Map<String, String> ALPHABETS = Map.of(
            "tr", "abcçdefgğhıijklmnoöprsştuüvyzâîû",
            "de", "abcdefghijklmnopqrstuvwxyzäöüß",
            "en", "abcdefghijklmnopqrstuvwxyz");

    private static String findInvalid(String text, String code, Locale locale) {
        String alphabet = ALPHABETS.get(code);
        for (char c : text.toLowerCase(locale).toCharArray()) {
            if (Character.isLetter(c) && alphabet.indexOf(c) < 0) {
                return String.valueOf(c);
            }
        }
        return null;
    }

    public static void main(String[] args) throws Exception {
        PrintStream out = new PrintStream(System.out, true, "UTF-8");
        Path dir = Paths.get(System.getProperty("rules", "."));

        Map<String, Language> languages = new HashMap<>();
        try {
            languages.put("tr", load(dir, "tur", new Locale("tr", "TR")));
            languages.put("de", load(dir, "deu", Locale.GERMAN));
            languages.put("en", load(dir, "eng", Locale.ENGLISH));
        } catch (IOException e) {
            out.println("Could not load rule files: " + e.getMessage());
            out.println("Put deu.txt, deu.csv and tur.csv in the working directory, "
                    + "or pass -Drules=<directory>.");
            return;
        }

        if (args.length >= 2) {
            Language lang = languages.get(args[0].toLowerCase());
            if (lang == null) {
                out.println("Language must be 'en', 'tr' or 'de'.");
                return;
            }
            StringBuilder text = new StringBuilder();
            for (int k = 1; k < args.length; k++) {
                text.append(args[k]).append(' ');
            }
            String invalid = findInvalid(text.toString(), args[0].toLowerCase(), lang.locale);
            if (invalid != null) {
                out.println("Error: '" + invalid + "' is not a letter of language '" + args[0].toLowerCase() + "'.");
                return;
            }
            out.println("/" + convert(text.toString().trim(), lang) + "/");
            return;
        }

        Scanner scanner = new Scanner(System.in, "UTF-8");
        String code = "tr";
        out.println("IPA converter (rule files) - type 'en', 'tr' or 'de' to switch language, 'q' to quit.");
        while (true) {
            out.print("[" + code + "]> ");
            if (!scanner.hasNextLine()) {
                break;
            }
            String line = scanner.nextLine().trim();
            if (line.isEmpty()) {
                continue;
            }
            if (line.equalsIgnoreCase("q") || line.equalsIgnoreCase("quit")) {
                break;
            }
            if (line.equalsIgnoreCase("tr") || line.equalsIgnoreCase("de") || line.equalsIgnoreCase("en")) {
                code = line.toLowerCase();
                out.println("Language: " + code);
                continue;
            }
            String invalid = findInvalid(line, code, languages.get(code).locale);
            if (invalid != null){
                out.println("Error: '"+invalid+"' is not a letter of language'"+code+"'.");
                continue;
            }
            out.println("/" + convert(line, languages.get(code)) + "/");
        }
    }
}