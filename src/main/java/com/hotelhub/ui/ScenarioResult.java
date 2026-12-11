package com.hotelhub.ui;

public class ScenarioResult {
    public final String id;
    public final String expected;
    public final String actual;
    public final boolean passed;

    public ScenarioResult(String id, String expected, String actual) {
        this.id = id;
        this.expected = expected;
        this.actual = actual;
        this.passed = expected.equals(actual);
    }
}