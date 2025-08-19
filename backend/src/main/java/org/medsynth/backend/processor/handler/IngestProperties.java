package org.medsynth.backend.processor.handler;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Configuration properties for the ingest module. These properties define
 * the behavior of the system when handling missing or unrecognized resource types
 * during processing. The configuration allows for controlling the response to
 * such scenarios, including failure, silent dropping, or logging warnings while dropping.
 * <p>
 * Configuration is automatically bound to properties prefixed with "medsynth.ingest".
 */
@Setter
@Getter
@ConfigurationProperties(prefix = "medsynth.ingest")
public class IngestProperties {
    private MissingHandlerPolicy missingHandlerPolicy = MissingHandlerPolicy.WARN_DROP;

}