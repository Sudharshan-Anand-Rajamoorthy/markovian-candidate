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
    private HashSet<Character> distinctAlphabets;
    private float alpha;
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
        this.distinctAlphabets = getDistinctCharacters(s);
        this.S = distinctAlphabets.size();

        // Count all circular substrings of length k and length k + 1.
        for (int i = 0; i < s.length(); i++) {
            String gramK = circularSubstring(s, i, k);
            kGrams.put(gramK, kGrams.getOrDefault(gramK, 0) + 1);

            String gramKPlus1 = circularSubstring(s, i, k + 1);
            kPlus1Grams.put(gramKPlus1, kPlus1Grams.getOrDefault(gramKPlus1, 0) + 1);
        }
    }

    
    // additive smoothing constructor
    public MarkovModel(int k, String s, float alpha) {
        if (k < 0) {
            throw new IllegalArgumentException("Order k must be non-negative.");
        }
        if (s == null || s.length() == 0) {
            throw new IllegalArgumentException("Training text must not be empty.");
        }

        this.k = k;
        this.alpha = alpha;
        this.kGrams = new TreeMap<String, Integer>();
        this.kPlus1Grams = new TreeMap<String, Integer>();

        this.distinctAlphabets = getDistinctCharacters(s);
        this.S = distinctAlphabets.size();
        
        // circular substrings of length k and length k + 1.
        for (int i = 0; i < s.length(); i++) {
            String gramK = circularSubstring(s, i, k);
            kGrams.put(gramK, kGrams.getOrDefault(gramK, 0) + 1);

            String gramKPlus1 = circularSubstring(s, i, k + 1);
            kPlus1Grams.put(gramKPlus1, kPlus1Grams.getOrDefault(gramKPlus1, 0) + 1);
        }
    }

    // Returns a substring of given length starting at start, wrapping around s.
    public static String circularSubstring(String s, int start, int k) {
        StringBuilder sb = new StringBuilder();
        int n = s.length();
        for (int j = 0; j < k; j++) {
            sb.append(s.charAt((start + j) % n));
        }
        return sb.toString();
    }

    // Returns the order k of this Markov model.
    public int order() {
        return k;
    }

    public static HashSet<Character> getDistinctCharacters(String s){
        
        HashSet<Character> distinctAlphabets = new HashSet<>();
        for(int i=0;i<s.length();i++){
            distinctAlphabets.add(s.charAt(i));
        }

        return distinctAlphabets;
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

    public double additive(String s){
        if (s == null || s.length()!=k+1){
            throw new IllegalArgumentException("String length must be k+1");
        }

        String context = s.substring(0,k);
        int countContext = kGrams.getOrDefault(context, 0);
        int countWhole = kPlus1Grams.getOrDefault(s, 0);

        return (double) (countWhole + alpha) / (countContext + (alpha*S) );

         
    }

    // Returns a string representation showing S and all k-gram / (k+1)-gram counts.
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("S = ").append(S).append("\n");
        sb.append("distinct characters: ").append(distinctAlphabets).append("\n");
        for (Map.Entry<String, Integer> entry : kGrams.entrySet()) {
            sb.append("\"").append(entry.getKey()).append("\" ").append(entry.getValue()).append("\n");
        }
        for (Map.Entry<String, Integer> entry : kPlus1Grams.entrySet()) {
            sb.append("\"").append(entry.getKey()).append("\" ").append(entry.getValue()).append("\n");
        }
        return sb.toString();
    }

    // driver method
    public static void main(String[] args) {
        int k = 3;
        float a = 1;
        String s = "aabcabaacaac";
        MarkovModel model1 = new MarkovModel(k, s);    //trainin part
        MarkovModel model2 = new MarkovModel(k, s,a);  // ''
        System.out.println(model1);
        System.out.printf("%.4f\n", model1.laplace("aaab"));   //fit checks
        System.out.printf("%.4f\n", model1.laplace("baac"));   //
        System.out.printf("%.4f\n", model1.laplace("ccca"));   //
        System.out.printf("%.4f\n", model2.additive("ccca"));  //
        System.out.printf("alpha value used in additive smoothing: %.2f \n",model2.alpha);

    }
}
