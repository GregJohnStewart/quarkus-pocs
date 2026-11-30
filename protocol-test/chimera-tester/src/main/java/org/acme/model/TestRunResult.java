package org.acme.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Duration;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class TestRunResult {
    private String traceId;
    private Duration duration;
    private Duration averageCallTime;
    private Duration maxCallTime;
    private Duration minCallTime;
    private long numRequests;
    private long sizeFactor;
    private long objJsonSerializedSize;
    private ClientInterface clientInterface;

    public double getNumCallsPerSecond(){
        double seconds = this.getDuration().toMillis() / 1000.0;
        return this.getNumRequests() / seconds;
    }
}
