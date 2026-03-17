import java.io.File;
import java.io.FileOutputStream;
import java.io.PrintStream;
import java.io.IOException;
import java.io.FileNotFoundException;
import java.util.Set;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.nio.file.Files;

public class CYK_Algorithm {
    /**
     * Main method to parse the input file and later run the CYK algorithm
     * 
     * @param args
     * @throws IOException
     */
    public static void main(String[] args) throws IOException {
        try {

            // write to output file
            File file = new File("output.txt");
            FileOutputStream fos = new FileOutputStream(file);
            PrintStream ps = new PrintStream(fos);
            PrintStream originalOut = System.out;
            System.setOut(ps);

            // read input file
            Path filePath = Paths.get("input.txt");
            List<String> lines = Files.readAllLines(filePath);

            // get number of grammars in file
            int num_gram = Integer.parseInt(lines.get(0));
            int read_line = 2;

            // loop for each grammar
            for (int grammar = 0; grammar < num_gram; grammar++) {

                HashMap<String, ArrayList<String>> grammarRules = new HashMap<>();

                // save start symbol of grammar
                String startSymbol = lines.get(read_line);
                startSymbol = startSymbol.split("-->")[0].trim();

                // parsing begins

                // parse for productions
                while (read_line < lines.size()) {
                    if (lines.get(read_line).equals("")) {
                        read_line = read_line + 2;
                        break;
                    }
                    grammarRules = parseGrammar(lines, read_line, grammarRules);
                    read_line++;
                }
                System.out.println();

                // parse for input strings
                List<String> inputStrings = new ArrayList<>();

                while (read_line < lines.size()) {
                    if (lines.get(read_line).equals("")) {
                        read_line++;
                        break;
                    }
                    String line = lines.get(read_line);
                    inputStrings.add(line);
                    read_line++;
                }

                // perform CYK for each input in inputStrings
                for (String input : inputStrings) {
                    CYK(grammarRules, input, startSymbol);
                }
                System.out.println();
            }

            System.setOut(originalOut);
            ps.close();

        } catch (FileNotFoundException e) {
            System.out.println("File not found");
        }
    }

    /**
     * Method to parse the productions rules in the input file
     * 
     * @param lines        list of lines in the input file
     * @param read_line    the current line
     * @param grammarRules the map of grammar rules
     * @return
     */
    public static HashMap<String, ArrayList<String>> parseGrammar(List<String> lines, int read_line,
            HashMap<String, ArrayList<String>> grammarRules) {
        String line = lines.get(read_line);
        System.out.println(line);
        String[] parts = line.split("-->");
        String lhs = parts[0].trim();
        String rhs = parts[1].trim();

        // parts[1] = RHS, parts[0] = LHS We'll store in hmap like {RHS, (LHS, LHS)}
        if (grammarRules.containsKey(rhs)) {
            grammarRules.get(rhs).add(lhs);
        } else {
            ArrayList<String> lhsList = new ArrayList<>();
            lhsList.add(lhs);
            grammarRules.put(rhs, lhsList);
        }
        return grammarRules;
    }

    /**
     * Method to validate if a string contains the start symbol at the end of the
     * CYK algorithm
     * 
     * @param table       the CYK table of size nxn where n is input size
     * @param input       the input string to be validated
     * @param startSymbol the start symbol of the grammar
     */
    public static void validString(Set<String>[][] table, String input, String startSymbol) {
        if (table[0][table.length - 1].contains(startSymbol)) {
            System.out.println(input + " is in the language defined by the above grammar");
        } else {
            System.out.println(input + " is NOT in the language defined by the above grammar");
        }
    }

    /**
     * Heart of the algorithm, CYK implementation
     * 
     * @param grammarRules the Hashmap of grammar rules
     * @param input        the input string to be parsed
     * @param startSymbol  the start symbol of the grammar
     */
    public static void CYK(HashMap<String, ArrayList<String>> grammarRules,
            String input, String startSymbol) {

        int n = input.length();
        Set<String>[][] table = initTable(n);

        // iterate substrings from 1 to n
        for (int length = 1; length <= n; length++) {
            // iterating through starting positions
            for (int i = 0; i < n - length + 1; i++) {
                int j = i + length - 1;
                // base case (terminals)
                if (length == 1) {
                    String cur_letter = String.valueOf(input.charAt(i));
                    for (String key : grammarRules.keySet()) {
                        if (key.equals(cur_letter)) {
                            for (String lhs : grammarRules.get(key)) {
                                table[i][i].add(lhs);
                            }
                        }
                    }
                } else {
                    // of the form A -> BC, so we want to see if B and C can be found in the table
                    for (int k = i; k < j; k++) {
                        for (String rhs : grammarRules.keySet()) {
                            for (String lhs : grammarRules.get(rhs)) {
                                if (table[i][k].contains(rhs.substring(0, 1))
                                        && table[k + 1][j].contains(rhs.substring(1, 2))) {
                                    table[i][j].add(lhs);
                                }
                            }
                        }

                    }
                }
            }
        }
        // validate each substring
        validString(table, input, startSymbol);
    }

    /**
     * Initializes a CYK table of size n x n.
     * 
     * @param n size of the input string (table size)
     * @return initialized CYK table
     */
    public static Set<String>[][] initTable(int n) {
        @SuppressWarnings("unchecked")
        Set<String>[][] table = new Set[n][n];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                table[i][j] = new HashSet<>();
            }
        }
        return table;
    }
}