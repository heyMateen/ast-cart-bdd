package shop;

import io.cucumber.java.After;
import io.cucumber.java.AfterStep;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;

public class Hooks {

    private final World world;

    public Hooks(World world) {
        this.world = world;
    }

    @Before
    public void freshCart() {
        world.cart = new Cart();
        world.error = null;
    }

    @After
    public void cleanUp() {
        world.cart = null;
        world.error = null;
    }

    @AfterStep
    public void afterStep(Scenario scenario) {
        if (scenario.isFailed()) {
            scenario.log("A step failed in scenario: " + scenario.getName());
            scenario.attach(("State at failure").getBytes(), "text/plain", "debug");
        }
    }
}
