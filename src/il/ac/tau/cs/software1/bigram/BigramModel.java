package il.ac.tau.cs.software1.bigram;


import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Locale;

public class BigramModel {
    public static final int MAX_VOCABULARY_SIZE = 14500;
    public static final String VOC_FILE_SUFFIX = ".voc";
    public static final String COUNTS_FILE_SUFFIX = ".counts";
    public static final String SOME_NUM = "some_num";
    public static final int ELEMENT_NOT_FOUND = -1;

    String[] mVocabulary;
    int[][] mBigramCounts;

    // DO NOT CHANGE THIS !!!
    public void initModel(String fileName) throws IOException {
        mVocabulary = buildVocabularyIndex(fileName);
        mBigramCounts = buildCountsArray(fileName, mVocabulary);
    }

    ///////////////////////////////////////////////////////////////////////////
    // Helper methods - already implemented for you. Use them!
    ///////////////////////////////////////////////////////////////////////////

    /*
     * Converts a single token (a whitespace-free piece of text from the file)
     * into the form in which it is stored in the vocabulary:
     *   - a token with at least one English letter  -> the token in lowercase
     *   - a token made only of digits (an integer)  -> SOME_NUM
     *   - anything else is not a legal word         -> null
     *
     * @pre: token != null
     */
    public static String normalizeWord(String token) {
        boolean hasLetter = false;
        boolean allDigits = !token.isEmpty();
        for (int i = 0; i < token.length(); i++) {
            char c = token.charAt(i);
            if ((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z')) {
                hasLetter = true;
            }
            if (c < '0' || c > '9') {
                allDigits = false;
            }
        }
        if (hasLetter) {
            return token.toLowerCase(Locale.ROOT);
        }
        if (allDigits) {
            return SOME_NUM;
        }
        return null;
    }

    /*
     * @pre: vocabulary != null
     * @post: $ret = the index of word in vocabulary, or ELEMENT_NOT_FOUND if
     * word is null or does not appear in it
     */
    public static int findIndex(String[] vocabulary, String word) {
        if (word == null) {
            return ELEMENT_NOT_FOUND;
        }
        for (int i = 0; i < vocabulary.length; i++) {
            if (word.equals(vocabulary[i])) {
                return i;
            }
        }
        return ELEMENT_NOT_FOUND;
    }

    ///////////////////////////////////////////////////////////////////////////
    // Questions 1 - 5: implement these
    ///////////////////////////////////////////////////////////////////////////

    /*
     * @post: mVocabulary = prev(mVocabulary)
     * @post: mBigramCounts = prev(mBigramCounts)
     */
    public String[] buildVocabularyIndex(String fileName) throws IOException { // Question 1
        // TODO: implement
        BufferedReader bufferedReader = new BufferedReader(new FileReader(fileName));
        String line;
        String[] tokens;
        String[] normStrings = new String[MAX_VOCABULARY_SIZE];
        String normWord;
        int i = 0;
        while ((line = bufferedReader.readLine()) != null && (i < MAX_VOCABULARY_SIZE)) {
            tokens = line.trim().split("\\s+");
            for(String token : tokens) {
                normWord = normalizeWord(token); 
                if ((normWord != null) && (findIndex(normStrings, normWord) == ELEMENT_NOT_FOUND)) {
                    normStrings[i] = normWord;
                    i++;
                    if (i == MAX_VOCABULARY_SIZE) {break;}
                }
            }
        }
        bufferedReader.close();
        String[] ans = new String[i];
        System.arraycopy(normStrings, 0, ans, 0, i);
        return ans;
    }

    /*
     * @post: mVocabulary = prev(mVocabulary)
     * @post: mBigramCounts = prev(mBigramCounts)
     */
    public int[][] buildCountsArray(String fileName, String[] vocabulary) throws IOException { // Question 2
        // TODO: implement
        BufferedReader bufferedReader = new BufferedReader(new FileReader(fileName));
        String line;
        String[] tokens;
        int n;
        int x;
        int y;
        int voc_len = vocabulary.length;
        
        int[][] count = new int[voc_len][voc_len];
        for (int j = 0; j < voc_len; j++){
            for (int k = 0; k < voc_len; k++) {
                count[j][k] = 0;
            }
        }
        
        while ((line = bufferedReader.readLine()) != null) {
            tokens = line.trim().split("\\s+");
            n = tokens.length;
            for (int i = 0 ; i < n-1 ; i++) {
                x = findIndex(vocabulary, normalizeWord(tokens[i]));
                y = findIndex(vocabulary, normalizeWord(tokens[i+1]));
                if (x != ELEMENT_NOT_FOUND && y != ELEMENT_NOT_FOUND){count[x][y]++;}
            }
        }
        
        bufferedReader.close();
        return count;
    }

    /*
     * @pre: the method initModel was called (the language model is initialized)
     * @pre: fileName is a legal file path
     */
    public void saveModel(String fileName) throws IOException { // Question 3
        // TODO: implement
        String voc_file_name = fileName + VOC_FILE_SUFFIX;
        String counts_file_name = fileName + COUNTS_FILE_SUFFIX;
        BufferedWriter v_bufferedWriter = new BufferedWriter(new FileWriter(voc_file_name));
        BufferedWriter c_bufferedWriter = new BufferedWriter(new FileWriter(counts_file_name));
        String line_separator = "\n";

        v_bufferedWriter.write(mVocabulary.length + " words" + line_separator);
        for (int i = 0 ; i < mVocabulary.length ; i++) {
            v_bufferedWriter.write(i + "," + mVocabulary[i] + line_separator);
        }
        v_bufferedWriter.close();

        for (int j = 0 ; j < mVocabulary.length ; j++) {
            for (int k = 0 ; k < mVocabulary.length ; k++) {
                if (mBigramCounts[j][k] != 0) {
                    c_bufferedWriter.write(j + "," + k  + ":" + mBigramCounts[j][k] + line_separator);
                }
            }
        }
        c_bufferedWriter.close();
    }

    /*
     * @pre: fileName is a legal file path
     */
    public void loadModel(String fileName) throws IOException { // Question 4
        // TODO: implement
        BufferedReader vocReader = new BufferedReader(new FileReader(fileName + VOC_FILE_SUFFIX));
        String firstLine = vocReader.readLine();
        String[] firstSplit = firstLine.split(" ");
        int n = Integer.parseInt(firstSplit[0]);
        mVocabulary = new String[n];
        String line;
        while ((line = vocReader.readLine()) != null) {
            String[] lineParts = line.split(",", 2);
            int i = Integer.parseInt(lineParts[0]);
            mVocabulary[i] = lineParts[1];
            }
        vocReader.close();
        mBigramCounts = new int[n][n];
        BufferedReader countsReader = new BufferedReader(new FileReader(fileName + COUNTS_FILE_SUFFIX));
        while ((line = countsReader.readLine()) != null) {
            String[] lineParts = line.split("[,:]");
            int j = Integer.parseInt(lineParts[0]);
            int k = Integer.parseInt(lineParts[1]);
            int l = Integer.parseInt(lineParts[2]);
            mBigramCounts[j][k] = l;
            }
        countsReader.close();
    }

    /*
     * @pre: sentence is in lowercase
     * @pre: the method initModel was called (the language model is initialized)
     * @pre: each two words in the sentence are separated with a single space
     * @post: if sentence is probable, according to the model, $ret = true, else, $ret = false
     */
    public boolean isLegalSentence(String sentence) { // Question 5
        // TODO: implement
        if (sentence.isEmpty()){
            return true;
        }
        String [] word_list = sentence.split(" ");
        if (word_list.length == 1){
            return (getWordIndex(word_list[0]) != ELEMENT_NOT_FOUND);
            }
        for (int i = 0; i < word_list.length - 1; i++){
            if(getBigramCount(word_list[i], word_list[i+1]) == 0){
                return false;
            }
        }
        return true;
    }

    ///////////////////////////////////////////////////////////////////////////
    // Queries on the model - already implemented for you.
    // They start working once Questions 1 - 2 are done.
    ///////////////////////////////////////////////////////////////////////////

    /*
     * @pre: word is in lowercase
     * @pre: the method initModel was called (the language model is initialized)
     * @post: $ret = -1 if word is not in vocabulary, otherwise $ret = the index of word in vocabulary
     */
    public int getWordIndex(String word) {
        return findIndex(mVocabulary, word);
    }

    /*
     * @pre: word1, word2 are in lowercase
     * @pre: the method initModel was called (the language model is initialized)
     * @post: $ret = the count for the bigram <word1, word2>. if one of the words does not
     * exist in the vocabulary, $ret = 0
     */
    public int getBigramCount(String word1, String word2) {
        int index1 = getWordIndex(word1);
        int index2 = getWordIndex(word2);
        if (index1 == ELEMENT_NOT_FOUND || index2 == ELEMENT_NOT_FOUND) {
            return 0;
        }
        return mBigramCounts[index1][index2];
    }

    /*
     * @pre: word is in lowercase, and is in mVocabulary
     * @pre: the method initModel was called (the language model is initialized)
     * @post: $ret = the word with the lowest vocabulary index that appears most frequently after word
     * (if a bigram starting with word was never seen, $ret will be null)
     */
    public String getMostFrequentProceeding(String word) {
        int[] row = mBigramCounts[getWordIndex(word)];
        int best = ELEMENT_NOT_FOUND;
        for (int i = 0; i < row.length; i++) {
            if (row[i] > 0 && (best == ELEMENT_NOT_FOUND || row[i] > row[best])) {
                best = i;
            }
        }
        return best == ELEMENT_NOT_FOUND ? null : mVocabulary[best];
    }

    /*
     * @pre: arr1.length = arr2.length
     * @post: if arr1 or arr2 are only filled with zeros, $ret = -1, otherwise calculates CosineSim
     */
    public static double calcCosineSim(int[] arr1, int[] arr2) {
        double dot = 0;
        double norm1 = 0;
        double norm2 = 0;
        for (int i = 0; i < arr1.length; i++) {
            dot += (double) arr1[i] * arr2[i];
            norm1 += (double) arr1[i] * arr1[i];
            norm2 += (double) arr2[i] * arr2[i];
        }
        if (norm1 == 0 || norm2 == 0) {
            return -1;
        }
        return dot / (Math.sqrt(norm1) * Math.sqrt(norm2));
    }

    /*
     * @pre: word is in vocabulary
     * @pre: the method initModel was called (the language model is initialized)
     * @post: $ret = w implies that w is the word with the largest cosineSimilarity(vector for word, vector for w)
     * among all the other words in vocabulary (the lowest index wins a tie)
     */
    public String getClosestWord(String word) {
        int wordIndex = getWordIndex(word);
        int best = ELEMENT_NOT_FOUND;
        double bestSim = 0;
        for (int i = 0; i < mVocabulary.length; i++) {
            if (i == wordIndex) {
                continue;
            }
            double sim = calcCosineSim(mBigramCounts[wordIndex], mBigramCounts[i]);
            if (best == ELEMENT_NOT_FOUND || sim > bestSim) {
                best = i;
                bestSim = sim;
            }
        }
        // A vocabulary with a single word: the closest word is the word itself
        return best == ELEMENT_NOT_FOUND ? word : mVocabulary[best];
    }
}
