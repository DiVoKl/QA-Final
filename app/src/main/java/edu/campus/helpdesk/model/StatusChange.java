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
@Table(name = "status_changes")
public class StatusChange {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private Ticket ticket;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Status oldStatus;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Status newStatus;

    @ManyToOne(optional = false)
    private UserAccount actor;

    @Column(nullable = false)
    private Instant changedAt;

    protected StatusChange() {
    }

    public StatusChange(Ticket ticket, Status oldStatus, Status newStatus, UserAccount actor, Instant changedAt) {
        this.ticket = ticket;
        this.oldStatus = oldStatus;
        this.newStatus = newStatus;
        this.actor = actor;
        this.changedAt = changedAt;
    }

    public Long getId() {
        return id;
    }

    public Ticket getTicket() {
        return ticket;
    }

    public Status getOldStatus() {
        return oldStatus;
    }

    public Status getNewStatus() {
        return newStatus;
    }

    public UserAccount getActor() {
        return actor;
    }

    public Instant getChangedAt() {
        return changedAt;
    }
}
