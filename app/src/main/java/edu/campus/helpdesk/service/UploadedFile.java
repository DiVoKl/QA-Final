package edu.campus.helpdesk.service;

/** A file sent with a new ticket. */
public record UploadedFile(String name, byte[] content) {
}
