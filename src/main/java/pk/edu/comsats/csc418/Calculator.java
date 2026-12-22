package pk.edu.comsats.csc418;

import java.math.BigDecimal;

public class Calculator {

    public int add(int a, int b) {
        return a + b;
    }

    public int subtract(int a, int b) {
        return a - b;
    }

    public int multiply(int a, int b) {
        return a * b;
    }

    public int divide(int a, int b) {
        if (b == 0) {
            throw new IllegalArgumentException("Cannot divide by zero");
        }
        return a / b;
    }
    
    public BigDecimal score(BigDecimal x) {
        return x.multiply(BigDecimal.valueOf(2)).add(BigDecimal.valueOf(4));
    }
}
