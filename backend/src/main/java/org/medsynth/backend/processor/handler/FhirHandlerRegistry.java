package org.medsynth.backend.processor.handler;

import lombok.extern.slf4j.Slf4j;
import org.hl7.fhir.r4.model.Resource;
import org.medsynth.backend.exception.FhirProcessingException;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;


/**
 * This class functions as a registry and central dispatcher for FHIR resource handlers.
 * It dynamically resolves and maps handlers to specific FHIR resource types, ensuring
 * efficient processing of custom actions for different resource types. The mapping is
 * created using the generic type parameter from {@link FhirHandler}s during initialization.
 * <p>
 * Depending on the configuration, it decides how to handle cases where no handler exists
 * for a given resource type. The supported policies include throwing an exception,
 * ignoring the resource, or logging a warning and ignoring the resource.
 * <p>
 * The registry is thread-safe and supports concurrent access and updates to the underlying
 * handler mapping.
 */
@Component
@EnableConfigurationProperties(IngestProperties.class)
@Slf4j
public class FhirHandlerRegistry {
    private final MissingHandlerPolicy policy;
    private final FhirHandler<Resource> noop;
    private final Map<Class<?>, FhirHandler<?>> byClass = new ConcurrentHashMap<>();

    /**
     * Constructs a new instance of the {@code FhirHandlerRegistry} and populates it with
     * provided FHIR handlers. This method dynamically resolves and maps the handlers to their
     * respective FHIR resource types by analyzing their generic type parameter. If multiple
     * handlers are provided for the same resource type, a warning is logged, and the first
     * handler will be used.
     * <p>
     * In addition, a default {@code NoopHandler} is initialized to handle cases where no
     * suitable handler is found for a resource type, depending on the {@code MissingHandlerPolicy}
     * defined in the {@code IngestProperties}.
     *
     * @param fhirHandlers A list of {@code FhirHandler} instances that define how different FHIR
     *                     resource types are processed. Each handler must specify the resource
     *                     type it supports via its generic type parameter.
     * @param props        The {@code IngestProperties} configuration object that determines
     *                     how to handle missing handlers. Includes the policy to be followed
     *                     when no handler is found for a resource type.
     */
    public FhirHandlerRegistry(List<FhirHandler<?>> fhirHandlers, IngestProperties props) {
        this.policy = props.getMissingHandlerPolicy();
        this.noop = new NoopHandler(policy == MissingHandlerPolicy.WARN_DROP);
        for (FhirHandler<?> fhirHandler : fhirHandlers) {
            // Resolve T from Processor<T>
            var rt = org.springframework.core.ResolvableType.forClass(fhirHandler.getClass()).as(FhirHandler.class);
            Class<?> processorClassType = rt.getGeneric(0).resolve();
            if (processorClassType == null) {
                log.error("Cannot resolve generic type for {}", fhirHandler.getClass());
                continue;
            }
            if (byClass.putIfAbsent(processorClassType, fhirHandler) != null) {
                log.warn("Duplicate processor for {}", processorClassType.getName());
            }
        }
    }

    /**
     * Retrieves the appropriate {@link FhirHandler} instance for the specified FHIR resource type.
     * The method first attempts to directly match the provided class type with available handlers.
     * If no exact match is found, it checks for superclass or interface compatibility.
     * If no handler is found based on the current policy, it may throw an exception,
     * return a no-op handler, or silently drop the resource, depending on the configuration.
     *
     * @param <T>  the specific type of FHIR resource, which extends {@link Resource}.
     * @param type the {@code Class} object representing the FHIR resource type for which a handler is requested.
     * @return the {@link FhirHandler} instance capable of handling the specified resource type.
     * @throws IllegalArgumentException if no handler is found for the resource type and the policy is set to fail.
     */
    @SuppressWarnings("unchecked")
    public <T extends Resource> FhirHandler<T> getHandler(Class<T> type) throws FhirProcessingException {
        FhirHandler<?> fhirHandler = byClass.get(type);
        if (fhirHandler != null) {
            return (FhirHandler<T>) fhirHandler;
        }

        // Optional: walk supertypes/interfaces to support subclass instances
        for (Map.Entry<Class<?>, FhirHandler<?>> e : byClass.entrySet()) {
            if (e.getKey().isAssignableFrom(type)) {
                return (FhirHandler<T>) e.getValue();
            }
        }
        return switch (policy) {
            case FAIL -> throw new FhirProcessingException("No handler for " + type.getName());
            case DROP, WARN_DROP -> (FhirHandler<T>) noop;
        };
    }
}
