import java.io.*;
import java.util.ArrayList;
import java.util.Scanner;

public class TrustpilotChallenge {
    private final String anagram = "poultry outwits ants";
    private int[] anagramArray = new int[26];
    private final String correctHash = "4624d200580677270a54ccff86b9610e";
    private ArrayList<String> wordList = new ArrayList<>();

    public TrustpilotChallenge() {
        AnagramToArray();
        FillWordList();
        SearchForAnagrams();
    }


    // Laver et LetterArray over anagramet
    private void AnagramToArray() {
        anagramArray = CreateLetterArray(anagram);
    }

    // Her laves Letter arrays. Den retunere altså en int[] som beskriver antal symboler
    // Denne funktion er lavet som alle har lavet den. Så ville ikke forklarer den i dybden
    private int[] CreateLetterArray(String input) {
        //Den sidste plads er for mærkelige tegn som 'öë osv.
        int[] array = new int[27];
        for(int i = 0; i < input.length(); i++) {
            int c = input.charAt(i)-'a';
            if(c>-1 && c<26) array[c]++;
            else array[26]++;

        }

        return array;
    }

    // Denne checker om et hvilken som helst input er et anagram. Altså om der er for mange bogstaver
    private boolean IsAnagram(String input) {
        int[] temp = new int[26];
        int c;
        for (int i = 0; i < input.length(); i++) {
            c = input.charAt(i) - 'a';
            if (c > -1 && c < 26) temp[c]++;
            // Checker om der allerede er for mange af det bogstav.
            if (temp[c] > anagramArray[c]) return false;
        }
        //Looper igennem temp[] for at checke at der er det rigtige antal bogstaver
        for (int i = 0; i < 26; i++) {
            if (temp[i] != anagramArray[i]) return false;
        }
        return true;
    }

    // Fylder ord listen med gyldige ord
    public void FillWordList() {
        wordList.clear();
        String prevWord = "";

        // Den største længde af et ord. Da det er længden af anagramet
        int maxLength = anagram.replace(" ", "").length();
        //Laver en BufferedReader
        try (BufferedReader reader = new BufferedReader(new FileReader("wordlist.txt"))) {
            String word;
            //Lopper igennem linjerne
            while ((word = reader.readLine()) != null) {
                // Checker om ordet er for langt
                if (word.length() > maxLength) continue;
                //Checker om det er det samme ord som før
                if(word.equals(prevWord)) continue;
                //Checker flere conditions
                if (CheckWordValidity(word)) {
                //Hvis alt går som det skal sætter vi ordet ind i listen
                    prevWord = word;
                    wordList.add(word);
                }
            }
            System.out.println("Found " + wordList.size() + " possible words");
        } catch (IOException e) {
            System.out.println("An error occurred: " + e.getMessage());
        }
        //Vi fjerner senere ord med et bogstav. Disse er gyldige ord så de tilføjes manuelt
        wordList.add("a");
        wordList.add("i");
        wordList.add("o");
    }

    
    private boolean CheckWordValidity(String word) {
        int[] letterArray = CreateLetterArray(word);
        //Hvis ordet kun er et bogstav
        if(word.length()==1) return false;
        //Checker om der er nogle mærkelige tegn
        if(letterArray[26]>0) return false;
        //Checker om der er for mange af alle bogstaver
        for(int i = 0; i<26; i++) {
            if(letterArray[i] > anagramArray[i]) return false;
        }
        //Hvis alt går godt er ordet gyldigt
        return true;
    }

    //Bruges til at checke om en string har for mange bogstaver men uden alle de andre check fra før
    private boolean CheckLetterValidity(String word) {
        int[] array = CreateLetterArray(word);
        for(int i = 0; i<26; i++) {
            if(array[i] > anagramArray[i]) return false;
        }
        return true;
    }

    //Nu kommer den vigtigt funktion
    private void SearchForAnagrams() {
        System.out.println("Searching for anagram...");
        //Laver ordlisten til et array
        String[] words = wordList.toArray(new String[0]);
        //Hvor mange ord skal tjekkes
        int length= words.length;
        //Hvor mange bogstaver i anagrammet uden et " "
        int anagramLength=anagram.length()-2;

        String wordi, wordj, wordk;
        String anagramWord;

        //Lig mærke til at lykken kun går til length-2
        for(int i = 0; i < length-2; i++) {
            wordi = words[i];
            //Lig mærke til at lykken går fra i+1 til length-1
            for(int j = i+1; j < length-1; j++) {
                wordj = words[j];;
                //Checker om de to ord indtil videre fejler.
                int tempLength = wordi.length()+wordj.length();
                if(tempLength>=anagramLength) continue;
                if(!CheckLetterValidity(wordi+wordj)) continue;
                //Her går lykken fra j+1 til length
                for(int k = j+1; k < length; k++) {
                    wordk = words[k];
                    //Checker at de tre ord er et anagram og ikke for lange
                    if(tempLength+wordk.length()!=anagramLength) continue;
                    if(!IsAnagram(wordi+wordj+wordk)) continue;
                    // Her kommer det unikke. Jeg har istedet for at loppe fra 0 til length i alle lykker
                    // Så lopper jeg fra 0 til length-2 og i+1 til length-1 og j+1 til length henholdvist
                    // Dette sparer på hvor mange gange man skal igennem ordene. Når der er ca 1700 ord er denne metode hurtigere
                    //Problemet med denne metode er at man altid kun får en rækkefølge som ordene er i.
                    // Hvis man finder at wordi+wordj+wordk er et anagram. Så er wordk+wordi+wordj også et anagram.
                    // Så man skal altså tjekke alle disse anagrammer. Der er 3*2*1=6 mugligheder

                    //Her er de seks permutationer
                    String[][] permutations = {
                            { wordi, wordj, wordk },
                            { wordi, wordk, wordj },
                            { wordj, wordi, wordk },
                            { wordj , wordk, wordi },
                            { wordk, wordi, wordj },
                            { wordk, wordj, wordi }
                    };

                    //Looper igennem permutationerne
                    for(String[] perm : permutations) {
                        //Sætter ordene sammen med et " "
                        anagramWord = String.join(" ", perm);
                        //Checker MD5 Hashen
                        if(Hashing.GetHash(anagramWord).equals(correctHash)) {
                            System.out.println("Found anagram: " + anagramWord);
                            return;
                        }
                    }
                }
            }
        }
    }
}

//Hele koden tager for mig omkring 700ms at kører. Hvilke er uden multithreading