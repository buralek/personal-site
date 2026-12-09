package buralek.site.backend.common.error.domain.exception;

/**
 * A requested resource does not exist.
 *
 * <p>Each feature extends this type with its own exception. The API's error
 * handler maps this base type to {@code 404}, so it never imports a feature.
 *
 * <p>The message names the resource and its id. It is for the log: the
 * response builds its own text and never echoes the message.
 */
public abstract class ResourceNotFoundException extends RuntimeException {

    /** The resource's kind, such as {@code contact}. */
    private final String resourceType;

    /** The id that matched nothing. */
    private final String resourceId;

    protected ResourceNotFoundException(String resourceType, String resourceId) {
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
