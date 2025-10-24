package com.rimac.deducible;

import org.junit.runner.RunWith;
import io.cucumber.junit.Cucumber;
import io.cucumber.junit.CucumberOptions;

@RunWith(Cucumber.class)
@CucumberOptions(
	features = "src/test/resources/features",
	glue = "com.rimac.deducible.steps",
	plugin = {"pretty", "summary"}
)
public class RunCucumberTest {
}
