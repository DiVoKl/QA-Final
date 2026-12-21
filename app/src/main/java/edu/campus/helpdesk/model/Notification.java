package edu.campus.helpdesk.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "notifications")
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private Ticket ticket;

    @ManyToOne(optional = false)
    private UserAccount recipient;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Status newStatus;

    @Column(nullable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private boolean opened;

    protected Notification() {
    }

    public Notification(Ticket ticket, UserAccount recipient, Status newStatus, Instant createdAt) {
        this.ticket = ticket;
        this.recipient = recipient;
        this.newStatus = newStatus;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public Ticket getTicket() {
        return ticket;
    }

    public UserAccount getRecipient() {
        return recipient;
    }

    public Status getNewStatus() {
        return newStatus;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public boolean isOpened() {
        return opened;
    }

    public void markOpened() {
        this.opened = true;
    }
}
