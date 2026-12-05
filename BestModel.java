/**
 * Classifies test text files between two speakers/models using k-th order
 * Markov models and prints the 10 positions with the largest difference in
 * log probability.
 *
 * Usage: java BestModel k train1.txt train2.txt test1.txt [test2.txt ...]
 */
public class BestModel {

    // Replaces all whitespace characters in a string with ordinary spaces.
    private static String cleanWhitespace(String s) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (Character.isWhitespace(c)) {
                sb.append(' ');
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    public static void main(String[] args) {
        if (args.length < 4) {
            System.out.println("Usage: java BestModel <k> <model1File> <model2File> <testFile1> ...");
            return;
        }

        int k = Integer.parseInt(args[0]);

        String train1 = new In(args[1]).readAll();
        String train2 = new In(args[2]).readAll();

        MarkovModel model1 = new MarkovModel(k, train1);
        MarkovModel model2 = new MarkovModel(k, train2);

        // Evaluate each test file provided on the command line.
        for (int f = 3; f < args.length; f++) {
            String filename = args[f];
            String text = new In(filename).readAll();
            int n = text.length();

            if (n == 0) {
                System.out.println(filename + " (empty file)");
                continue;
            }

            String[] grams = new String[n];
            double[] l1 = new double[n];
            double[] l2 = new double[n];

            double sum1 = 0.0;
            double sum2 = 0.0;

            for (int i = 0; i < n; i++) {
                String gram = MarkovModel.circularSubstring(text, i, k + 1);
                grams[i] = gram;
                l1[i] = Math.log(model1.laplace(gram));
                l2[i] = Math.log(model2.laplace(gram));
                sum1 += l1[i];
                sum2 += l2[i];
            }

            double avg1 = sum1 / n;
            double avg2 = sum2 / n;
            double diff = avg1 - avg2;

            System.out.printf("%s %.4f %.4f %+.4f\n", filename, avg1, avg2, diff);

            // Find and print the 10 positions with the largest |l1[i] - l2[i]|.
            int topCount = Math.min(10, n);
            boolean[] used = new boolean[n];

            for (int count = 0; count < topCount; count++) {
                int bestIndex = -1;
                double bestAbsDiff = -1.0;

                for (int i = 0; i < n; i++) {
                    if (!used[i]) {
                        double absDiff = Math.abs(l1[i] - l2[i]);
                        if (absDiff > bestAbsDiff) {
                            bestAbsDiff = absDiff;
                            bestIndex = i;
                        }
                    }
                }

                used[bestIndex] = true;
                double pointDiff = l1[bestIndex] - l2[bestIndex];
                System.out.printf(" \"%s\" %.3f %.3f %+.3f\n",
                        cleanWhitespace(grams[bestIndex]),
                        l1[bestIndex],
                        l2[bestIndex],
                        pointDiff);
            }
        }
    }
}
