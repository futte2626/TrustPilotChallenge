public class Main {
    public static long startTime, totalTime;
    public static void main(String[] args) {
        startTime = System.nanoTime();
        new TrustpilotChallenge();
        totalTime = System.nanoTime()-startTime;
        System.out.println("It took " + (totalTime)/1000000 + " ms");
    }
}
