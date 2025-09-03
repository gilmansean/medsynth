package org.medsynth.backend.controller;

import ca.uhn.fhir.context.FhirContext;
import ca.uhn.fhir.parser.DataFormatException;
import io.micrometer.core.annotation.Counted;
import io.micrometer.core.annotation.Timed;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.hl7.fhir.r4.model.Bundle;
import org.medsynth.backend.processor.MessageProcessor;
import org.medsynth.backend.servlet.http.CachedBodyHttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Rest controller for handling message ingestion endpoints.
 * Provides functionalities for uploading and processing FHIR bundles and HL7 messages.
 */
@RestController
@RequestMapping("/v1/message")
@Slf4j
public class MessageController {

    private final MessageProcessor messageProcessor;
    private final FhirContext fhirContext = FhirContext.forR4(); // HAPI FHIR Context for parsing

    public MessageController(MessageProcessor messageProcessor) {
        this.messageProcessor = messageProcessor;
    }

    /**
     * Uploads a FHIR bundle into the system. The input must comply with FHIR standards.
     *
     * @param request The HTTP request containing the FHIR bundle to be processed.
     * @return A ResponseEntity containing a success or error message, including HTTP status codes:
     *         201 - if the FHIR bundle is uploaded successfully,
     *         400 - if there is a bad request due to invalid input,
     *         500 - if an internal server error occurs.
     */
    @PostMapping(consumes = "application/fhir+json")
    @Operation(
            summary = "Upload FHIR bundles",
            description = "Ingest a FHIR bundle into the system. The bundle must follow FHIR standards.",
            requestBody = @RequestBody(
                    description = "FHIR bundle to be ingested.",
                    required = true,
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = Bundle.class)
                    )
            ),
            responses = {
                    @ApiResponse(responseCode = "201", description = "FHIR bundle uploaded successfully"),
                    @ApiResponse(responseCode = "400", description = "Bad request due to invalid input"),
                    @ApiResponse(responseCode = "500", description = "Internal server error")
            }
    )
    @Timed(value = "medsynth.message.upload.timed", description = "Time taken to upload FHIR bundle")
    @Counted(value = "medsynth.message.upload.count", description = "Number of times FHIR bundle upload endpoint was called")
    public ResponseEntity<String> uploadFhirBundles(HttpServletRequest request) {
        try {
            // Read the raw request InputStream
            CachedBodyHttpServletRequest cachedRequest = (CachedBodyHttpServletRequest) request.getAttribute("cachedBodyRequest");
            if (cachedRequest == null) {
                log.error("Request body could not be read.");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Request body could not be read.");
            }

            // Parse the JSON body into a Bundle
            String jsonBody = cachedRequest.getCachedBody();
            Bundle fhirBundle = (Bundle) fhirContext.newJsonParser().parseResource(jsonBody);

            // Validate the FHIR bundle
            if (fhirBundle.getEntry() == null || fhirBundle.getEntry().isEmpty()) {
                log.error("Invalid FHIR bundle provided.");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Invalid FHIR bundle provided.");
            }

            messageProcessor.process(fhirBundle);
        } catch (DataFormatException e) {
            log.error("Error parsing FHIR bundle: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Invalid FHIR bundle provided.");
        } catch (Exception e) {
            log.error("Error processing FHIR bundle: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Internal Server Error.");
        }

        return ResponseEntity.status(HttpStatus.CREATED).body("FHIR bundle uploaded successfully.");
    }

    /**
     * POST /v1/ingest - Upload HL7 messages.
     * Process requests with content type 'text/plain'.
     *
     * @param request The HttpServletRequest containing a cached version of the raw HL7 message provided in the request body.
     * @return A message indicating success or error status.
     */
    @PostMapping(consumes = "text/plain")
    @Operation(
            summary = "Upload HL7 messages",
            description = "Ingest an HL7 message into the system. The message must follow HL7 standards.",
            requestBody = @RequestBody(
                    description = "Raw HL7 message to be ingested.",
                    required = true,
                    content = @Content(
                            mediaType = MediaType.TEXT_PLAIN_VALUE,
                            schema = @Schema(implementation = String.class)
                    )
            ),
            responses = {
                    @ApiResponse(responseCode = "201", description = "HL7 message uploaded successfully"),
                    @ApiResponse(responseCode = "400", description = "Bad request due to invalid input"),
                    @ApiResponse(responseCode = "500", description = "Internal server error")
            }
    )
    @Timed(value = "medsynth.message.upload.timed", description = "Time taken to upload HL7 message")
    @Counted(value = "medsynth.message.upload.count", description = "Number of times HL7 message upload endpoint was called")
    public ResponseEntity<String> uploadHl7Message(HttpServletRequest request) {
        try {
            CachedBodyHttpServletRequest cachedRequest = (CachedBodyHttpServletRequest) request.getAttribute("cachedBodyRequest");
            if (cachedRequest == null) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Request body could not be read.");
            }

            String hl7Message = cachedRequest.getCachedBody();
            // Validate the HL7 message
            if (hl7Message == null || hl7Message.isBlank()) {
                log.error("Invalid HL7 message provided.");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Invalid HL7 message provided.");
            }

            // Process the HL7 message
            try {
                messageProcessor.process(hl7Message);
            } catch (Exception e) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Invalid HL7 message provided.");
            }
        } catch (DataFormatException e) {
            log.error("Error parsing HL7 message: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Invalid HL7 message provided.");
        } catch (Exception e) {
            log.error("Error processing HL7 message: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Internal Server Error.");
        }

        return ResponseEntity.status(HttpStatus.CREATED).body("HL7 message uploaded successfully.");
    }
}