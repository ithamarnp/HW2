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
        BufferedReader reader = new BufferedReader(new FileReader(fileName));
        String line;
        int legal =0;
        String [] legal_tokens = new String[MAX_VOCABULARY_SIZE];
        while ((line = reader.readLine()) != null) {
            String[] tokens_line = line.split(" ");
            for (int i=0;i<tokens_line.length;i++){
                String word = normalizeWord(tokens_line[i]);
                if (word!=null && legal<MAX_VOCABULARY_SIZE){
                    if (findIndex(legal_tokens, word)==(-1)){
                        legal_tokens[legal] = word;
                        legal++;
                    }
                }
            }
        }
        reader.close();
        String [] ret = new String[legal];
        for (int l=0;l<legal;l++){
            ret[l] = legal_tokens[l];
        }    
        return ret;
    }

    /*
     * @post: mVocabulary = prev(mVocabulary)
     * @post: mBigramCounts = prev(mBigramCounts)
     */
    public int[][] buildCountsArray(String fileName, String[] vocabulary) throws IOException { // Question 2
        int [][] ret = new int[vocabulary.length][vocabulary.length];
        BufferedReader reader = new BufferedReader(new FileReader(fileName));
        String line;
        while ((line = reader.readLine()) != null) {
            String[] tokens_line = line.split(" ");
            for (int i=1;i<tokens_line.length;i++){
                String word = normalizeWord(tokens_line[i]);
                if (normalizeWord(tokens_line[i-1])!=(null)&& word!=(null)){
                    String prev = normalizeWord(tokens_line[i-1]);
                    if (findIndex(vocabulary, prev)!=(-1)&&findIndex(vocabulary, word)!=(-1)){
                        ret[findIndex(vocabulary, prev)][findIndex(vocabulary, word)]+=1;
                    }
                }   
            }
        }
        reader.close();
        return ret;
    }

    /*
     * @pre: the method initModel was called (the language model is initialized)
     * @pre: fileName is a legal file path
     */
    public void saveModel(String fileName) throws IOException { // Question 3
        BufferedWriter writer = new BufferedWriter(new FileWriter(fileName + VOC_FILE_SUFFIX));
        writer.write(mVocabulary.length + " words\n");
        for (int i=0;i<mVocabulary.length;i++){
            writer.write(i +"," + mVocabulary[i] + "\n");
        }
        writer.close();
        BufferedWriter countswriter = new BufferedWriter(new FileWriter(fileName + COUNTS_FILE_SUFFIX));
        for (int k=0;k<mBigramCounts.length;k++){
            for (int j=0;j<mBigramCounts[k].length;j++){
                if (mBigramCounts[k][j]!=0){            
                    countswriter.write(k + "," + j + ":" + mBigramCounts[k][j] + "\n");
                }
            }
        }
        countswriter.close();
    }

    /*
     * @pre: fileName is a legal file path
     */
    public void loadModel(String fileName) throws IOException { // Question 4
        BufferedReader voc = new BufferedReader(new FileReader(fileName + VOC_FILE_SUFFIX));
        String line;
        line = voc.readLine();
        int len = (Integer.parseInt(line.split(" ")[0]));
        int [][]counts = new int [len][len];
        String []vocab = new String [ len];
        while ((line = voc.readLine()) != null) {
            int comma = line.indexOf(',');
            int idx = Integer.parseInt(line.substring(0, comma));
            vocab[idx] = line.substring(comma + 1);
        }
        voc.close();
        BufferedReader count = new BufferedReader(new FileReader(fileName + COUNTS_FILE_SUFFIX));
        while ((line = count.readLine()) != null) {
            String[] parts = line.split(":");  
            String[] ij = parts[0].split(",");  
            int i = Integer.parseInt(ij[0]);
            int j = Integer.parseInt(ij[1]);
            counts[i][j] = Integer.parseInt(parts[1]);
        }
        count.close();
        this.mVocabulary = vocab;
        this.mBigramCounts = counts;
    }

    /*
     * @pre: sentence is in lowercase
     * @pre: the method initModel was called (the language model is initialized)
     * @pre: each two words in the sentence are separated with a single space
     * @post: if sentence is probable, according to the model, $ret = true, else, $ret = false
     */
    public boolean isLegalSentence(String sentence) { // Question 5
        if (sentence=="" || sentence.isEmpty()){
            return true;
        }
        String[] words = sentence.split(" ");
        if( words.length==1){
            if (findIndex(mVocabulary, words[0])!=(-1)){
                return true;
            } else{
                return false;
            }
        }
        for (int i=0; i<words.length-1;i++){
            int ind1 = findIndex(mVocabulary, words[i]);
            int ind2 = findIndex(mVocabulary,words[i+1]);
            if (ind1!=(-1)&&ind2!=(-1)){
                if ((mBigramCounts[ind1][ind2])==0){
                    return false;
                }
            } else{
                return false;
            }
        } return true;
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
