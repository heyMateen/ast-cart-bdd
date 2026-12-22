package shop;

import io.cucumber.java.ParameterType;

public class ParameterTypes {

    @ParameterType("\\$(\\d+(?:\\.\\d{1,2})?)")
    public double money(String amount) {
        return Double.parseDouble(amount);
    }
}
