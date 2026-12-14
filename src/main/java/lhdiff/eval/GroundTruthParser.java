package lhdiff.eval;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

/**
 * Reads a ground-truth XML file in the instructor's format:
 *
 *   <TEST NAME="..." FILE="Foo.java">
 *     <VERSION NUMBER="1"> ... </VERSION>          (lines being tracked; ignored)
 *     <VERSION NUMBER="2">
 *       <LOCATION ORIG="5" NEW="7" />             (line 5 of Foo_1.java is line 7 of Foo_2.java)
 *     </VERSION>
 *   </TEST>
 *
 * VERSION k (k >= 2) compares Foo_1.java against Foo_k.java.
 * Entries inside XML comments are skipped automatically by the parser.
 */
public class GroundTruthParser {

    /** One expected mapping: line oldLine of the old file should map to newLine (-1 = deleted). */
    public static class Expected {
        public final int oldLine;
        public final int newLine;

        public Expected(int oldLine, int newLine) {
            this.oldLine = oldLine;
            this.newLine = newLine;
        }
    }

    /** All expected mappings for one pair of files (Foo_1.java vs Foo_k.java). */
    public static class FilePair {
        public final File oldFile;
        public final File newFile;
        public final List<Expected> expected = new ArrayList<>();

        public FilePair(File oldFile, File newFile) {
            this.oldFile = oldFile;
            this.newFile = newFile;
        }
    }

    /** Parses one XML file into one FilePair per VERSION (skipping VERSION 1). */
    public static List<FilePair> parse(File xmlFile) throws Exception {
        DocumentBuilder builder = DocumentBuilderFactory.newInstance().newDocumentBuilder();
        Document doc = builder.parse(xmlFile);

        Element test = doc.getDocumentElement();
        String fileName = test.getAttribute("FILE");           // e.g. "asdf.java"
        int dot = fileName.lastIndexOf('.');
        String base = fileName.substring(0, dot);              // "asdf"
        String ext = fileName.substring(dot);                  // ".java"
        File dir = xmlFile.getParentFile();

        List<FilePair> pairs = new ArrayList<>();
        NodeList versions = test.getElementsByTagName("VERSION");
        for (int v = 0; v < versions.getLength(); v++) {
            Element version = (Element) versions.item(v);
            int number = Integer.parseInt(version.getAttribute("NUMBER"));
            if (number == 1) {
                continue;   // version 1 just lists the tracked lines mapped to themselves
            }

            FilePair pair = new FilePair(
                    new File(dir, base + "_1" + ext),
                    new File(dir, base + "_" + number + ext));

            NodeList locations = version.getElementsByTagName("LOCATION");
            for (int i = 0; i < locations.getLength(); i++) {
                Element loc = (Element) locations.item(i);
                pair.expected.add(new Expected(
                        Integer.parseInt(loc.getAttribute("ORIG").trim()),
                        Integer.parseInt(loc.getAttribute("NEW").trim())));
            }
            pairs.add(pair);
        }
        return pairs;
    }
}