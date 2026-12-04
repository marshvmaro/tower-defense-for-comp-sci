import java.io.File;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.xml.parsers.DocumentBuilderFactory;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

/**
 * Autograder helper: decides whether ONE graded item passed, by reading the
 * JUnit results Maven wrote to target/surefire-reports/.
 *
 * The workflow runs "mvn test" once, then calls this file once per graded
 * item, so every item gets its own points:
 *
 *   java .github/autograde/CheckTest.java "TemperatureConverterTest#describeCold"
 *
 * Selectors:
 *   ClassName                 every test in that class must pass (at least one must exist)
 *   ClassName#a+b             the listed test methods must exist and pass
 *   others:autograder         every test OUTSIDE the "autograder" package must pass
 *                             (used for the capstone's student-written tests)
 *   package:game>=3           at least 3 tests directly in package "game" (not its
 *                             sub-packages), and every one of them must pass
 *   A & B                     both selectors must pass
 *
 * Exit code 0 = earn the points, 1 = no points. Students: don't edit this file.
 */
public class CheckTest {

    static final class Result {
        String className;   // fully qualified, e.g. todo.TaskTest
        String method;      // e.g. markDoneSetsDone
        String status;      // PASS, FAIL, ERROR, SKIPPED
        String message;
    }

    public static void main(String[] args) throws Exception {
        if (args.length < 1 || args.length > 2) {
            System.out.println("Usage: java CheckTest.java <selector> [reportsDir]");
            System.exit(2);
        }
        List<Result> results = readReports(new File(args.length > 1 ? args[1] : "target/surefire-reports"));
        if (results == null) {
            System.out.println("NO TEST RESULTS FOUND.");
            System.out.println("Your code probably didn't compile. Open the 'Build and run all tests' step");
            System.out.println("in the Actions log (or run the tests in VS Code) and fix the first error.");
            System.exit(1);
        }
        List<String> lines = new ArrayList<>();
        boolean ok = evaluateAll(args[0], results, lines);
        for (String line : lines) {
            System.out.println(line);
        }
        System.exit(ok ? 0 : 1);
    }

    /** Reads every TEST-*.xml surefire report. Returns null if there are none. */
    static List<Result> readReports(File dir) throws Exception {
        File[] files = dir.listFiles((d, name) -> name.startsWith("TEST-") && name.endsWith(".xml"));
        if (files == null || files.length == 0) {
            return null;
        }
        List<Result> results = new ArrayList<>();
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        for (File f : files) {
            Document doc = factory.newDocumentBuilder().parse(f);
            NodeList cases = doc.getElementsByTagName("testcase");
            for (int i = 0; i < cases.getLength(); i++) {
                Element tc = (Element) cases.item(i);
                Result r = new Result();
                r.className = tc.getAttribute("classname");
                r.method = cleanName(tc.getAttribute("name"));
                r.status = "PASS";
                r.message = "";
                for (String tag : new String[] {"failure", "error", "skipped"}) {
                    NodeList bad = tc.getElementsByTagName(tag);
                    if (bad.getLength() > 0) {
                        Element e = (Element) bad.item(0);
                        r.status = tag.equals("failure") ? "FAIL" : tag.equals("error") ? "ERROR" : "SKIPPED";
                        String msg = e.getAttribute("message");
                        if (msg.isEmpty()) {
                            msg = e.getAttribute("type");
                        }
                        r.message = msg;
                        break;
                    }
                }
                results.add(r);
            }
        }
        return results;
    }

    /** "markDone()" or "markDone()[1]" -> "markDone" */
    static String cleanName(String name) {
        int paren = name.indexOf('(');
        return (paren >= 0 ? name.substring(0, paren) : name).trim();
    }

    static String simpleName(String className) {
        return className.substring(className.lastIndexOf('.') + 1);
    }

    /** "A & B" means both A and B must pass. */
    static boolean evaluateAll(String selector, List<Result> results, List<String> out) {
        boolean ok = true;
        for (String part : selector.split("&")) {
            ok &= evaluate(part.trim(), results, out);
        }
        return ok;
    }

    /** Evaluates one selector. Adds human-readable lines to "out". */
    static boolean evaluate(String selector, List<Result> results, List<String> out) {
        List<Result> chosen = new ArrayList<>();
        boolean ok = true;

        if (selector.startsWith("package:")) {
            String spec = selector.substring("package:".length());
            int min = 1;
            int ge = spec.indexOf(">=");
            if (ge >= 0) {
                min = Integer.parseInt(spec.substring(ge + 2).trim());
                spec = spec.substring(0, ge).trim();
            }
            for (Result r : results) {
                int dot = r.className.lastIndexOf('.');
                String pkg = dot < 0 ? "" : r.className.substring(0, dot);
                if (pkg.equals(spec)) {
                    chosen.add(r);
                }
            }
            if (chosen.size() < min) {
                out.add("FAIL  Found " + chosen.size() + " test(s) in package " + spec + " (src/test/java/"
                        + spec.replace('.', '/') + "). You need at least " + min + ".");
                ok = false;
            }
        } else if (selector.startsWith("others:")) {
            String excluded = selector.substring("others:".length()) + ".";
            for (Result r : results) {
                if (!r.className.startsWith(excluded)) {
                    chosen.add(r);
                }
            }
            if (chosen.isEmpty()) {
                out.add("FAIL  No tests of your own were found.");
                return false;
            }
        } else {
            String cls = selector;
            String[] methods = null;
            int hash = selector.indexOf('#');
            if (hash >= 0) {
                cls = selector.substring(0, hash);
                methods = selector.substring(hash + 1).split("\\+");
            }
            Map<String, Result> byMethod = new LinkedHashMap<>();
            for (Result r : results) {
                if (simpleName(r.className).equals(cls)) {
                    byMethod.put(r.method, r);
                }
            }
            if (methods == null) {
                chosen.addAll(byMethod.values());
                if (chosen.isEmpty()) {
                    out.add("FAIL  No tests ran in " + cls + ".");
                    return false;
                }
            } else {
                for (String m : methods) {
                    Result r = byMethod.get(m);
                    if (r == null) {
                        out.add("FAIL  " + cls + "." + m + " did not run (was it renamed or deleted?)");
                        ok = false;
                    } else {
                        chosen.add(r);
                    }
                }
            }
        }

        for (Result r : chosen) {
            String label = simpleName(r.className) + "." + r.method;
            if (r.status.equals("PASS")) {
                out.add("PASS  " + label);
            } else {
                ok = false;
                String msg = r.message.replaceAll("\\s+", " ").trim();
                if (msg.length() > 400) {
                    msg = msg.substring(0, 400) + "...";
                }
                out.add(r.status + "  " + label + (msg.isEmpty() ? "" : "  ->  " + msg));
            }
        }
        return ok;
    }
}
