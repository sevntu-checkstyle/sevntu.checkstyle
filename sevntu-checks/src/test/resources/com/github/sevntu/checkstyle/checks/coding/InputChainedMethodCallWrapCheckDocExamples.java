package com.github.sevntu.checkstyle.checks.coding;

import java.util.List;
import java.util.Map;

/** Examples from the documentation of ChainedMethodCallWrapCheck. */
public class InputChainedMethodCallWrapCheckDocExamples {

    void identifierPattern(String actual, String expected) {
        assertThat(actual).isNotNull().isEqualTo(expected);
        assertThat(actual)
            .isNotNull().isEqualTo(expected);
        Assertions.assertThat(actual).isNotNull().isEqualTo(expected);
        assertThat(actual)
            .isNotNull()
            .isEqualTo(expected);
    }

    void maxCallsInSingleLine(String url) {
        Request.builder().url(url).build();
        Request.builder().url(url).timeout(5).build();
        Request.builder()
            .url(url)
            .timeout(5)
            .build();
    }

    void maxCallsInMultiLine(String url) {
        Order.builder()
            .url(url).build();
        Order.builder().url(url)
            .header("a", "b").timeout(5).build();
        Order.builder().url(url)
            .header("a", "b").timeout(5)
            .build();
    }

    void stream(Map<String, String> map) {
        List<String> values = map.values().stream().map(String::trim).toList();
    }

    void cast(Object builder) {
        ((StringBuilder) builder).append(1).append(2);
    }

    static Subject assertThat(Object actual) {
        return new Subject();
    }

    static class Assertions {
        static Subject assertThat(Object actual) {
            return new Subject();
        }
    }

    static class Subject {
        Subject isNotNull() {
            return this;
        }

        Subject isEqualTo(Object expected) {
            return this;
        }
    }

    static class Request {
        static Request builder() {
            return new Request();
        }

        Request url(String url) {
            return this;
        }

        Request header(String name, String value) {
            return this;
        }

        Request timeout(int seconds) {
            return this;
        }

        Request build() {
            return this;
        }
    }

    static class Order extends Request {
        static Request builder() {
            return new Request();
        }
    }
}
