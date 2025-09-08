package org.example;

import org.json.JSONObject;
import java.io.InputStream;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class Main {

    private static class Share {
        final int x;
        final BigInteger y;

        Share(int x, BigInteger y) {
            this.x = x;
            this.y = y;
        }

        @Override
        public String toString() {
            return String.format("{x: %d, y: %d}", x, y);
        }
    }

    public static void main(String[] args) {
        solve("testcase1.json");
        System.out.println("----------------------------------------");
        solve("testcase2.json");
    }

    public static void solve(String fileName) {
        System.out.println("Processing File: " + fileName);
        try {
            JSONObject testData = readJsonFile(fileName);
            int k = testData.getJSONObject("keys").getInt("k");
            System.out.printf("Threshold k = %d. Using the first %d shares.%n", k, k);

            List<Share> shares = new ArrayList<>();
            for (int i = 1; i <= k; i++) {
                JSONObject shareData = testData.getJSONObject(String.valueOf(i));
                int base = Integer.parseInt(shareData.getString("base"));
                String value = shareData.getString("value");
                shares.add(new Share(i, new BigInteger(value, base)));
            }
            System.out.println("Decoded points: " + shares);

            BigInteger secret = findSecret(shares);
            System.out.printf("%n✅ Calculated Secret (c value): %d%n", secret);

        } catch (Exception e) {
            System.err.println("❌ An error occurred while processing " + fileName + ": " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static JSONObject readJsonFile(String fileName) throws Exception {
        try (InputStream inputStream = Main.class.getClassLoader().getResourceAsStream(fileName)) {
            if (inputStream == null) throw new IllegalArgumentException("File not found in resources: " + fileName);
            String content = new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
            return new JSONObject(content);
        }
    }

    private static BigInteger findSecret(List<Share> shares) {
        BigDecimal secret = BigDecimal.ZERO;
        int k = shares.size();

        for (int j = 0; j < k; j++) {
            BigDecimal numerator = BigDecimal.ONE;
            BigDecimal denominator = BigDecimal.ONE;

            for (int i = 0; i < k; i++) {
                if (i == j) continue;

                numerator = numerator.multiply(BigDecimal.valueOf(-shares.get(i).x));
                denominator = denominator.multiply(BigDecimal.valueOf(shares.get(j).x - shares.get(i).x));
            }

            BigDecimal y_j = new BigDecimal(shares.get(j).y);
            BigDecimal term = y_j.multiply(numerator.divide(denominator, 50, RoundingMode.HALF_UP));
            secret = secret.add(term);
        }

        return secret.setScale(0, RoundingMode.HALF_UP).toBigInteger();
    }
}