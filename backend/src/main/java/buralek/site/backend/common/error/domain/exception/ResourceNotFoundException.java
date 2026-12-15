package buralek.site.backend.common.error.domain.exception;

/**
 * A requested resource does not exist.
 *
 * <p>Every feature throws this one type for a missing resource. The API's
 * error handler maps it to {@code 404}, so it never imports a feature.
 *
 * <p>The message names the resource and its id. It is for the log: the
 * response builds its own text and never echoes the message.
 */
public class ResourceNotFoundException extends RuntimeException {

    /** The resource's kind, such as {@code contact}. */
    private final String resourceType;

    /** The id that matched nothing. */
    private final String resourceId;

    public ResourceNotFoundException(String resourceType, String resourceId) {
        super(resourceType + " '" + resourceId + "' does not exist");
        this.resourceType = resourceType;
        this.resourceId = resourceId;
    }

    public String getResourceType() {
        return resourceType;
    }

    public String getResourceId() {
        return resourceId;
    }
}
