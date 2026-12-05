import java.util.HashSet;
import java.util.Map;
import java.util.TreeMap;

/**
 * A k-th order Markov model built from a circular training text.
 * Stores counts of k-character contexts and (k+1)-character substrings
 * and computes Laplace-smoothed probabilities.
 */
public class MarkovModel {
    private int k;
    private int S;
    private TreeMap<String, Integer> kGrams;
    private TreeMap<String, Integer> kPlus1Grams;

    // Builds a Markov model of order k from the given training string s.
    public MarkovModel(int k, String s) {
        if (k < 0) {
            throw new IllegalArgumentException("Order k must be non-negative.");
        }
        if (s == null || s.length() == 0) {
            throw new IllegalArgumentException("Training text must not be empty.");
        }

        this.k = k;
        this.kGrams = new TreeMap<String, Integer>();
        this.kPlus1Grams = new TreeMap<String, Integer>();

        // Count how many distinct characters appear in s (alphabet size S).
        HashSet<Character> alphabet = new HashSet<Character>();
        for (int i = 0; i < s.length(); i++) {
            alphabet.add(s.charAt(i));
        }
        this.S = alphabet.size();

        // Count all circular substrings of length k and length k + 1.
        for (int i = 0; i < s.length(); i++) {
            String gramK = circularSubstring(s, i, k);
            kGrams.put(gramK, kGrams.getOrDefault(gramK, 0) + 1);

            String gramKPlus1 = circularSubstring(s, i, k + 1);
            kPlus1Grams.put(gramKPlus1, kPlus1Grams.getOrDefault(gramKPlus1, 0) + 1);
        }
    }

    // Returns a substring of given length starting at start, wrapping around s.
    public static String circularSubstring(String s, int start, int length) {
        StringBuilder sb = new StringBuilder();
        int n = s.length();
        for (int j = 0; j < length; j++) {
            sb.append(s.charAt((start + j) % n));
        }
        return sb.toString();
    }

    // Returns the order k of this Markov model.
    public int order() {
        return k;
    }

    // Returns the Laplace-smoothed probability estimate for a (k+1)-character string.
    public double laplace(String s) {
        if (s == null || s.length() != k + 1) {
            throw new IllegalArgumentException("String length must be k + 1.");
        }
        String context = s.substring(0, k);
        int countContext = kGrams.getOrDefault(context, 0);
        int countWhole = kPlus1Grams.getOrDefault(s, 0);
        return (double) (countWhole + 1) / (countContext + S);
    }

    // Returns a string representation showing S and all k-gram / (k+1)-gram counts.
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("S = ").append(S).append("\n");
        for (Map.Entry<String, Integer> entry : kGrams.entrySet()) {
            sb.append("\"").append(entry.getKey()).append("\" ").append(entry.getValue()).append("\n");
        }
        for (Map.Entry<String, Integer> entry : kPlus1Grams.entrySet()) {
            sb.append("\"").append(entry.getKey()).append("\" ").append(entry.getValue()).append("\n");
        }
        return sb.toString();
    }

    // Simple test client matching the assignment example.
    public static void main(String[] args) {
        int k = 2;
        String s = "aabcabaacaac";
        MarkovModel model = new MarkovModel(k, s);
        System.out.println(model);
        System.out.printf("%.4f\n", model.laplace("aac"));
        System.out.printf("%.4f\n", model.laplace("aaa"));
        System.out.printf("%.4f\n", model.laplace("aab"));
    }
}
