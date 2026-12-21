package edu.campus.helpdesk.repo;

/** The attachment's details without its content, so that a page view does not load the whole file. */
public interface AttachmentInfo {

    String getFileName();

    long getSizeInBytes();
}
