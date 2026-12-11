package kata7;

final class Fibonacci {
    static int[] sequence(int n) {
        int[] result = new int[n];
        int a = 0;
        int b = 1;
        for (int i = 0; i < n; i++) {
            result[i] = a;
            int next = a + b;
            a = b;
            b = next;
        }
        return result;
    }
}