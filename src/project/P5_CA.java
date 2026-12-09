package project;

import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Locale;
import java.util.Scanner;

/**
 * Project 5: Currency Arbitrage.
 * Models currencies as vertices in a directed graph with edge weights
 * -ln(R[i][j]) and uses the Bellman-Ford algorithm with a virtual
 * 0-weight super-source to detect negative-weight cycles (arbitrage opportunities).
 * @author Alejandro Borroni
 * @version 2026.12.9.12
 */
public class P5_CA {

    private String[] currencies;
    private double[][] rates;
    private boolean hasArbitrage;
    private ArrayList<Integer> cycleIndices;
    private double rateProduct;
    private double profitMargin;

    /**
     * Default constructor for P5_CA.
     */
    public P5_CA() {
        this.cycleIndices = new ArrayList<>();
    }

    /**
     * Processes all datasets from the given Scanner and writes the
     * formatted output to the given PrintWriter.
     *
     * @param sc  scanner reading P5_CA_Input.txt
     * @param out writer outputting to P5_CA_Output.txt
     */
    public void runArbitrage(Scanner sc, PrintWriter out) {
        int datasetNum = 1;

        while (readNextDataset(sc)) {
            findArbitrageCycle();
            writeResult(out, datasetNum);
            datasetNum++;
        }
    }

    /**
     * Reads one dataset terminated by //.
     *
     * @param sc scanner positioned at the start of a dataset
     * @return true if a dataset was read, false if no more data remains
     */
    public boolean readNextDataset(Scanner sc) {
        ArrayList<String> tokens = new ArrayList<>();

        while (sc.hasNext()) {
            String token = sc.next();
            if (token.equals("//")) {
                break;
            }
            tokens.add(token);
        }

        if (tokens.isEmpty()) {
            return false;
        }

        int idx = 0;
        int n = Integer.parseInt(tokens.get(idx++));
        currencies = new String[n];
        for (int i = 0; i < n; i++) {
            currencies[i] = tokens.get(idx++);
        }

        rates = new double[n][n];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                rates[i][j] = Double.parseDouble(tokens.get(idx++));
            }
        }

        return true;
    }

    /**
     * Runs Bellman-Ford with all distances initialized to 0.0 (equivalent
     * to a virtual 0-weight super-source connected to every vertex) across
     * n relaxation rounds using edge weights -ln(R[i][j]).
     */
    public void findArbitrageCycle() {
        int n = currencies.length;
        double[] dist = new double[n];
        int[] parent = new int[n];

        for (int i = 0; i < n; i++) {
            dist[i] = 0.0;
            parent[i] = -1;
        }

        hasArbitrage = false;
        cycleIndices.clear();
        rateProduct = 1.0;
        profitMargin = 0.0;

        int lastRelaxed = -1;

        for (int round = 1; round <= n; round++) {
            lastRelaxed = -1;
            for (int i = 0; i < n; i++) {
                for (int j = 0; j < n; j++) {
                    if (i == j || rates[i][j] <= 0.0) {
                        continue;
                    }
                    double weight = -Math.log(rates[i][j]);
                    if (dist[i] + weight < dist[j] - 1e-12) {
                        dist[j] = dist[i] + weight;
                        parent[j] = i;
                        if (round == n) {
                            lastRelaxed = j;
                        }
                    }
                }
            }
        }

        if (lastRelaxed != -1) {
            hasArbitrage = true;
            extractCycle(parent, lastRelaxed, n);
            computeRateProduct();
        }
    }

    /**
     * Extracts a closed cycle starting and ending at the same currency index
     * using the Bellman-Ford parent array.
     *
     * @param parent    predecessor array from Bellman-Ford
     * @param startNode node relaxed on the n-th round
     * @param n         number of currency vertices
     */
    private void extractCycle(int[] parent, int startNode, int n) {
        int curr = startNode;
        for (int i = 0; i < n; i++) {
            if (parent[curr] == -1) {
                break;
            }
            curr = parent[curr];
        }

        int cycleStart = curr;
        ArrayList<Integer> rev = new ArrayList<>();
        rev.add(curr);

        int next = parent[curr];
        int steps = 0;
        while (next != -1 && next != cycleStart && steps <= n) {
            rev.add(next);
            next = parent[next];
            steps++;
        }
        rev.add(cycleStart);

        Collections.reverse(rev);
        cycleIndices = rev;
    }

    /**
     * Computes the exchange rate product and profit margin percentage along
     * cycleIndices.
     */
    private void computeRateProduct() {
        double product = 1.0;
        for (int k = 0; k < cycleIndices.size() - 1; k++) {
            int from = cycleIndices.get(k);
            int to = cycleIndices.get(k + 1);
            product *= rates[from][to];
        }
        rateProduct = product;
        profitMargin = (rateProduct - 1.0) * 100.0;
    }

    /**
     * Writes the formatted output for a single dataset to PrintWriter.
     *
     * @param out        output writer
     * @param datasetNum 1-based dataset index
     */
    public void writeResult(PrintWriter out, int datasetNum) {
        out.println("Dataset " + datasetNum);

        StringBuilder currLine = new StringBuilder("Currencies: ");
        for (int i = 0; i < currencies.length; i++) {
            if (i > 0) {
                currLine.append(", ");
            }
            currLine.append(currencies[i]);
        }
        out.println(currLine);

        if (!hasArbitrage) {
            out.println("Arbitrage opportunity: NO");
            out.println("No arbitrage opportunity exists.");
            out.println();
            return;
        }

        out.println("Arbitrage opportunity: YES");

        StringBuilder cycleLine = new StringBuilder("Cycle: ");
        for (int i = 0; i < cycleIndices.size(); i++) {
            if (i > 0) {
                cycleLine.append(" -> ");
            }
            cycleLine.append(currencies[cycleIndices.get(i)]);
        }
        out.println(cycleLine);

        out.printf(Locale.US, "Rate product: %.6f%n", rateProduct);
        out.printf(Locale.US, "Profit margin: %.2f%%%n", profitMargin);

        StringBuilder exampleLine = new StringBuilder("Example: ");
        double amount = 1.0;
        for (int i = 0; i < cycleIndices.size(); i++) {
            if (i > 0) {
                exampleLine.append(" -> ");
                int prev = cycleIndices.get(i - 1);
                int curr = cycleIndices.get(i);
                amount *= rates[prev][curr];
            }
            exampleLine.append(String.format(Locale.US, "%.4f %s", amount, currencies[cycleIndices.get(i)]));
        }
        out.println(exampleLine);
        out.println();
    }
}