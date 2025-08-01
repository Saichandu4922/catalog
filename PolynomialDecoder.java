import java.io.*;
import java.math.BigInteger;
import java.util.*;
import org.json.JSONObject;

public class PolynomialDecoder {
    public static void main(String[] args) throws Exception {
        // Read JSON input from file
        String content = new String(java.nio.file.Files.readAllBytes(java.nio.file.Paths.get("input.json")));
        JSONObject obj = new JSONObject(content);

        JSONObject keys = obj.getJSONObject("keys");
        int n = keys.getInt("n");
        int k = keys.getInt("k");

        List<BigInteger> xList = new ArrayList<>();
        List<BigInteger> yList = new ArrayList<>();

        for (String key : obj.keySet()) {
            if (key.equals("keys")) continue;
            BigInteger x = new BigInteger(key);
            JSONObject pair = obj.getJSONObject(key);
            int base = Integer.parseInt(pair.getString("base"));
            BigInteger y = new BigInteger(pair.getString("value"), base);
            xList.add(x);
            yList.add(y);
        }

        // Sort x,y pairs by x
        List<Integer> indices = new ArrayList<>();
        for (int i = 0; i < xList.size(); i++) indices.add(i);
        indices.sort(Comparator.comparing(xList::get));

        List<BigInteger> xSorted = new ArrayList<>();
        List<BigInteger> ySorted = new ArrayList<>();
        for (int i = 0; i < k; i++) {
            xSorted.add(xList.get(indices.get(i)));
            ySorted.add(yList.get(indices.get(i)));
        }

        BigInteger[] coeffs = lagrangeInterpolation(xSorted, ySorted);

        System.out.println(coeffs[k - 1]);
    }

    static BigInteger[] lagrangeInterpolation(List<BigInteger> xs, List<BigInteger> ys) {
        int k = xs.size();
        BigInteger[] result = new BigInteger[k];
        Arrays.fill(result, BigInteger.ZERO);

        for (int i = 0; i < k; i++) {
            BigInteger xi = xs.get(i);
            BigInteger yi = ys.get(i);
            BigInteger denom = BigInteger.ONE;
            BigInteger[] term = new BigInteger[k];
            Arrays.fill(term, BigInteger.ZERO);
            term[0] = BigInteger.ONE;

            for (int j = 0; j < k; j++) {
                if (i == j) continue;
                BigInteger xj = xs.get(j);
                denom = denom.multiply(xi.subtract(xj));

                for (int d = k - 1; d >= 1; d--) {
                    term[d] = term[d].subtract(term[d - 1].multiply(xj));
                }
            }

            BigInteger inv = yi.divide(denom);
            for (int d = 0; d < k; d++) {
                result[d] = result[d].add(term[d].multiply(inv));
            }
        }

        return result;
    }
}
