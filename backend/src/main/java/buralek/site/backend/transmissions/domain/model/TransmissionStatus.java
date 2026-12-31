package buralek.site.backend.transmissions.domain.model;

/** What became of a transmission. */
public enum TransmissionStatus {

    /** Accepted, and its delivery has no recorded outcome yet. */
    PENDING,

    /** The mail server took it. */
    SENT,

    /** The mail server did not take it. */
    FAILED,

    /** The spam filter refused it, so nobody tried to deliver it. */
    SPAM
}
