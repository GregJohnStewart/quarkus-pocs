package org.acme.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class TestRequest {
    private String label;
    private String longText;

    @Builder.Default
    private List<TestRequest> sub = new ArrayList<>();

    @Builder.Default
    private List<String> extra = new ArrayList<>();
}
