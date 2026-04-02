package br.com.dfcodelab.challenge;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;
import java.util.Map;

@JsonIgnoreProperties(ignoreUnknown = true)
public record Challenge(
        String id,
        String title,
        String level,
        int difficulty,
        String description,
        String hint,
        @JsonProperty("test_cases") List<TestCase> testCases,
        @JsonProperty("starter_code") Map<String, String> starterCode,
        List<String> tags
) {
}
