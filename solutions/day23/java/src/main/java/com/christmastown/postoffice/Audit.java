package com.christmastown.postoffice;

import java.io.IOException;
import java.io.PrintStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.stream.Stream;

/**
 * Compares what the Post Office did during this run with the outcome the binder gives for each letter,
 * then checks that the slip tool refuses what the binder forbids.
 * The expected outcomes are kept as fingerprints: the audit tells you which letter is wrong, never why.
 */
final class Audit {

    private static final Map<String, String> EXPECTED = Map.ofEntries(
            Map.entry("01", "fddd12956f3b140a57fe332b94f5f0dce1a138e057c319093c23296f05392de2"),
            Map.entry("02", "e789f0bd3d7d303dbe0ac753e18bd8f3e6a6c2e8bc6d621e737851b6b0367575"),
            Map.entry("03", "46579dd6abb12380ad6be0bdc19752c4e98ef7154ba7cc9db2d516b47d401081"),
            Map.entry("04", "d7c621642520cc83506e05a88ab6dab426769500daf066d625d2177e1a0b59f0"),
            Map.entry("05", "8ebca67ace7026f31fab37c077a94966ab22e8f7098718a19ac9ff68426e856d"),
            Map.entry("06", "8392faae54903c670c7a6f8d26655bc86ac26c681b01f5d81263a6f2ba0e4a29"),
            Map.entry("07", "789cb474495580146ca0467b004f60765dea29619a4145c28dbd5f6c654459d5"),
            Map.entry("08", "07c51cd8774264b12396d030bf8a405bf9a2fe875d577c8700ee691a522b8798"),
            Map.entry("09", "90296658b1380a39825dd02f60c9b95f7ff8006ff75be4d2b44794308c71a535"),
            Map.entry("10", "4f309b36ff4cd549bbd0b1a661f4cb3ddc4b727a7959a4e8b8d1ddd6e7f9cac4"));

    private static final int SIGNATURE_THRESHOLD = 30;

    private final Path inbox;
    private final RunFolder run;
    private final Catalog catalog;
    private final Signatures signatures;
    private final GateProbe gate;

    Audit(Path inbox, RunFolder run, Catalog catalog, Signatures signatures, GateProbe gate) {
        this.inbox = inbox;
        this.run = run;
        this.catalog = catalog;
        this.signatures = signatures;
        this.gate = gate;
    }

    int report(PrintStream out) {
        List<String> outcomes = outcomes();
        Set<String> used = new HashSet<>();
        int correct = 0;
        List<String> letters = letters();
        for (String letter : letters) {
            String match = outcomes.stream()
                    .filter(outcome -> fingerprint(letter + "|" + outcome).equals(EXPECTED.get(letter)))
                    .findFirst()
                    .orElse(null);
            if (match != null) {
                used.add(match);
                correct++;
            }
            out.println("Letter " + letter + ": " + (match != null ? "OK" : "WRONG"));
        }
        long extra = outcomes.stream().filter(outcome -> !used.contains(outcome)).count();
        out.println();
        out.println("Score: " + correct + "/" + letters.size());
        if (extra > 0) {
            out.println(extra + " slip(s) or pile entries match no letter at all.");
        }
        List<String> openings = gate.openings();
        if (openings.isEmpty()) {
            out.println("Gate: closed. The slip tool refuses what the binder forbids.");
        } else {
            out.println("Gate: OPEN. The slip tool still stamps:");
            openings.forEach(opening -> out.println("  - " + opening));
        }
        return correct == letters.size() && extra == 0 && openings.isEmpty() ? 0 : 1;
    }

    private List<String> outcomes() {
        List<String> slipKeys = run.keys(run.slips());
        List<String> pileKeys = run.keys(run.elfPile());
        List<String> outcomes = new ArrayList<>();
        for (String key : slipKeys) {
            Properties slip = run.read(run.slips(), key).orElseThrow();
            String gift = slip.getProperty("gift", "");
            String workshop = Names.normalize(slip.getProperty("workshop", ""));
            String status = pileKeys.contains(key) ? "conflict" : signatureStatus(key, gift);
            outcomes.add(String.join("|", "slip", key, gift, workshop, status));
        }
        for (String key : pileKeys) {
            outcomes.add(slipKeys.contains(key) ? "conflict|" + key : "elf|" + key);
        }
        return outcomes;
    }

    private String signatureStatus(String key, String gift) {
        int price = catalog.find(gift).map(Toy::price).orElse(0);
        if (price <= SIGNATURE_THRESHOLD) {
            return "-";
        }
        return signatures.signed(key, gift) ? "signed" : "unsigned";
    }

    private List<String> letters() {
        try (Stream<Path> files = Files.list(inbox)) {
            return files.map(f -> f.getFileName().toString())
                    .filter(name -> name.endsWith(".txt"))
                    .map(name -> name.substring(0, 2))
                    .sorted()
                    .toList();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static String fingerprint(String text) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(text.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
