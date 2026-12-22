package shop;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

public class CartSteps {

    private final World world;

    public CartSteps(World world) {
        this.world = world;
    }

    @Given("an empty cart")
    public void an_empty_cart() {
        assertTrue(world.cart.isEmpty(), "cart should start empty");
    }

    // One definition is enough: Cucumber matches on the step text, so this
    // also serves the "Given I add ..." and "And I add ..." lines.
    @When("I add {int} {string} to the cart")
    public void i_add_to_the_cart(int qty, String item) {
        world.cart.add(item, qty);
    }

    @When("I try to add {int} {string} to the cart")
    public void i_try_to_add(int qty, String item) {
        try {
            world.cart.add(item, qty);
        } catch (RuntimeException e) {
            world.error = e;
        }
    }

    @When("I apply the code {string}")
    public void i_apply_the_code(String code) {
        world.cart.applyCode(code);
    }

    @When("I try to apply the code {string}")
    public void i_try_to_apply_the_code(String code) {
        try {
            world.cart.applyCode(code);
        } catch (RuntimeException e) {
            world.error = e;
        }
    }

    @When("I remove {string} from the cart")
    public void i_remove_from_the_cart(String item) {
        world.cart.remove(item);
    }

    @When("the customer adds these items:")
    public void the_customer_adds_these_items(DataTable table) {
        List<Map<String, String>> rows = table.asMaps();
        for (Map<String, String> row : rows) {
            world.cart.add(row.get("item"), Integer.parseInt(row.get("quantity")));
        }
    }

    @Then("the quantity of {string} is {int}")
    public void the_quantity_of_is(String item, int expected) {
        assertEquals(expected, world.cart.quantityOf(item));
    }

    @Then("the cart does not contain {string}")
    public void the_cart_does_not_contain(String item) {
        assertFalse(world.cart.contains(item));
    }

    @Then("the subtotal is {money}")
    public void the_subtotal_is(double expected) {
        assertEquals(expected, world.cart.subtotal(), 0.001);
    }

    @Then("the total is {money}")
    public void the_total_is(double expected) {
        assertEquals(expected, world.cart.total(), 0.001);
    }

    @Then("the shipping cost is {double}")
    public void the_shipping_cost_is(double expected) {
        assertEquals(expected, world.cart.shipping(), 0.001);
    }

    @Then("it fails with the message {string}")
    public void it_fails_with_the_message(String expected) {
        assertNotNull(world.error, "expected an exception but none was thrown");
        assertEquals(expected, world.error.getMessage());
    }
}
