COS 226 Programming Assignment: The Markovian Candidate
=========================================================

Files Included
--------------
- MarkovModel.java : Builds a k-th order circular Markov model from a training
                     string, tracks alphabet size S, counts k-grams and
                     (k+1)-grams, and computes Laplace-smoothed probabilities.
- BestModel.java   : Builds two Markov models from two training files, evaluates
                     one or more test files, prints average log likelihoods and
                     their difference, and prints the 10 positions with the
                     largest |l1[i] - l2[i]|.
- In.java          : Simple file reader providing In(filename) and readAll()
                     (included so the project compiles and runs without needing
                     stdlib.jar; omit if using COS 226's stdlib.jar).
- data/            : Sample text files from the assignment prompt for quick
                     testing (bush-quote.txt, kerry-quote.txt,
                     train_example.txt, test_example.txt).

How to Compile and Run
----------------------
    javac *.java
    java MarkovModel
    java BestModel 2 data/bush-quote.txt data/kerry-quote.txt data/bush-quote.txt data/kerry-quote.txt

Time and Space Analysis
-----------------------
Let N1 and N2 be the lengths (in characters) of the two training texts,
let M be the length of a test text, let k be the order of the Markov model,
and let U be the number of distinct k-grams and (k+1)-grams in the training text
(at most 2 * N).

1. MarkovModel construction:
   - Time: For each of the N positions in the training string, we build two
     substrings of length k and k+1 in O(k) time and insert/update them in a
     TreeMap. Each TreeMap lookup/update takes O(k log U) time (since string
     comparisons take up to O(k) time). Total construction time is O(N * k log U).
     (For small constant k such as k = 2..10, this is roughly O(N log N).)
   - Space: We store at most N distinct k-grams and N distinct (k+1)-grams,
     each of length k or k+1, plus a HashSet of up to S distinct characters.
     Total space is O(U * k), which is at most O(N * k).

2. laplace(s):
   - Time: Performs two TreeMap lookups on strings of length k and k+1, taking
     O(k log U) time.

3. BestModel classification (for a test file of length M):
   - Computing log likelihoods: At each of the M positions, we extract a
     circular (k+1)-gram in O(k) time and call laplace() on both models in
     O(k log(U1 + U2)) time. Total time is O(M * k log N).
   - Finding the top 10 differences: We do 10 simple linear scans over the
     arrays of length M, taking O(10 * M) = O(M) time.
   - Space: Arrays grams[], l1[], l2[], and used[] store M entries, using
     O(M * k) space.

Effectiveness of the Technique
------------------------------
Strengths:
- Simple and language-independent: It does not require a dictionary, grammar
  rules, or part-of-speech taggers. It automatically captures punctuation,
  capitalization, word endings, and favorite short phrases.
- Laplace smoothing prevents zero probabilities: Without "+ 1" and "+ S", a
  single unseen (k+1)-gram in the test text would give probability 0 (and log
  probability -infinity), ruining the whole comparison.
- Average log likelihood normalizes for length: Dividing by M lets us compare
  short quotes and long speeches fairly.

Limitations and Weaknesses:
- Sensitivity to k: If k is too small (e.g., k = 0 or 1), the model only
  captures basic letter frequencies and misses speaking style. If k is too
  large, almost every (k+1)-gram in a test quote is unseen, so Laplace smoothing
  dominates and the models become noisy. Moderate values (around k = 4 to 7
  for full debate transcripts) tend to work best.
- Topic bias vs. style: If one candidate talked more about a specific topic
  (like "Iraq" or "tax") in the training debates and a test quote happens to
  mention that topic, the model may classify by topic rather than speaking style.
- Character-level vs. word-level: Modeling character by character misses
  longer-range sentence structure and word meaning.
- Circular wrap-around and Laplace dilution: Wrapping the end of a short test
  quote back to the start creates artificial transitions. Also, adding S to the
  denominator when S includes rare symbols (digits, punctuation) slightly
  shrinks probabilities when training counts are small.
