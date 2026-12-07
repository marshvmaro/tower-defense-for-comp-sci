package autograder;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Checks that GAME-DESIGN.md (in the project's top folder) is filled in. */
@DisplayName("Game design document is filled in")
class DesignDocTest {

    private static final Path DOC = Path.of("GAME-DESIGN.md");
    private static final String PLACEHOLDER = "(write here)";

    private static List<String> lines() throws IOException {
        assertTrue(Files.exists(DOC), "GAME-DESIGN.md is missing from the project's top folder (next to pom.xml).");
        return Files.readAllLines(DOC);
    }

    @Test
    @DisplayName("every (write here) is replaced")
    void placeholdersReplaced() throws IOException {
        List<String> lines = lines();
        int left = 0;
        int firstLine = -1;
        for (int i = 0; i < lines.size(); i++) {
            if (lines.get(i).contains(PLACEHOLDER)) {
                left++;
                if (firstLine < 0) {
                    firstLine = i + 1;
                }
            }
        }
        assertTrue(left == 0, left + " line(s) in GAME-DESIGN.md still say " + PLACEHOLDER
                + ". The first one is line " + firstLine + ". Replace each one with your own words.");
    }

    @Test
    @DisplayName("the MVP lists at least 3 requirements")
    void mvpHasThreeRequirements() throws IOException {
        boolean inMvp = false;
        int items = 0;
        for (String line : lines()) {
            String t = line.trim();
            if (t.startsWith("## ")) {
                inMvp = t.toUpperCase().contains("MVP");
                continue;
            }
            if (inMvp && t.matches("^(\\d+[.)]|[-*])\\s+\\S.*") && !t.contains(PLACEHOLDER)) {
                items++;
            }
        }
        assertTrue(items >= 3, "The MVP section of GAME-DESIGN.md should list at least 3 requirements "
                + "(numbered lines like \"1. The player moves left and right\"). Found " + items + ".");
    }
}
