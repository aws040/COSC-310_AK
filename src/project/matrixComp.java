package project;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;

public class matrixComp {
    public void multiplyMatrices(String file) throws IOException {
        List<int[][]> mat = readMatrices(file);
        int[][] A = mat.get(0);
        int[][] B = mat.get(1);
        int n = A.length;
        long trace = 0;
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                trace += (long) A[i][j] * B[j][i];
            }
        }
        System.out.println("Trace(A * B): " + trace);
    }

    static List<int[][]> readMatrices(String path) throws IOException {
        byte[] data = Files.readAllBytes(Path.of(path));
        List<int[][]> matrices = new ArrayList<>();

        int[] buf = new int[1 << 16];
        int count = 0;
        int i = 0;
        int len = data.length;

        while (i < len) {
            byte c = data[i];
            if (c >= '0' && c <= '9') {
                int v = 0;
                while (i < len && data[i] >= '0' && data[i] <= '9') {
                    v = v * 10 + (data[i] - '0');
                    i++;
                }
                if (count == buf.length) buf = Arrays.copyOf(buf, count * 2);
                buf[count++] = v;
            } else if (c == '/') {
                int n = (int) Math.round(Math.sqrt(count));
                int[][] m = new int[n][n];
                for (int r = 0; r < n; r++) {
                    System.arraycopy(buf, r * n, m[r], 0, n);
                }
                matrices.add(m);
                count = 0;
                while (i < len && data[i] == '/') i++;
            } else {
                i++;
            }
        }
        return matrices;
    }
}
