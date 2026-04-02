package br.com.dfcodelab.challenge;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record TestCase(
        List<String> input,
        @JsonProperty("expected_output") List<String> expectedOutput
) {
}
