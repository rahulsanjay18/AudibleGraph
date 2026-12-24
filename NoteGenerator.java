import java.util.ArrayList;

public class NoteGenerator {

    static double[] bernoulliNumbers = {1, .5, 1.0/6.0, 0, -1.0/30.0, 0, 1.0/42, 0};  // B7 is 0 (this entry used to be 5/66, which is B10: p = 7 was slightly wrong)


    /**
     * Value of the polynomial c[0] + c[1] t + c[2] t^2 + ... at t (Horner's rule). Any degree.
     * Ticket #2: generalised polynomials.
     */
    static double polynomial(double[] c, double t){
        if(c == null || c.length == 0){
            throw new IllegalArgumentException("a polynomial needs at least one coefficient");
        }
        double v = 0;
        for(int i = c.length - 1; i >= 0; i--){
            v = v * t + c[i];
        }
        return v;
    }

    /** Parses "c0,c1,c2" (lowest degree first) into coefficients. */
    static double[] parseCoefficients(String text){
        String[] parts = text.split(",");
        double[] c = new double[parts.length];
        for(int i = 0; i < parts.length; i++){
            try{
                c[i] = Double.parseDouble(parts[i].trim());
            }catch(NumberFormatException e){
                throw new IllegalArgumentException("not a number: '" + parts[i].trim() + "'");
            }
        }
        return c;
    }

    /**
     * Note frequencies for t = 0, 1, 2, ... of the polynomial `c`, stopping after `maxNotes` or
     * when the value leaves the audible window [lo, hi] Hz.
     */
    static double[] frequencies(double[] c, int maxNotes, double lo, double hi){
        java.util.ArrayList<Double> out = new java.util.ArrayList<>();
        for(int t = 0; t < maxNotes; t++){
            double f = polynomial(c, t);
            if(Double.isNaN(f) || f < lo || f > hi){
                break;
            }
            out.add(f);
        }
        return out.stream().mapToDouble(d -> d).toArray();
    }

    // Legacy: equals n^p for 1 <= p <= 7 (checked in Tests) and 0 for p = 0; breaks above p = 7 (table size, int overflow).
    // New code should use polynomial(), which has no degree limit.
    static double getPolynomialNote(int p, int n){
        int sumOfExp = getSumOfExp(p, n);

        double sumWithBernoulli = getSumWithBernoulli(p, n);

        double division = Math.pow(n, p+1) / (p + 1);

        return 2 * (sumOfExp - (division + sumWithBernoulli));
    }

    static int getSumOfExp(int p, int n){
        int sum = 0;

        for(int i = 1; i <= n; i++){
            sum += Math.pow(i, p);
        }

        return sum;
    }

    static double getSumWithBernoulli(int p, int n){
        double sum = 0;
        int factP = getFactorial(p);
        for(int k = 2; k <= p; k++){
            double bernoulliDivFactorial = bernoulliNumbers[k] / getFactorial(k);
            double fallingFact = ((double) factP) / getFactorial(p - k + 1);
            double power = Math.pow(n, p - k + 1);

            sum += bernoulliDivFactorial * fallingFact * power;
        }

        return sum;
    }

    static int getFactorial(int n){
        int product = 1;

        for(int i = 2; i <= n; i++){
            product *= i;
        }

        return product;
    }

    static double getNoteOfFunction(char c, int i){
        switch (c){
            case '1': return linearNote();
            case '2': return quadraticNote(i);
        }

        return 0;
    }

    static double quadraticNote(double constant, int i){
        return constant*(2*i - 1);
    }

    static double quadraticNote(int i){
        return quadraticNote(1, i);
    }

    static double linearNote(double constant){
        return constant;
    }

    public static double linearNote(){
        return linearNote(1);
    }

    public static double constant(){
      return 0;
    }

}
